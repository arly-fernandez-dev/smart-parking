package com.iag.smartpark.domain.ports.in;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

public interface RegisterExitUseCase {
    ExitSummary registerExit(String licensePlate);
    
    record ExitSummary(
            String licensePlate,
            LocalDateTime entryDateTime,
            LocalDateTime exitDateTime,
            Duration duration,
            BigDecimal totalAmount,
            BigDecimal electricChargeFee,
            Integer spotNumber
    ) {}
}
