package com.iag.smartpark.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
@Slf4j
public class PaymentCalculatorService {

    private static final BigDecimal FIRST_THREE_HOURS_RATE = new BigDecimal("2.50");
    private static final BigDecimal ADDITIONAL_HOURS_RATE = new BigDecimal("2.00");
    private static final BigDecimal ELECTRIC_CHARGER_FEE = new BigDecimal("3.50");
    private static final int FIRST_HOURS_THRESHOLD = 3;

    /**
     * Calculate total parking fee
     * - First 3 hours (or fraction): €2.50 per hour
     * - Additional hours (or fraction): €2.00 per hour
     * - Electric charger: Fixed €3.50 fee
     */
    public BigDecimal calculateParkingFee(LocalDateTime entryDateTime, 
                                          LocalDateTime exitDateTime, 
                                          boolean usedElectricCharger) {
        
        Duration duration = Duration.between(entryDateTime, exitDateTime);
        long totalMinutes = duration.toMinutes();
        
        // Calculate hours (any fraction counts as full hour)
        long totalHours = (totalMinutes + 59) / 60; // Round up
        
        if (totalHours < 0) {
            throw new IllegalArgumentException("Exit time cannot be before entry time");
        }
        
        BigDecimal parkingFee = calculateHourlyFee(totalHours);
        BigDecimal electricFee = usedElectricCharger ? ELECTRIC_CHARGER_FEE : BigDecimal.ZERO;
        BigDecimal totalFee = parkingFee.add(electricFee);
        
        log.info("Payment calculated: hours={}, parkingFee={}, electricFee={}, total={}", 
                totalHours, parkingFee, electricFee, totalFee);
        
        return totalFee;
    }

    private BigDecimal calculateHourlyFee(long totalHours) {
        if (totalHours == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal fee = BigDecimal.ZERO;
        
        // First 3 hours at €2.50
        long firstHours = Math.min(totalHours, FIRST_HOURS_THRESHOLD);
        fee = fee.add(FIRST_THREE_HOURS_RATE.multiply(BigDecimal.valueOf(firstHours)));
        
        // Additional hours at €2.00
        if (totalHours > FIRST_HOURS_THRESHOLD) {
            long additionalHours = totalHours - FIRST_HOURS_THRESHOLD;
            fee = fee.add(ADDITIONAL_HOURS_RATE.multiply(BigDecimal.valueOf(additionalHours)));
        }
        
        return fee;
    }

    public BigDecimal getElectricChargerFee() {
        return ELECTRIC_CHARGER_FEE;
    }
}