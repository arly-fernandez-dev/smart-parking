package com.iag.smartpark.domain.ports.in;

public interface RegisterEntryUseCase {
    EntryResult registerEntry(String licensePlate, boolean requiresElectricCharger);
    
    record EntryResult(boolean admitted, String message) {}
}
