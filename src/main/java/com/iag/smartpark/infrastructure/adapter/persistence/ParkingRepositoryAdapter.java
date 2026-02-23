package com.iag.smartpark.infrastructure.adapter.persistence;

import com.iag.smartpark.domain.model.ParkingSession;
import com.iag.smartpark.domain.model.ParkingSpot;
import com.iag.smartpark.domain.ports.out.ParkingRepositoryPort;
import com.iag.smartpark.infrastructure.adapter.persistence.entity.ParkingSessionEntity;
import com.iag.smartpark.infrastructure.adapter.persistence.entity.ParkingSpotEntity;
import com.iag.smartpark.infrastructure.adapter.persistence.entity.UserEntity;
import com.iag.smartpark.infrastructure.adapter.persistence.repository.ParkingSessionJpaRepository;
import com.iag.smartpark.infrastructure.adapter.persistence.repository.ParkingSpotJpaRepository;
import com.iag.smartpark.infrastructure.adapter.persistence.repository.UserJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@Slf4j
public class ParkingRepositoryAdapter implements ParkingRepositoryPort {

    private final ParkingSessionJpaRepository sessionRepository;
    private final ParkingSpotJpaRepository spotRepository;
    private final UserJpaRepository userRepository;

    public ParkingRepositoryAdapter(ParkingSessionJpaRepository sessionRepository,
                                   ParkingSpotJpaRepository spotRepository,
                                   UserJpaRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.spotRepository = spotRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void saveEntry(ParkingSession session) {
        UserEntity userEntity = null;
        if (session.getUser() != null && session.getUser().getId() != null) {
            userEntity = userRepository.findById(session.getUser().getId()).orElse(null);
        }
        
        var entity = ParkingSessionEntity.builder()
            .licensePlate(session.getLicensePlate())
            .user(userEntity)
            .requiresElectricCharger(session.getRequiresElectricCharger())
            .entryDateTime(session.getEntryDateTime())
            .status(ParkingSessionEntity.SessionStatus.valueOf(session.getStatus().name()))
            .electricChargeFee(BigDecimal.ZERO)
            .build();
        
        sessionRepository.save(entity);
    }

    @Override
    @Transactional
    public void updateSessionWithSpot(String licensePlate, Integer spotNumber) {
        ParkingSessionEntity session = sessionRepository.findFirstByLicensePlateAndStatusOrderByEntryDateTimeDesc(
                licensePlate, ParkingSessionEntity.SessionStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("No active session found for license plate: " + licensePlate));

        ParkingSpotEntity spot = spotRepository.findBySpotNumber(spotNumber)
                .orElseThrow(() -> new RuntimeException("Spot not found: " + spotNumber));

        session.setParkingSpot(spot);
        sessionRepository.save(session);
        
        log.info("Session updated with spot {} for license plate {}", spotNumber, licensePlate);
    }

    @Override
    public Optional<ParkingSession> findActiveSessionByLicensePlate(String licensePlate) {
        return sessionRepository.findFirstByLicensePlateAndStatusOrderByEntryDateTimeDesc(
                licensePlate, ParkingSessionEntity.SessionStatus.ACTIVE)
                .map(this::toModel);
    }

    @Override
    @Transactional
    public void completeSession(ParkingSession session) {
        ParkingSessionEntity entity = sessionRepository.findFirstByLicensePlateAndStatusOrderByEntryDateTimeDesc(
                session.getLicensePlate(), ParkingSessionEntity.SessionStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("No active session found for license plate: " + session.getLicensePlate()));

        entity.setExitDateTime(session.getExitDateTime());
        entity.setTotalAmount(session.getTotalAmount());
        entity.setElectricChargeFee(session.getElectricChargeFee());
        entity.setStatus(ParkingSessionEntity.SessionStatus.COMPLETED);
        
        sessionRepository.save(entity);
        log.info("Session completed for license plate {}", session.getLicensePlate());
    }

    private ParkingSession toModel(ParkingSessionEntity entity) {
        return ParkingSession.builder()
                .id(entity.getId())
                .licensePlate(entity.getLicensePlate())
                .parkingSpot(entity.getParkingSpot() != null ? toParkingSpotModel(entity.getParkingSpot()) : null)
                .requiresElectricCharger(entity.getRequiresElectricCharger())
                .entryDateTime(entity.getEntryDateTime())
                .exitDateTime(entity.getExitDateTime())
                .totalAmount(entity.getTotalAmount())
                .electricChargeFee(entity.getElectricChargeFee())
                .status(ParkingSession.SessionStatus.valueOf(entity.getStatus().name()))
                .observations(entity.getObservations())
                .build();
    }

    private ParkingSpot toParkingSpotModel(ParkingSpotEntity entity) {
        return ParkingSpot.builder()
                .id(entity.getId())
                .spotNumber(entity.getSpotNumber())
                .hasElectricCharger(entity.getHasElectricCharger())
                .isOccupied(entity.getIsOccupied())
                .build();
    }
}