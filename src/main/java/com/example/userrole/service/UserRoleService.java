package com.example.userrole.service;

import com.example.userrole.config.RedisConfigProperties;
import com.example.userrole.dto.UserRoleRequest;
import com.example.userrole.dto.UserRoleResponse;
import com.example.userrole.model.UserEntitlement;
import com.example.userrole.util.CacheKeyUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class UserRoleService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserRoleService.class);
    
    private final RedisConfigProperties redisConfig;
    private final UserRoleBackendService backendService;
    private final NearCacheService nearCacheService;
    private final Optional<RedisCacheService> redisCacheService;
    
    public UserRoleService(
        RedisConfigProperties redisConfig,
        UserRoleBackendService backendService,
        NearCacheService nearCacheService,
        @Autowired(required = false) RedisCacheService redisCacheService
    ) {
        this.redisConfig = redisConfig;
        this.backendService = backendService;
        this.nearCacheService = nearCacheService;
        this.redisCacheService = Optional.ofNullable(redisCacheService);
    }
    
    /**
     * Gets user roles with comprehensive caching strategy
     * 1. Check near cache first
     * 2. Check Redis cache if Redis is enabled
     * 3. Fetch from backend and cache the result
     */
    public UserRoleResponse getUserRoles(UserRoleRequest request) {
        String cacheKey = CacheKeyUtil.generateCacheKey(request);
        logger.debug("Getting user roles for request: {} with cache key: {}", request, cacheKey);
        
        // Step 1: Check near cache first
        UserEntitlement userEntitlement = nearCacheService.get(cacheKey);
        if (userEntitlement != null) {
            logger.debug("Near cache hit for key: {}", cacheKey);
            return createResponse(userEntitlement, "near-cache", true);
        }
        
        // Step 2: Check Redis cache if enabled
        if (redisConfig.enableRedis() && redisCacheService.isPresent()) {
            RedisCacheService redis = redisCacheService.get();
            
            // Check if we should skip Redis due to too many failures
            if (!redis.shouldFetchFromBackend()) {
                userEntitlement = redis.get(cacheKey);
                if (userEntitlement != null) {
                    logger.debug("Redis cache hit for key: {}", cacheKey);
                    // Also cache in near cache for future requests
                    nearCacheService.put(cacheKey, userEntitlement);
                    return createResponse(userEntitlement, "redis-cache", true);
                }
            } else {
                logger.warn("Skipping Redis cache due to too many failures, fetching from backend");
            }
        }
        
        // Step 3: Fetch from backend
        logger.debug("Cache miss, fetching from backend for key: {}", cacheKey);
        userEntitlement = backendService.fetchUserEntitlement(request);
        
        if (userEntitlement != null) {
            // Cache the result in both Redis (if enabled) and near cache
            cacheUserEntitlement(cacheKey, userEntitlement);
            return createResponse(userEntitlement, "backend", false);
        } else {
            throw new RuntimeException("Failed to fetch user entitlement from backend for: " + request);
        }
    }
    
    /**
     * Asynchronously gets user roles
     */
    public CompletableFuture<UserRoleResponse> getUserRolesAsync(UserRoleRequest request) {
        return CompletableFuture.supplyAsync(() -> getUserRoles(request));
    }
    
    /**
     * Refreshes cache for a specific user
     */
    public UserRoleResponse refreshUserRoles(UserRoleRequest request) {
        String cacheKey = CacheKeyUtil.generateCacheKey(request);
        logger.info("Refreshing user roles for key: {}", cacheKey);
        
        // Remove from caches
        nearCacheService.remove(cacheKey);
        redisCacheService.ifPresent(redis -> redis.delete(cacheKey));
        
        // Fetch fresh data from backend
        UserEntitlement userEntitlement = backendService.fetchUserEntitlement(request);
        
        if (userEntitlement != null) {
            cacheUserEntitlement(cacheKey, userEntitlement);
            return createResponse(userEntitlement, "backend-refresh", false);
        } else {
            throw new RuntimeException("Failed to refresh user entitlement from backend for: " + request);
        }
    }
    
    /**
     * Invalidates cache for a specific user
     */
    public void invalidateUserRoles(UserRoleRequest request) {
        String cacheKey = CacheKeyUtil.generateCacheKey(request);
        logger.info("Invalidating user roles cache for key: {}", cacheKey);
        
        nearCacheService.remove(cacheKey);
        redisCacheService.ifPresent(redis -> redis.delete(cacheKey));
    }
    
    /**
     * Checks if entitlement cache map is available (from near cache or Redis)
     */
    public boolean hasEntitlementCacheMap(UserRoleRequest request) {
        String cacheKey = CacheKeyUtil.generateCacheKey(request);
        
        // Check near cache first
        if (nearCacheService.get(cacheKey) != null) {
            return true;
        }
        
        // Check Redis cache
        return redisCacheService.map(redis -> redis.exists(cacheKey)).orElse(false);
    }
    
    /**
     * Gets cache statistics
     */
    public CacheStatistics getCacheStatistics() {
        int nearCacheSize = nearCacheService.size();
        
        RedisCacheService.CacheStats redisStats = redisCacheService
            .map(RedisCacheService::getStats)
            .orElse(new RedisCacheService.CacheStats(0, 0));
        
        boolean redisHealthy = redisCacheService
            .map(RedisCacheService::isHealthy)
            .orElse(false);
        
        return new CacheStatistics(
            nearCacheSize,
            redisStats.retryCount(),
            redisStats.timeoutCount(),
            redisHealthy,
            backendService.isHealthy()
        );
    }
    
    /**
     * Caches user entitlement in both near cache and Redis
     */
    private void cacheUserEntitlement(String cacheKey, UserEntitlement userEntitlement) {
        // Always cache in near cache
        nearCacheService.put(cacheKey, userEntitlement);
        
        // Cache in Redis if enabled and healthy
        if (redisConfig.enableRedis() && redisCacheService.isPresent()) {
            RedisCacheService redis = redisCacheService.get();
            if (!redis.shouldFetchFromBackend()) {
                redis.put(cacheKey, userEntitlement);
            }
        }
    }
    
    /**
     * Creates response DTO from UserEntitlement
     */
    private UserRoleResponse createResponse(UserEntitlement entitlement, String source, boolean fromCache) {
        return new UserRoleResponse(
            entitlement.getUsername(),
            entitlement.getIbd(),
            entitlement.getProductCode(),
            entitlement.getEntitlements(),
            entitlement.getTotalRoleCount(),
            entitlement.getLastUpdated(),
            source,
            fromCache
        );
    }
    
    /**
     * Cache statistics record
     */
    public record CacheStatistics(
        int nearCacheSize,
        int redisRetryCount,
        int redisTimeoutCount,
        boolean redisHealthy,
        boolean backendHealthy
    ) {}
}