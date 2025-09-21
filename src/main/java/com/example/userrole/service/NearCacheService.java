package com.example.userrole.service;

import com.example.userrole.config.RedisConfigProperties;
import com.example.userrole.model.UserEntitlement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
public class NearCacheService {
    
    private static final Logger logger = LoggerFactory.getLogger(NearCacheService.class);
    
    private final ConcurrentHashMap<String, CacheEntry> nearCache = new ConcurrentHashMap<>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final RedisConfigProperties.Cache cacheConfig;
    
    public NearCacheService(RedisConfigProperties redisConfigProperties) {
        this.cacheConfig = redisConfigProperties.cache();
    }
    
    public UserEntitlement get(String key) {
        lock.readLock().lock();
        try {
            CacheEntry entry = nearCache.get(key);
            if (entry != null && !entry.isExpired()) {
                logger.debug("Near cache hit for key: {}", key);
                return entry.getValue();
            }
            
            if (entry != null && entry.isExpired()) {
                logger.debug("Near cache entry expired for key: {}", key);
                remove(key);
            }
            
            return null;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public void put(String key, UserEntitlement value) {
        if (value == null) return;
        
        lock.writeLock().lock();
        try {
            // Check if cache is full and evict if necessary
            if (nearCache.size() >= cacheConfig.nearCacheMaxSize()) {
                evictOldestEntry();
            }
            
            CacheEntry entry = new CacheEntry(value, Instant.now().plusSeconds(cacheConfig.nearCacheTtlSeconds()));
            nearCache.put(key, entry);
            logger.debug("Added entry to near cache for key: {}", key);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    public void remove(String key) {
        lock.writeLock().lock();
        try {
            nearCache.remove(key);
            logger.debug("Removed entry from near cache for key: {}", key);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    public void clear() {
        lock.writeLock().lock();
        try {
            nearCache.clear();
            logger.info("Near cache cleared");
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    public int size() {
        lock.readLock().lock();
        try {
            return nearCache.size();
        } finally {
            lock.readLock().unlock();
        }
    }
    
    private void evictOldestEntry() {
        // Simple LRU-like eviction - remove the entry with earliest creation time
        String oldestKey = nearCache.entrySet().stream()
            .min((e1, e2) -> e1.getValue().getCreatedAt().compareTo(e2.getValue().getCreatedAt()))
            .map(entry -> entry.getKey())
            .orElse(null);
            
        if (oldestKey != null) {
            nearCache.remove(oldestKey);
            logger.debug("Evicted oldest entry from near cache: {}", oldestKey);
        }
    }
    
    private static class CacheEntry {
        private final UserEntitlement value;
        private final Instant expiresAt;
        private final Instant createdAt;
        
        public CacheEntry(UserEntitlement value, Instant expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
            this.createdAt = Instant.now();
        }
        
        public UserEntitlement getValue() { return value; }
        public Instant getCreatedAt() { return createdAt; }
        
        public boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}