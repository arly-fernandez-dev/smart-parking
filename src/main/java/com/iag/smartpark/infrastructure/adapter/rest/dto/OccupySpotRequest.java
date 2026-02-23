package com.iag.smartpark.infrastructure.adapter.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OccupySpotRequest(
        @NotBlank(message = "License plate is required")
        String licensePlate,
        
        @NotNull(message = "Spot number is required")
        Integer spotNumber
) {
}