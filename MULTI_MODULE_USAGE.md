# Multi-Module Usage Guide

This document explains how to use the User Role Service as a dependency in other Maven modules.

## Overview

The User Role Service has been designed to be used as a library module in multi-module Maven projects. It provides a clean API through the `UserRoleServiceClient` class with getInstance methods.

## Maven Dependency

To use this module in another Maven project, add it as a dependency in your `pom.xml`:

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>user-role-service</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Basic Usage

### Simple Usage with Default Configuration

```java
import com.example.userrole.client.UserRoleServiceClient;
import com.example.userrole.api.UserRoleServiceAPI;
import com.example.userrole.dto.UserRoleResponse;

// Get service instance with default configuration (Redis on localhost:6379)
UserRoleServiceAPI roleService = UserRoleServiceClient.getInstance();

// Get user roles
UserRoleResponse response = roleService.getUserRoles("john.doe", "TRADING", "EQUITIES");

// Print results
System.out.println("Total roles: " + response.totalRoleCount());
System.out.println("Source: " + response.source());
```

### Usage Without Redis (Near Cache Only)

```java
import com.example.userrole.client.UserRoleServiceClient;
import com.example.userrole.api.UserRoleServiceAPI;

// Get service instance without Redis (uses only near cache)
UserRoleServiceAPI roleService = UserRoleServiceClient.getInstanceWithoutRedis();

// Use the service normally
UserRoleResponse response = roleService.getUserRoles("jane.smith", "RESEARCH", "BONDS");
```

### Custom Redis Configuration

```java
import com.example.userrole.client.UserRoleServiceClient;
import com.example.userrole.api.UserRoleServiceAPI;

// Get service instance with custom Redis host and port
UserRoleServiceAPI roleService = UserRoleServiceClient.getInstance(
    "my-app-instance", 
    "redis-server.company.com", 
    6380
);

// With password and database
UserRoleServiceAPI roleService2 = UserRoleServiceClient.getInstance(
    "secure-instance",
    "redis-server.company.com", 
    6380,
    "my-redis-password",
    2  // database number
);
```

## Advanced Usage

### Using the Builder Pattern

```java
import com.example.userrole.client.UserRoleServiceClient;
import com.example.userrole.api.UserRoleServiceAPI;

UserRoleServiceAPI roleService = UserRoleServiceClient.builder()
    .instanceName("my-custom-instance")
    .redisHost("my-redis-server.com")
    .redisPort(6379)
    .password("secure-password")
    .database(1)
    .connectionTimeout(3000)
    .socketTimeout(3000)
    .maxRetries(5)
    .ttlSeconds(3600)  // 1 hour cache TTL
    .nearCacheMaxSize(2000)
    .nearCacheTtlSeconds(600)  // 10 minutes near cache TTL
    .build();
```

### Multiple Service Instances

```java
// You can have multiple instances with different configurations
UserRoleServiceAPI prodService = UserRoleServiceClient.getInstance(
    "production", "prod-redis.company.com", 6379
);

UserRoleServiceAPI devService = UserRoleServiceClient.getInstance(
    "development", "dev-redis.company.com", 6379
);

UserRoleServiceAPI localService = UserRoleServiceClient.getInstanceWithoutRedis();
```

## API Methods

### Synchronous Operations

```java
UserRoleServiceAPI roleService = UserRoleServiceClient.getInstance();

// Get user roles
UserRoleResponse response = roleService.getUserRoles("username", "IBD", "PRODUCT");

// Get specific entitlement type roles
List<Role> allRoles = roleService.getUserRolesByEntitlement(
    "username", "IBD", "PRODUCT", EntitlementType.ALL_ENTITLEMENT
);

// Get all entitlements as map
Map<EntitlementType, List<Role>> entitlements = roleService.getAllUserEntitlements(
    "username", "IBD", "PRODUCT"
);

// Get total role count
int totalRoles = roleService.getTotalRoleCount("username", "IBD", "PRODUCT");

// Check if user has cached entitlements
boolean hasCached = roleService.hasEntitlementCacheMap("username", "IBD", "PRODUCT");

// Refresh user roles (force backend fetch)
UserRoleResponse refreshed = roleService.refreshUserRoles("username", "IBD", "PRODUCT");

// Invalidate cache
roleService.invalidateUserRoles("username", "IBD", "PRODUCT");
```

### Asynchronous Operations

```java
import java.util.concurrent.CompletableFuture;

UserRoleServiceAPI roleService = UserRoleServiceClient.getInstance();

// Async get user roles
CompletableFuture<UserRoleResponse> futureResponse = 
    roleService.getUserRolesAsync("username", "IBD", "PRODUCT");

// Handle the result
futureResponse.thenAccept(response -> {
    System.out.println("Got " + response.totalRoleCount() + " roles");
}).exceptionally(throwable -> {
    System.err.println("Error: " + throwable.getMessage());
    return null;
});
```

### Using Request Objects

```java
import com.example.userrole.dto.UserRoleRequest;

UserRoleRequest request = new UserRoleRequest("username", "IBD", "PRODUCT");

// All methods accept request objects as well
UserRoleResponse response = roleService.getUserRoles(request);
CompletableFuture<UserRoleResponse> asyncResponse = roleService.getUserRolesAsync(request);
roleService.refreshUserRoles(request);
roleService.invalidateUserRoles(request);
boolean hasCached = roleService.hasEntitlementCacheMap(request);
```

## Monitoring and Management

### Health Check

```java
UserRoleServiceAPI roleService = UserRoleServiceClient.getInstance();

if (roleService.isHealthy()) {
    System.out.println("Service is healthy");
} else {
    System.out.println("Service is unhealthy");
}
```

### Cache Statistics

```java
Object stats = roleService.getCacheStatistics();
System.out.println("Cache stats: " + stats);
```

### Instance Management

```java
// Check if instance exists
boolean exists = UserRoleServiceClient.hasInstance("my-instance");

// Get number of active instances
int count = UserRoleServiceClient.getInstanceCount();

// Close specific instance
UserRoleServiceClient.closeInstance("my-instance");

// Close all instances (call during application shutdown)
UserRoleServiceClient.closeAllInstances();
```

## Error Handling

```java
try {
    UserRoleResponse response = roleService.getUserRoles("username", "IBD", "PRODUCT");
    // Process response
} catch (Exception e) {
    logger.error("Failed to get user roles", e);
    // Handle error - service will fallback to backend if Redis fails
}
```

## Best Practices

### 1. **Instance Naming**
Use meaningful instance names when you need multiple instances:
```java
UserRoleServiceAPI prodService = UserRoleServiceClient.getInstance("production");
UserRoleServiceAPI testService = UserRoleServiceClient.getInstance("testing");
```

### 2. **Lifecycle Management**
Always close instances during application shutdown:
```java
@PreDestroy
public void cleanup() {
    UserRoleServiceClient.closeAllInstances();
}
```

### 3. **Configuration Management**
Use external configuration for Redis settings:
```java
@Value("${app.redis.host}")
private String redisHost;

@Value("${app.redis.port}")
private int redisPort;

@PostConstruct
public void init() {
    roleService = UserRoleServiceClient.getInstance("app", redisHost, redisPort);
}
```

### 4. **Async Processing**
Use async methods for better performance in high-throughput scenarios:
```java
List<CompletableFuture<UserRoleResponse>> futures = usernames.stream()
    .map(username -> roleService.getUserRolesAsync(username, ibd, product))
    .collect(Collectors.toList());

CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
    .thenRun(() -> {
        // All requests completed
        List<UserRoleResponse> responses = futures.stream()
            .map(CompletableFuture::join)
            .collect(Collectors.toList());
    });
```

## Integration Examples

### Spring Boot Integration

```java
@Configuration
public class UserRoleConfig {
    
    @Value("${app.userrole.redis.host:localhost}")
    private String redisHost;
    
    @Value("${app.userrole.redis.port:6379}")
    private int redisPort;
    
    @Bean
    public UserRoleServiceAPI userRoleService() {
        return UserRoleServiceClient.getInstance("spring-app", redisHost, redisPort);
    }
    
    @PreDestroy
    public void cleanup() {
        UserRoleServiceClient.closeAllInstances();
    }
}
```

### Service Layer Integration

```java
@Service
public class UserAuthorizationService {
    
    private final UserRoleServiceAPI roleService;
    
    public UserAuthorizationService() {
        this.roleService = UserRoleServiceClient.getInstance();
    }
    
    public boolean hasPermission(String username, String ibd, String product, String permission) {
        try {
            UserRoleResponse response = roleService.getUserRoles(username, ibd, product);
            return response.entitlements().values().stream()
                .flatMap(List::stream)
                .anyMatch(role -> role.getRoleName().contains(permission));
        } catch (Exception e) {
            logger.error("Error checking permissions for user: {}", username, e);
            return false; // Fail secure
        }
    }
}
```

## Troubleshooting

### Common Issues

1. **Redis Connection Errors**: The service automatically falls back to near cache only
2. **Memory Issues**: Adjust near cache size using builder pattern
3. **Performance**: Use async methods and consider multiple instances for load balancing

### Logging

Enable debug logging to see cache hit/miss information:
```properties
logging.level.com.example.userrole=DEBUG
```

This will help you understand the caching behavior and optimize your usage patterns.