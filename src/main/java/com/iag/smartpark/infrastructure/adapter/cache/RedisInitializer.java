package com.iag.smartpark.infrastructure.adapter.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class RedisInitializer {

    private final RedisAvailabilityCache redisCache;

    public RedisInitializer(RedisAvailabilityCache redisCache) {
        this.redisCache = redisCache;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initializeRedisCounters() {
        try {
            // Always reset to initial values on startup
            redisCache.initializeCounters(80, 20);
            log.info("Redis counters initialized: total=80, electric=20");
        } catch (Exception e) {
            log.error("Failed to initialize Redis counters", e);
        }
    }
}