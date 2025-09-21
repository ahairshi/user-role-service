package com.example.userrole.util;

import com.example.userrole.dto.UserRoleRequest;

public final class CacheKeyUtil {
    
    private static final String KEY_PREFIX = "user:roles:";
    private static final String KEY_SEPARATOR = ":";
    
    private CacheKeyUtil() {
        // Utility class
    }
    
    /**
     * Generates a cache key for user entitlements
     */
    public static String generateCacheKey(String username, String ibd, String productCode) {
        return KEY_PREFIX + String.join(KEY_SEPARATOR, username, ibd, productCode);
    }
    
    /**
     * Generates a cache key from UserRoleRequest
     */
    public static String generateCacheKey(UserRoleRequest request) {
        return generateCacheKey(request.username(), request.ibd(), request.productCode());
    }
    
    /**
     * Extracts username from cache key
     */
    public static String extractUsername(String cacheKey) {
        if (cacheKey == null || !cacheKey.startsWith(KEY_PREFIX)) {
            throw new IllegalArgumentException("Invalid cache key format");
        }
        String[] parts = cacheKey.substring(KEY_PREFIX.length()).split(KEY_SEPARATOR);
        return parts.length > 0 ? parts[0] : null;
    }
}