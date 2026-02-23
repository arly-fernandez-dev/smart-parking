package com.iag.smartpark.infrastructure.adapter.persistence;

import com.iag.smartpark.domain.model.ParkingSpot;
import com.iag.smartpark.domain.ports.out.SpotRepositoryPort;
import com.iag.smartpark.infrastructure.adapter.persistence.entity.ParkingSpotEntity;
import com.iag.smartpark.infrastructure.adapter.persistence.repository.ParkingSpotJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@Slf4j
public class SpotRepositoryAdapter implements SpotRepositoryPort {

    private final ParkingSpotJpaRepository parkingSpotJpaRepository;

    public SpotRepositoryAdapter(ParkingSpotJpaRepository parkingSpotJpaRepository) {
        this.parkingSpotJpaRepository = parkingSpotJpaRepository;
    }

    @Override
    public Optional<ParkingSpot> findAvailableSpot(boolean requiresElectricCharger) {
        var entity = requiresElectricCharger
            ? parkingSpotJpaRepository.findFirstByIsOccupiedFalseAndHasElectricCharger(true)
            : parkingSpotJpaRepository.findFirstByIsOccupiedFalse();
        
        return entity.map(this::toModel);
    }

    @Override
    @Transactional
    public void occupySpot(Integer spotNumber, String licensePlate) {
        ParkingSpotEntity spot = parkingSpotJpaRepository.findBySpotNumber(spotNumber)
                .orElseThrow(() -> new RuntimeException("Spot not found: " + spotNumber));

        if (spot.getIsOccupied()) {
            throw new RuntimeException("Spot already occupied: " + spotNumber);
        }

        spot.setIsOccupied(true);
        parkingSpotJpaRepository.save(spot);
        
        log.info("Spot {} occupied by {}", spotNumber, licensePlate);
    }

    @Override
    @Transactional
    public void releaseSpot(Integer spotNumber) {
        ParkingSpotEntity spot = parkingSpotJpaRepository.findBySpotNumber(spotNumber)
                .orElseThrow(() -> new RuntimeException("Spot not found: " + spotNumber));

        if (!spot.getIsOccupied()) {
            throw new RuntimeException("Spot is not occupied: " + spotNumber);
        }

        spot.setIsOccupied(false);
        parkingSpotJpaRepository.save(spot);
        
        log.info("Spot {} released", spotNumber);
    }

    @Override
    public Optional<ParkingSpot> findBySpotNumber(Integer spotNumber) {
        return parkingSpotJpaRepository.findBySpotNumber(spotNumber)
                .map(this::toModel);
    }

    private ParkingSpot toModel(ParkingSpotEntity entity) {
        return ParkingSpot.builder()
                .id(entity.getId())
                .spotNumber(entity.getSpotNumber())
                .hasElectricCharger(entity.getHasElectricCharger())
                .isOccupied(entity.getIsOccupied())
                .build();
    }
}
