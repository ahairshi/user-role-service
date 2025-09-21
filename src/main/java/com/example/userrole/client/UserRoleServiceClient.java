package com.example.userrole.client;

import com.example.userrole.api.UserRoleServiceAPI;
import com.example.userrole.api.impl.UserRoleServiceAPIImpl;
import com.example.userrole.config.RedisConfigProperties;
import com.example.userrole.factory.UserRoleServiceFactory;
import com.example.userrole.service.UserRoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Client factory for external modules to obtain UserRoleServiceAPI instances.
 * This is the main entry point for other Maven modules to use the User Role Service.
 */
public class UserRoleServiceClient {
    
    private static final Logger logger = LoggerFactory.getLogger(UserRoleServiceClient.class);
    private static final ConcurrentHashMap<String, UserRoleServiceAPI> clientInstances = new ConcurrentHashMap<>();
    
    private UserRoleServiceClient() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Gets a UserRoleServiceAPI instance with default configuration
     * This is the most commonly used method for external modules.
     * 
     * @return UserRoleServiceAPI instance with default Redis configuration
     */
    public static UserRoleServiceAPI getInstance() {
        return getInstance("default");
    }
    
    /**
     * Gets a UserRoleServiceAPI instance without Redis (near cache only)
     * Use this when Redis is not available or not desired.
     * 
     * @return UserRoleServiceAPI instance with only near cache enabled
     */
    public static UserRoleServiceAPI getInstanceWithoutRedis() {
        return getInstance("no-redis", false, null, 0, null, 0);
    }
    
    /**
     * Gets a named UserRoleServiceAPI instance with default configuration
     * Use this when you need multiple instances in the same application.
     * 
     * @param instanceName unique name for this client instance
     * @return UserRoleServiceAPI instance
     */
    public static UserRoleServiceAPI getInstance(String instanceName) {
        return getInstance(instanceName, true, "localhost", 6379, null, 0);
    }
    
    /**
     * Gets a UserRoleServiceAPI instance with custom Redis host and port
     * 
     * @param instanceName unique name for this client instance
     * @param redisHost Redis server host
     * @param redisPort Redis server port
     * @return UserRoleServiceAPI instance
     */
    public static UserRoleServiceAPI getInstance(String instanceName, String redisHost, int redisPort) {
        return getInstance(instanceName, true, redisHost, redisPort, null, 0);
    }
    
    /**
     * Gets a UserRoleServiceAPI instance with full Redis configuration
     * 
     * @param instanceName unique name for this client instance
     * @param redisHost Redis server host
     * @param redisPort Redis server port
     * @param password Redis password (can be null)
     * @param database Redis database number
     * @return UserRoleServiceAPI instance
     */
    public static UserRoleServiceAPI getInstance(String instanceName, String redisHost, int redisPort, 
                                                String password, int database) {
        return getInstance(instanceName, true, redisHost, redisPort, password, database);
    }
    
    /**
     * Gets a UserRoleServiceAPI instance with custom Redis configuration object
     * 
     * @param instanceName unique name for this client instance
     * @param redisConfig complete Redis configuration
     * @return UserRoleServiceAPI instance
     */
    public static UserRoleServiceAPI getInstance(String instanceName, RedisConfigProperties redisConfig) {
        return clientInstances.computeIfAbsent(instanceName, key -> {
            logger.info("Creating new UserRoleServiceAPI client instance: {}", instanceName);
            UserRoleService service = UserRoleServiceFactory.getInstance(instanceName, redisConfig);
            return new UserRoleServiceAPIImpl(service);
        });
    }
    
    /**
     * Internal method to create client instances
     */
    private static UserRoleServiceAPI getInstance(String instanceName, boolean enableRedis, 
                                                 String redisHost, int redisPort, 
                                                 String password, int database) {
        return clientInstances.computeIfAbsent(instanceName, key -> {
            logger.info("Creating new UserRoleServiceAPI client instance: {} (Redis: {}:{})", 
                       instanceName, redisHost, redisPort);
            
            UserRoleService service;
            if (enableRedis && redisHost != null) {
                service = UserRoleServiceFactory.getInstance(instanceName, redisHost, redisPort, password, database);
            } else {
                service = UserRoleServiceFactory.getInstanceWithoutRedis();
            }
            
            return new UserRoleServiceAPIImpl(service);
        });
    }
    
    /**
     * Closes a specific client instance and releases its resources
     * 
     * @param instanceName name of the instance to close
     */
    public static void closeInstance(String instanceName) {
        UserRoleServiceAPI instance = clientInstances.remove(instanceName);
        if (instance != null) {
            logger.info("Closed UserRoleServiceAPI client instance: {}", instanceName);
            // Close the underlying service factory instance
            UserRoleServiceFactory.closeInstance(instanceName);
        }
    }
    
    /**
     * Closes all client instances and releases all resources
     * Call this during application shutdown.
     */
    public static void closeAllInstances() {
        logger.info("Closing all UserRoleServiceAPI client instances");
        clientInstances.clear();
        UserRoleServiceFactory.closeAllInstances();
    }
    
    /**
     * Gets the number of active client instances
     * 
     * @return number of active instances
     */
    public static int getInstanceCount() {
        return clientInstances.size();
    }
    
    /**
     * Checks if a client instance with the given name exists
     * 
     * @param instanceName instance name to check
     * @return true if instance exists
     */
    public static boolean hasInstance(String instanceName) {
        return clientInstances.containsKey(instanceName);
    }
    
    /**
     * Builder class for more complex configurations
     */
    public static class Builder {
        private String instanceName = "default";
        private boolean enableRedis = true;
        private String redisHost = "localhost";
        private int redisPort = 6379;
        private String password;
        private int database = 0;
        private int connectionTimeout = 2000;
        private int socketTimeout = 2000;
        private int maxRetries = 3;
        private long retryDelayMs = 200L;
        private int ttlSeconds = 1800;
        private int nearCacheMaxSize = 1000;
        private int nearCacheTtlSeconds = 300;
        
        public Builder instanceName(String instanceName) {
            this.instanceName = instanceName;
            return this;
        }
        
        public Builder enableRedis(boolean enable) {
            this.enableRedis = enable;
            return this;
        }
        
        public Builder redisHost(String host) {
            this.redisHost = host;
            return this;
        }
        
        public Builder redisPort(int port) {
            this.redisPort = port;
            return this;
        }
        
        public Builder password(String password) {
            this.password = password;
            return this;
        }
        
        public Builder database(int database) {
            this.database = database;
            return this;
        }
        
        public Builder connectionTimeout(int timeout) {
            this.connectionTimeout = timeout;
            return this;
        }
        
        public Builder socketTimeout(int timeout) {
            this.socketTimeout = timeout;
            return this;
        }
        
        public Builder maxRetries(int retries) {
            this.maxRetries = retries;
            return this;
        }
        
        public Builder retryDelayMs(long delay) {
            this.retryDelayMs = delay;
            return this;
        }
        
        public Builder ttlSeconds(int ttl) {
            this.ttlSeconds = ttl;
            return this;
        }
        
        public Builder nearCacheMaxSize(int size) {
            this.nearCacheMaxSize = size;
            return this;
        }
        
        public Builder nearCacheTtlSeconds(int ttl) {
            this.nearCacheTtlSeconds = ttl;
            return this;
        }
        
        public UserRoleServiceAPI build() {
            RedisConfigProperties.Pool pool = new RedisConfigProperties.Pool(
                20, 10, 2, true, false, true
            );
            
            RedisConfigProperties.Cache cache = new RedisConfigProperties.Cache(
                ttlSeconds, nearCacheMaxSize, nearCacheTtlSeconds
            );
            
            RedisConfigProperties config = new RedisConfigProperties(
                enableRedis, redisHost, redisPort, password, database,
                connectionTimeout, socketTimeout, maxRetries, retryDelayMs,
                pool, cache
            );
            
            return getInstance(instanceName, config);
        }
    }
    
    /**
     * Creates a new builder for complex configurations
     * 
     * @return Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }
}