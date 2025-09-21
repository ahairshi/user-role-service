package com.example.userrole.service;

import com.example.userrole.config.RedisConfigProperties;
import com.example.userrole.model.UserEntitlement;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.exceptions.JedisConnectionException;
import redis.clients.jedis.exceptions.JedisDataException;

import java.util.concurrent.atomic.AtomicInteger;

@Service
@ConditionalOnProperty(name = "app.redis.enable-redis", havingValue = "true")
public class RedisCacheService {
    
    private static final Logger logger = LoggerFactory.getLogger(RedisCacheService.class);
    
    private final JedisPool jedisPool;
    private final RedisConfigProperties redisConfig;
    private final ObjectMapper objectMapper;
    private final AtomicInteger retryCount = new AtomicInteger(0);
    private final AtomicInteger timeoutCount = new AtomicInteger(0);
    
    public RedisCacheService(JedisPool jedisPool, RedisConfigProperties redisConfig, ObjectMapper objectMapper) {
        this.jedisPool = jedisPool;
        this.redisConfig = redisConfig;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Retrieves user entitlement from Redis cache
     * @param key the cache key
     * @return UserEntitlement if found, null otherwise
     */
    public UserEntitlement get(String key) {
        return executeWithRetry(() -> {
            try (Jedis jedis = jedisPool.getResource()) {
                String json = jedis.get(key);
                if (json != null) {
                    logger.debug("Cache hit for key: {}", key);
                    return objectMapper.readValue(json, UserEntitlement.class);
                }
                logger.debug("Cache miss for key: {}", key);
                return null;
            } catch (JsonProcessingException e) {
                logger.error("Error deserializing cached data for key: {}", key, e);
                // Remove corrupted data
                delete(key);
                return null;
            }
        }, "get", key);
    }
    
    /**
     * Stores user entitlement in Redis cache
     * @param key the cache key
     * @param userEntitlement the data to cache
     * @param ttlSeconds time to live in seconds
     */
    public void put(String key, UserEntitlement userEntitlement, int ttlSeconds) {
        executeWithRetry(() -> {
            try (Jedis jedis = jedisPool.getResource()) {
                String json = objectMapper.writeValueAsString(userEntitlement);
                if (ttlSeconds > 0) {
                    jedis.setex(key, ttlSeconds, json);
                } else {
                    jedis.set(key, json);
                }
                logger.debug("Cached data for key: {} with TTL: {}s", key, ttlSeconds);
                return null;
            } catch (JsonProcessingException e) {
                logger.error("Error serializing data for caching, key: {}", key, e);
                return null;
            }
        }, "put", key);
    }
    
    /**
     * Stores user entitlement in Redis cache with default TTL
     */
    public void put(String key, UserEntitlement userEntitlement) {
        put(key, userEntitlement, redisConfig.cache().defaultTtlSeconds());
    }
    
    /**
     * Checks if key exists in Redis
     */
    public boolean exists(String key) {
        Boolean result = executeWithRetry(() -> {
            try (Jedis jedis = jedisPool.getResource()) {
                return jedis.exists(key);
            }
        }, "exists", key);
        return result != null && result;
    }
    
    /**
     * Deletes key from Redis
     */
    public void delete(String key) {
        executeWithRetry(() -> {
            try (Jedis jedis = jedisPool.getResource()) {
                jedis.del(key);
                logger.debug("Deleted key from cache: {}", key);
                return null;
            }
        }, "delete", key);
    }
    
    /**
     * Gets time to live for a key
     */
    public Long getTtl(String key) {
        return executeWithRetry(() -> {
            try (Jedis jedis = jedisPool.getResource()) {
                return jedis.ttl(key);
            }
        }, "ttl", key);
    }
    
    /**
     * Executes Redis operations with retry logic
     */
    private <T> T executeWithRetry(RedisOperation<T> operation, String operationName, String key) {
        int attempts = 0;
        int maxRetries = redisConfig.maxRetries();
        long retryDelay = redisConfig.retryDelayMs();
        
        while (attempts <= maxRetries) {
            try {
                return operation.execute();
            } catch (JedisConnectionException e) {
                attempts++;
                retryCount.incrementAndGet();
                
                if (attempts > maxRetries) {
                    logger.error("Redis operation '{}' failed after {} attempts for key: {}", 
                               operationName, maxRetries, key, e);
                    return null;
                }
                
                logger.warn("Redis connection failed for operation '{}', attempt {}/{} for key: {}, retrying in {}ms", 
                          operationName, attempts, maxRetries, key, retryDelay);
                
                try {
                    Thread.sleep(retryDelay);
                    retryDelay = Math.min(retryDelay * 2, 5000); // Exponential backoff with max 5s
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    logger.error("Thread interrupted during retry delay");
                    return null;
                }
            } catch (JedisDataException e) {
                logger.error("Redis data error for operation '{}' on key: {}", operationName, key, e);
                return null;
            } catch (Exception e) {
                timeoutCount.incrementAndGet();
                logger.error("Unexpected error during Redis operation '{}' on key: {}", operationName, key, e);
                return null;
            }
        }
        
        return null;
    }
    
    /**
     * Health check method
     */
    public boolean isHealthy() {
        try {
            return executeWithRetry(() -> {
                try (Jedis jedis = jedisPool.getResource()) {
                    return "PONG".equals(jedis.ping());
                }
            }, "ping", "health-check") != null;
        } catch (Exception e) {
            logger.error("Redis health check failed", e);
            return false;
        }
    }
    
    /**
     * Returns current retry statistics
     */
    public CacheStats getStats() {
        return new CacheStats(retryCount.get(), timeoutCount.get());
    }
    
    /**
     * Determines if we should fetch from backend due to too many retries/timeouts
     */
    public boolean shouldFetchFromBackend() {
        // If more than 3 consecutive timeouts or retries in recent operations, fallback to backend
        return timeoutCount.get() > 3 || retryCount.get() > 10;
    }
    
    /**
     * Reset counters (useful for testing or periodic reset)
     */
    public void resetStats() {
        retryCount.set(0);
        timeoutCount.set(0);
    }
    
    @FunctionalInterface
    private interface RedisOperation<T> {
        T execute() throws Exception;
    }
    
    public record CacheStats(int retryCount, int timeoutCount) {}
}