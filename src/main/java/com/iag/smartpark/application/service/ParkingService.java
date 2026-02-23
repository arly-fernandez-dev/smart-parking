package com.iag.smartpark.application.service;

import com.iag.smartpark.domain.model.Occupation;
import com.iag.smartpark.domain.model.ParkingSession;
import com.iag.smartpark.domain.model.ParkingSpot;
import com.iag.smartpark.domain.ports.in.OccupySpotUseCase;
import com.iag.smartpark.domain.ports.in.RegisterEntryUseCase;
import com.iag.smartpark.domain.ports.in.RegisterExitUseCase;
import com.iag.smartpark.domain.ports.out.ParkingRepositoryPort;
import com.iag.smartpark.domain.ports.out.SpotRepositoryPort;
import com.iag.smartpark.domain.ports.out.UserRepositoryPort;
import com.iag.smartpark.infrastructure.adapter.cache.RedisAvailabilityCache;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Service
public class ParkingService implements RegisterEntryUseCase, OccupySpotUseCase, RegisterExitUseCase {

    private final ParkingRepositoryPort parkingRepository;
    private final SpotRepositoryPort spotRepository;
    private final UserRepositoryPort userRepository;
    private final RedisAvailabilityCache redisCache;
    private final PaymentCalculatorService paymentCalculator;

    public ParkingService(ParkingRepositoryPort parkingRepository,
                         SpotRepositoryPort spotRepository,
                         UserRepositoryPort userRepository,
                         RedisAvailabilityCache redisCache,
                         PaymentCalculatorService paymentCalculator) {
        this.parkingRepository = parkingRepository;
        this.spotRepository = spotRepository;
        this.userRepository = userRepository;
        this.redisCache = redisCache;
        this.paymentCalculator = paymentCalculator;
    }

    @Override
    public EntryResult registerEntry(String licensePlate, boolean requiresElectricCharger) {
        var user = userRepository.findByLicensePlate(licensePlate).orElse(null);
        
        if (!isUserAuthorized(user)) {
            return new EntryResult(false, "Access denied: User not authorized to park");
        }
        
        // Fast check in Redis
        if (!redisCache.hasAvailableSpots(requiresElectricCharger)) {
            log.info("No available spots in Redis cache");
            return new EntryResult(false, "No available spots");
        }
        
        // Verify in database
        if (!hasAvailableSpot(requiresElectricCharger)) {
            return new EntryResult(false, "No available spots");
        }
        
        var session = ParkingSession.builder()
            .licensePlate(licensePlate)
            .user(user)
            .requiresElectricCharger(requiresElectricCharger)
            .entryDateTime(LocalDateTime.now())
            .status(ParkingSession.SessionStatus.ACTIVE)
            .build();
        parkingRepository.saveEntry(session);
        
        // Decrement availability after opening session
        redisCache.decrementAvailability(requiresElectricCharger);
        log.info("Entry registered for {} (electric: {}), availability decremented", licensePlate, requiresElectricCharger);
        
        return new EntryResult(true, "Entry registered successfully");
    }

    @Override
    public void occupySpot(String licensePlate, Integer spotNumber) {
        // Acquire distributed lock for the spot
        RLock lock = redisCache.acquireSpotLock(spotNumber);
        if (lock == null) {
            throw new RuntimeException("Could not acquire lock for spot: " + spotNumber);
        }

        try {
            // Get spot info
            ParkingSpot spot = spotRepository.findBySpotNumber(spotNumber)
                    .orElseThrow(() -> new RuntimeException("Spot not found: " + spotNumber));

            if (spot.getIsOccupied()) {
                throw new RuntimeException("Spot already occupied: " + spotNumber);
            }

            // Update spot as occupied in database
            spotRepository.occupySpot(spotNumber, licensePlate);

            // Update parking session with the spot number
            parkingRepository.updateSessionWithSpot(licensePlate, spotNumber);
            
            log.info("Spot {} assigned to {} (electric: {})", spotNumber, licensePlate, spot.getHasElectricCharger());
        } finally {
            redisCache.releaseSpotLock(lock);
        }
    }

    @Override
    public ExitSummary registerExit(String licensePlate) {
        // Find active session
        ParkingSession session = parkingRepository.findActiveSessionByLicensePlate(licensePlate)
                .orElseThrow(() -> new RuntimeException("No active session found for license plate: " + licensePlate));

        LocalDateTime exitDateTime = LocalDateTime.now();
        
        // Determine if electric charger was used
        boolean usedElectricCharger = session.getParkingSpot() != null 
                && session.getParkingSpot().getHasElectricCharger();
        
        // Calculate payment
        BigDecimal totalAmount = paymentCalculator.calculateParkingFee(
                session.getEntryDateTime(), 
                exitDateTime, 
                usedElectricCharger);
        
        BigDecimal electricFee = usedElectricCharger ? paymentCalculator.getElectricChargerFee() : BigDecimal.ZERO;
        
        // Update session with exit details
        ParkingSession completedSession = ParkingSession.builder()
                .id(session.getId())
                .licensePlate(session.getLicensePlate())
                .user(session.getUser())
                .parkingSpot(session.getParkingSpot())
                .requiresElectricCharger(session.getRequiresElectricCharger())
                .entryDateTime(session.getEntryDateTime())
                .exitDateTime(exitDateTime)
                .totalAmount(totalAmount)
                .electricChargeFee(electricFee)
                .status(ParkingSession.SessionStatus.COMPLETED)
                .observations(session.getObservations())
                .build();
        
        parkingRepository.completeSession(completedSession);
        
        // Release parking spot if assigned
        if (session.getParkingSpot() != null) {
            Integer spotNumber = session.getParkingSpot().getSpotNumber();
            spotRepository.releaseSpot(spotNumber);
            log.info("Spot {} released", spotNumber);
        }
        
        // Increment availability in Redis
        redisCache.incrementAvailability(usedElectricCharger);
        
        // Calculate duration
        Duration duration = Duration.between(session.getEntryDateTime(), exitDateTime);
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        
        log.info("Exit registered for {}: duration={}h {}m, total={}", 
                licensePlate, hours, minutes, totalAmount);
        
        return new ExitSummary(
                licensePlate,
                session.getEntryDateTime(),
                exitDateTime,
                duration,
                totalAmount,
                electricFee,
                session.getParkingSpot() != null ? session.getParkingSpot().getSpotNumber() : null
        );
    }

    private boolean isUserAuthorized(com.iag.smartpark.domain.model.User user) {
        return user != null && Occupation.isAllowedTopark(user.getOccupation().name());
    }

    private boolean hasAvailableSpot(boolean requiresElectricCharger) {
        return spotRepository.findAvailableSpot(requiresElectricCharger).isPresent();
    }
}
