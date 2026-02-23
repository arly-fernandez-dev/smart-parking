package com.iag.smartpark.domain.ports.out;

import com.iag.smartpark.domain.model.ParkingSession;

import java.util.Optional;

public interface ParkingRepositoryPort {
    void saveEntry(ParkingSession session);
    void updateSessionWithSpot(String licensePlate, Integer spotNumber);
    Optional<ParkingSession> findActiveSessionByLicensePlate(String licensePlate);
    void completeSession(ParkingSession session);
}
