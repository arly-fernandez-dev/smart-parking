package com.iag.smartpark.infrastructure.adapter.persistence.repository;

import com.iag.smartpark.infrastructure.adapter.persistence.entity.ParkingSpotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParkingSpotJpaRepository extends JpaRepository<ParkingSpotEntity, Long> {
    Optional<ParkingSpotEntity> findFirstByIsOccupiedFalseAndHasElectricCharger(Boolean hasElectricCharger);
    Optional<ParkingSpotEntity> findFirstByIsOccupiedFalse();
    Optional<ParkingSpotEntity> findBySpotNumber(Integer spotNumber);
    
    long countByIsOccupiedFalse();
    long countByIsOccupiedFalseAndHasElectricCharger(Boolean hasElectricCharger);
}
