package com.iag.smartpark.infrastructure.adapter.cache;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class RedisAvailabilityCache {

    private static final String TOTAL_AVAILABLE_KEY = "parking:available:total";
    private static final String ELECTRIC_AVAILABLE_KEY = "parking:available:electric";
    private static final String LOCK_PREFIX = "lock:parking:";

    private final RedisTemplate<String, Integer> redisTemplate;
    private final RedissonClient redissonClient;

    public RedisAvailabilityCache(RedisTemplate<String, Integer> redisTemplate, 
                                   RedissonClient redissonClient) {
        this.redisTemplate = redisTemplate;
        this.redissonClient = redissonClient;
    }

    /**
     * Initialize availability counters in Redis
     */
    public void initializeCounters(int totalSpots, int electricSpots) {
        redisTemplate.opsForValue().set(TOTAL_AVAILABLE_KEY, totalSpots);
        redisTemplate.opsForValue().set(ELECTRIC_AVAILABLE_KEY, electricSpots);
        log.info("Redis counters initialized: total={}, electric={}", totalSpots, electricSpots);
    }

    /**
     * Check if spots are available (fast read from Redis)
     */
    public boolean hasAvailableSpots(boolean requiresElectric) {
        try {
            String key = requiresElectric ? ELECTRIC_AVAILABLE_KEY : TOTAL_AVAILABLE_KEY;
            Integer available = redisTemplate.opsForValue().get(key);
            return available != null && available > 0;
        } catch (Exception e) {
            log.error("Error checking availability in Redis", e);
            return false;
        }
    }

    /**
     * Get current available spots count
     */
    public Integer getAvailableCount(boolean requiresElectric) {
        try {
            String key = requiresElectric ? ELECTRIC_AVAILABLE_KEY : TOTAL_AVAILABLE_KEY;
            Integer count = redisTemplate.opsForValue().get(key);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Error getting count from Redis", e);
            return 0;
        }
    }

    /**
     * Decrement available spots with distributed lock
     * Returns true if successfully decremented, false if no spots available
     */
    public boolean decrementAvailability(boolean requiresElectric) {
        RLock lock = redissonClient.getLock(LOCK_PREFIX + "availability");
        try {
            // Try to acquire lock (wait max 3 seconds, auto-release after 10 seconds)
            if (lock.tryLock(3, 10, TimeUnit.SECONDS)) {
                try {
                    String totalKey = TOTAL_AVAILABLE_KEY;
                    String electricKey = ELECTRIC_AVAILABLE_KEY;

                    Integer totalAvailable = redisTemplate.opsForValue().get(totalKey);
                    
                    if (totalAvailable == null || totalAvailable <= 0) {
                        log.warn("No spots available for decrement");
                        return false;
                    }

                    if (requiresElectric) {
                        Integer electricAvailable = redisTemplate.opsForValue().get(electricKey);
                        if (electricAvailable == null || electricAvailable <= 0) {
                            log.warn("No electric spots available for decrement");
                            return false;
                        }
                        redisTemplate.opsForValue().decrement(electricKey);
                    }

                    redisTemplate.opsForValue().decrement(totalKey);
                    log.info("Decremented availability: requiresElectric={}, newTotal={}", 
                            requiresElectric, totalAvailable - 1);
                    return true;
                } finally {
                    lock.unlock();
                }
            } else {
                log.warn("Could not acquire lock for decrement");
                return false;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while acquiring lock", e);
            return false;
        } catch (Exception e) {
            log.error("Error decrementing availability", e);
            return false;
        }
    }

    /**
     * Increment available spots with distributed lock
     */
    public void incrementAvailability(boolean wasElectric) {
        RLock lock = redissonClient.getLock(LOCK_PREFIX + "availability");
        try {
            if (lock.tryLock(3, 10, TimeUnit.SECONDS)) {
                try {
                    redisTemplate.opsForValue().increment(TOTAL_AVAILABLE_KEY);
                    if (wasElectric) {
                        redisTemplate.opsForValue().increment(ELECTRIC_AVAILABLE_KEY);
                    }
                    log.info("Incremented availability: wasElectric={}", wasElectric);
                } finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while acquiring lock", e);
        } catch (Exception e) {
            log.error("Error incrementing availability", e);
        }
    }

    /**
     * Acquire distributed lock for a specific spot
     */
    public RLock acquireSpotLock(Integer spotNumber) {
        RLock lock = redissonClient.getLock(LOCK_PREFIX + "spot:" + spotNumber);
        try {
            if (lock.tryLock(3, 10, TimeUnit.SECONDS)) {
                return lock;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while acquiring spot lock", e);
        }
        return null;
    }

    /**
     * Release spot lock
     */
    public void releaseSpotLock(RLock lock) {
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}