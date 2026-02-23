package com.iag.smartpark.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ParkingSpot {
    Long id;
    Integer spotNumber;
    Boolean hasElectricCharger;
    Boolean isOccupied;

}