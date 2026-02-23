package com.iag.smartpark.infrastructure.adapter.rest.dto;

import com.iag.smartpark.domain.ports.in.RegisterExitUseCase;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ExitResponse(
        String licensePlate,
        LocalDateTime entryDateTime,
        LocalDateTime exitDateTime,
        String duration,
        BigDecimal totalAmount,
        BigDecimal electricChargeFee,
        Integer spotNumber
) {
    public static ExitResponse fromSummary(RegisterExitUseCase.ExitSummary summary) {
        long hours = summary.duration().toHours();
        long minutes = summary.duration().toMinutes() % 60;
        String durationStr = String.format("%d hours %d minutes", hours, minutes);
        
        return new ExitResponse(
                summary.licensePlate(),
                summary.entryDateTime(),
                summary.exitDateTime(),
                durationStr,
                summary.totalAmount(),
                summary.electricChargeFee(),
                summary.spotNumber()
        );
    }
}