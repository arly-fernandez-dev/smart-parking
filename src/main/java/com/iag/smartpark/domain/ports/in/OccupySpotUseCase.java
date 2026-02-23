package com.iag.smartpark.domain.ports.in;

public interface OccupySpotUseCase {
    void occupySpot(String licensePlate, Integer spotNumber);
}
