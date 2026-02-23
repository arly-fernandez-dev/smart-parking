package com.iag.smartpark.infrastructure.adapter.rest;

import com.iag.smartpark.domain.ports.in.OccupySpotUseCase;
import com.iag.smartpark.infrastructure.adapter.cache.RedisAvailabilityCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@Slf4j
public class TestController {

    private final RedisAvailabilityCache redisCache;
    private final OccupySpotUseCase occupySpotUseCase;

    public TestController(RedisAvailabilityCache redisCache,
                         OccupySpotUseCase occupySpotUseCase) {
        this.redisCache = redisCache;
        this.occupySpotUseCase = occupySpotUseCase;
    }

    @GetMapping("/availability")
    public ResponseEntity<Map<String, Object>> getAvailability() {
        Map<String, Object> response = new HashMap<>();
        response.put("totalAvailable", redisCache.getAvailableCount(false));
        response.put("electricAvailable", redisCache.getAvailableCount(true));
        response.put("hasSpots", redisCache.hasAvailableSpots(false));
        response.put("hasElectricSpots", redisCache.hasAvailableSpots(true));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/occupy/{spotNumber}")
    public ResponseEntity<Map<String, String>> occupySpot(@PathVariable Integer spotNumber) {
        try {
            occupySpotUseCase.occupySpot("TEST-" + System.currentTimeMillis(), spotNumber);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Spot " + spotNumber + " occupied successfully");
            response.put("totalAvailable", String.valueOf(redisCache.getAvailableCount(false)));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error occupying spot", e);
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}