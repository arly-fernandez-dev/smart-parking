package com.iag.smartpark.infrastructure.adapter.persistence.repository;

import com.iag.smartpark.infrastructure.adapter.persistence.entity.ParkingSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParkingSessionJpaRepository extends JpaRepository<ParkingSessionEntity, Long> {
    Optional<ParkingSessionEntity> findFirstByLicensePlateAndStatusOrderByEntryDateTimeDesc(
            String licensePlate, ParkingSessionEntity.SessionStatus status);
}
