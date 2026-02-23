package com.iag.smartpark.domain.model;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
@Builder
public class ParkingSession {
    Long id;
    String licensePlate;
    User user;
    ParkingSpot parkingSpot;
    Boolean requiresElectricCharger;
    LocalDateTime entryDateTime;
    LocalDateTime exitDateTime;
    BigDecimal totalAmount;
    BigDecimal electricChargeFee;
    SessionStatus status;
    String observations;

    public enum SessionStatus {
        ACTIVE, COMPLETED, CANCELLED
    }

    public boolean isActive() {
        return SessionStatus.ACTIVE.equals(status);
    }

    public boolean isCompleted() {
        return SessionStatus.COMPLETED.equals(status);
    }
}