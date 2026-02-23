package com.iag.smartpark.domain.ports.out;

import com.iag.smartpark.domain.model.ParkingSpot;

import java.util.Optional;

public interface SpotRepositoryPort {
    Optional<ParkingSpot> findAvailableSpot(boolean requiresElectricCharger);
    Optional<ParkingSpot> findBySpotNumber(Integer spotNumber);
    void occupySpot(Integer spotNumber, String licensePlate);
    void releaseSpot(Integer spotNumber);
}
