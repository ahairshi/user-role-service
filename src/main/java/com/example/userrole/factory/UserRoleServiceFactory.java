package com.example.userrole.factory;

import com.example.userrole.config.RedisConfigProperties;
import com.example.userrole.service.*;
import com.example.userrole.service.impl.MockUserRoleBackendService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Factory class for creating UserRoleService instances in multi-module environments.
 * This factory provides thread-safe getInstance methods and manages service lifecycle.
 */
public class UserRoleServiceFactory {
    
    private static final Logger logger = LoggerFactory.getLogger(UserRoleServiceFactory.class);
    private static final ConcurrentHashMap<String, UserRoleService> instances = new ConcurrentHashMap<>();
    private static final ReentrantLock lock = new ReentrantLock();
    
    // Default configuration constants
    private static final String DEFAULT_REDIS_HOST = "localhost";
    private static final int DEFAULT_REDIS_PORT = 6379;
    private static final int DEFAULT_CONNECTION_TIMEOUT = 2000;
    private static final int DEFAULT_SOCKET_TIMEOUT = 2000;
    private static final int DEFAULT_MAX_RETRIES = 3;
    private static final long DEFAULT_RETRY_DELAY_MS = 200L;
    private static final int DEFAULT_TTL_SECONDS = 1800;
    private static final int DEFAULT_NEAR_CACHE_MAX_SIZE = 1000;
    private static final int DEFAULT_NEAR_CACHE_TTL_SECONDS = 300;
    
    private UserRoleServiceFactory() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Gets a UserRoleService instance with default configuration (Redis enabled)
     * @return UserRoleService instance
     */
    public static UserRoleService getInstance() {
        return getInstance("default", true, createDefaultRedisConfig());
    }
    
    /**
     * Gets a UserRoleService instance with Redis disabled (near cache only)
     * @return UserRoleService instance
     */
    public static UserRoleService getInstanceWithoutRedis() {
        return getInstance("no-redis", false, createDefaultRedisConfig());
    }
    
    /**
     * Gets a UserRoleService instance with custom Redis configuration
     * @param instanceName unique name for this instance
     * @param redisConfig Redis configuration
     * @return UserRoleService instance
     */
    public static UserRoleService getInstance(String instanceName, RedisConfigProperties redisConfig) {
        return getInstance(instanceName, redisConfig.enableRedis(), redisConfig);
    }
    
    /**
     * Gets a UserRoleService instance with custom Redis host and port
     * @param instanceName unique name for this instance
     * @param redisHost Redis host
     * @param redisPort Redis port
     * @return UserRoleService instance
     */
    public static UserRoleService getInstance(String instanceName, String redisHost, int redisPort) {
        RedisConfigProperties config = createRedisConfig(redisHost, redisPort, null, 0);
        return getInstance(instanceName, true, config);
    }
    
    /**
     * Gets a UserRoleService instance with custom Redis configuration
     * @param instanceName unique name for this instance
     * @param redisHost Redis host
     * @param redisPort Redis port
     * @param password Redis password (can be null)
     * @param database Redis database number
     * @return UserRoleService instance
     */
    public static UserRoleService getInstance(String instanceName, String redisHost, int redisPort, 
                                            String password, int database) {
        RedisConfigProperties config = createRedisConfig(redisHost, redisPort, password, database);
        return getInstance(instanceName, true, config);
    }
    
    /**
     * Internal method to create or retrieve UserRoleService instances
     */
    private static UserRoleService getInstance(String instanceName, boolean enableRedis, 
                                             RedisConfigProperties redisConfig) {
        return instances.computeIfAbsent(instanceName, key -> {
            lock.lock();
            try {
                logger.info("Creating new UserRoleService instance: {} (Redis enabled: {})", 
                           instanceName, enableRedis);
                return createUserRoleService(enableRedis, redisConfig);
            } finally {
                lock.unlock();
            }
        });
    }
    
    /**
     * Creates a new UserRoleService with the specified configuration
     */
    private static UserRoleService createUserRoleService(boolean enableRedis, 
                                                        RedisConfigProperties redisConfig) {
        // Create ObjectMapper
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        
        // Create near cache service
        NearCacheService nearCacheService = new NearCacheService(redisConfig);
        
        // Create backend service (using mock for now, can be replaced)
        UserRoleBackendService backendService = new MockUserRoleBackendService();
        
        // Create Redis cache service if enabled
        RedisCacheService redisCacheService = null;
        if (enableRedis && redisConfig != null) {
            try {
                JedisPool jedisPool = createJedisPool(redisConfig);
                redisCacheService = new RedisCacheService(jedisPool, redisConfig, objectMapper);
                logger.info("Redis cache service initialized successfully");
            } catch (Exception e) {
                logger.error("Failed to initialize Redis cache service, falling back to near cache only", e);
            }
        }
        
        // Create and return the main service
        return new UserRoleService(redisConfig, backendService, nearCacheService, redisCacheService);
    }
    
    /**
     * Creates a JedisPool with the specified configuration
     */
    private static JedisPool createJedisPool(RedisConfigProperties config) {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        
        RedisConfigProperties.Pool pool = config.pool();
        poolConfig.setMaxTotal(pool.maxTotal());
        poolConfig.setMaxIdle(pool.maxIdle());
        poolConfig.setMinIdle(pool.minIdle());
        poolConfig.setTestOnBorrow(pool.testOnBorrow());
        poolConfig.setTestOnReturn(pool.testOnReturn());
        poolConfig.setTestWhileIdle(pool.testWhileIdle());
        
        // Additional pool configurations
        poolConfig.setBlockWhenExhausted(true);
        poolConfig.setMaxWaitMillis(2000);
        poolConfig.setTimeBetweenEvictionRunsMillis(30000);
        poolConfig.setMinEvictableIdleTimeMillis(60000);
        poolConfig.setNumTestsPerEvictionRun(3);
        
        if (StringUtils.hasText(config.password())) {
            return new JedisPool(
                poolConfig,
                config.host(),
                config.port(),
                config.connectionTimeout(),
                config.socketTimeout(),
                config.password(),
                config.database(),
                null
            );
        } else {
            return new JedisPool(
                poolConfig,
                config.host(),
                config.port(),
                config.connectionTimeout(),
                config.socketTimeout(),
                config.database()
            );
        }
    }
    
    /**
     * Creates default Redis configuration
     */
    private static RedisConfigProperties createDefaultRedisConfig() {
        return createRedisConfig(DEFAULT_REDIS_HOST, DEFAULT_REDIS_PORT, null, 0);
    }
    
    /**
     * Creates Redis configuration with specified parameters
     */
    private static RedisConfigProperties createRedisConfig(String host, int port, String password, int database) {
        RedisConfigProperties.Pool pool = new RedisConfigProperties.Pool(
            20, // maxTotal
            10, // maxIdle
            2,  // minIdle
            true, // testOnBorrow
            false, // testOnReturn
            true  // testWhileIdle
        );
        
        RedisConfigProperties.Cache cache = new RedisConfigProperties.Cache(
            DEFAULT_TTL_SECONDS,
            DEFAULT_NEAR_CACHE_MAX_SIZE,
            DEFAULT_NEAR_CACHE_TTL_SECONDS
        );
        
        return new RedisConfigProperties(
            true, // enableRedis
            host,
            port,
            password,
            database,
            DEFAULT_CONNECTION_TIMEOUT,
            DEFAULT_SOCKET_TIMEOUT,
            DEFAULT_MAX_RETRIES,
            DEFAULT_RETRY_DELAY_MS,
            pool,
            cache
        );
    }
    
    /**
     * Closes and removes a specific instance
     * @param instanceName name of the instance to close
     */
    public static void closeInstance(String instanceName) {
        lock.lock();
        try {
            UserRoleService instance = instances.remove(instanceName);
            if (instance != null) {
                logger.info("Closed UserRoleService instance: {}", instanceName);
                // Additional cleanup can be added here if needed
            }
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Closes all instances and cleans up resources
     */
    public static void closeAllInstances() {
        lock.lock();
        try {
            logger.info("Closing all UserRoleService instances");
            instances.clear();
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Returns the number of active instances
     */
    public static int getInstanceCount() {
        return instances.size();
    }
    
    /**
     * Checks if an instance with the given name exists
     */
    public static boolean hasInstance(String instanceName) {
        return instances.containsKey(instanceName);
    }
}