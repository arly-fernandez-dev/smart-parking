package com.iag.smartpark.infrastructure.adapter.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EntryRequest(
    @NotBlank(message = "License plate is required") 
    String licensePlate,
    
    @NotNull(message = "Electric charger preference is required")
    Boolean requiresElectricCharger
) {}
