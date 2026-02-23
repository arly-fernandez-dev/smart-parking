package com.iag.smartpark.infrastructure.adapter.rest;

import com.iag.smartpark.domain.ports.in.OccupySpotUseCase;
import com.iag.smartpark.domain.ports.in.RegisterEntryUseCase;
import com.iag.smartpark.domain.ports.in.RegisterExitUseCase;
import com.iag.smartpark.infrastructure.adapter.rest.dto.EntryRequest;
import com.iag.smartpark.infrastructure.adapter.rest.dto.EntryResponse;
import com.iag.smartpark.infrastructure.adapter.rest.dto.ExitResponse;
import com.iag.smartpark.infrastructure.adapter.rest.dto.OccupySpotRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/parking")
@Slf4j
public class ParkingController {

    private final RegisterEntryUseCase registerEntryUseCase;
    private final OccupySpotUseCase occupySpotUseCase;
    private final RegisterExitUseCase registerExitUseCase;

    public ParkingController(RegisterEntryUseCase registerEntryUseCase,
                            OccupySpotUseCase occupySpotUseCase,
                            RegisterExitUseCase registerExitUseCase) {
        this.registerEntryUseCase = registerEntryUseCase;
        this.occupySpotUseCase = occupySpotUseCase;
        this.registerExitUseCase = registerExitUseCase;
    }

    @PostMapping("/entry")
    public ResponseEntity<EntryResponse> registerEntry(@Valid @RequestBody EntryRequest request) {
        var result = registerEntryUseCase.registerEntry(request.licensePlate(), request.requiresElectricCharger());
        return ResponseEntity.ok(new EntryResponse(result.admitted(), result.message()));
    }

    @PostMapping("/occupy")
    public ResponseEntity<Void> occupySpot(@Valid @RequestBody OccupySpotRequest request) {
        try {
            occupySpotUseCase.occupySpot(request.licensePlate(), request.spotNumber());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error occupying spot", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/exit/{licensePlate}")
    public ResponseEntity<ExitResponse> registerExit(@PathVariable String licensePlate) {
        try {
            var summary = registerExitUseCase.registerExit(licensePlate);
            return ResponseEntity.ok(ExitResponse.fromSummary(summary));
        } catch (Exception e) {
            log.error("Error registering exit", e);
            return ResponseEntity.badRequest().build();
        }
    }
}
