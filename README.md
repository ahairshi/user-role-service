# User Role Service

A Spring Boot microservice for managing user roles and entitlements with Redis caching and near cache support.

## Features

- **Multi-level Caching**: Near cache (client-side) + Redis cache
- **Redis Connection Pooling**: Uses Jedis with connection pooling
- **Retry Logic**: Automatic retry with exponential backoff for Redis operations
- **Fallback Strategy**: Automatically falls back to backend when Redis is unavailable
- **Health Monitoring**: Cache statistics and health endpoints
- **Async Support**: Asynchronous role fetching
- **Comprehensive Logging**: Structured logging with performance metrics

## Architecture

```
Client Request → Near Cache → Redis Cache → Backend Service
                    ↓            ↓            ↓
                 Cache Hit    Cache Hit   Fresh Data
```

### Caching Strategy

1. **Near Cache Check**: First check client-side cache (fastest)
2. **Redis Cache Check**: If near cache miss, check Redis
3. **Backend Fetch**: If both caches miss, fetch from backend
4. **Cache Population**: Store result in both Redis and near cache

## Configuration

### Redis Settings

```properties
# Enable/disable Redis
app.redis.enable-redis=true

# Connection settings
app.redis.host=localhost
app.redis.port=6379
app.redis.connection-timeout=2000
app.redis.socket-timeout=2000

# Retry configuration
app.redis.max-retries=3
app.redis.retry-delay-ms=200

# Connection pool
app.redis.pool.max-total=20
app.redis.pool.max-idle=10
app.redis.pool.min-idle=2

# Cache TTL
app.redis.cache.default-ttl-seconds=1800
app.redis.cache.near-cache-max-size=1000
app.redis.cache.near-cache-ttl-seconds=300
```

## API Endpoints

### Get User Roles

```bash
# POST request with JSON body
curl -X POST http://localhost:8080/api/v1/user-roles/entitlements \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "ibd": "TRADING",
    "productCode": "EQUITIES"
  }'

# GET request with query parameters
curl "http://localhost:8080/api/v1/user-roles/entitlements?username=john.doe&ibd=TRADING&productCode=EQUITIES"
```

### Async User Roles

```bash
curl -X POST http://localhost:8080/api/v1/user-roles/entitlements/async \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "ibd": "TRADING",
    "productCode": "EQUITIES"
  }'
```

### Cache Management

```bash
# Refresh cache (force backend fetch)
curl -X POST http://localhost:8080/api/v1/user-roles/entitlements/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "ibd": "TRADING",
    "productCode": "EQUITIES"
  }'

# Invalidate cache
curl -X DELETE http://localhost:8080/api/v1/user-roles/entitlements/cache \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "ibd": "TRADING",
    "productCode": "EQUITIES"
  }'

# Check cache existence
curl -X POST http://localhost:8080/api/v1/user-roles/entitlements/exists \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "ibd": "TRADING",
    "productCode": "EQUITIES"
  }'
```

### Cache Statistics

```bash
curl http://localhost:8080/api/v1/user-roles/cache/stats
```

## Response Format

```json
{
  "username": "john.doe",
  "ibd": "TRADING",
  "productCode": "EQUITIES",
  "entitlements": {
    "ALL_ENTITLEMENT": [
      {
        "roleId": "ROLE_USER",
        "roleName": "Standard User",
        "description": "Basic user access",
        "active": true
      }
    ],
    "NPNX_ENTITLEMENT": [
      {
        "roleId": "NPNX_TRADER",
        "roleName": "NPNX Trading Role",
        "description": "Trading access for NPNX products",
        "active": true
      }
    ],
    "ASDS_ENTITLEMENT": [
      {
        "roleId": "ASDS_ADMIN",
        "roleName": "ASDS Administrator",
        "description": "Administrative access to ASDS",
        "active": true
      }
    ]
  },
  "totalRoleCount": 7,
  "lastUpdated": "2024-01-15T10:30:45Z",
  "source": "redis-cache",
  "fromCache": true
}
```

## Running the Application

### Prerequisites

- Java 17+
- Maven 3.6+
- Redis server (optional, can run without Redis)

### With Redis

1. Start Redis server:
   ```bash
   redis-server
   ```

2. Run the application:
   ```bash
   mvn spring-boot:run
   ```

### Without Redis (Fallback Mode)

```bash
mvn spring-boot:run -Dspring.profiles.active=no-redis
```

## Dependencies

- **Spring Boot 3.1.5**: Core framework
- **Jedis 4.4.6**: Redis client with connection pooling
- **Jackson**: JSON processing
- **Spring Boot Validation**: Request validation
- **Spring Boot Actuator**: Health monitoring

## Key Classes

- `UserRoleService`: Main orchestration service
- `RedisCacheService`: Redis operations with retry logic
- `NearCacheService`: Client-side caching
- `MockUserRoleBackendService`: Mock backend implementation
- `UserRoleController`: REST API endpoints
- `RedisConfig`: Redis connection configuration

## Performance Features

- **Connection Pooling**: Efficient Redis connection management
- **Near Cache**: Sub-millisecond cache hits
- **Async Operations**: Non-blocking role fetching
- **Retry Logic**: Resilient Redis operations
- **Circuit Breaker**: Automatic fallback on Redis failures

## Monitoring

The service exposes health and metrics endpoints:

- `GET /actuator/health` - Application health
- `GET /actuator/metrics` - Application metrics
- `GET /api/v1/user-roles/cache/stats` - Cache statistics

## Testing

Run tests with:

```bash
mvn test
```

## Building

Build the application:

```bash
mvn clean package
```

This creates a JAR file in the `target/` directory that can be deployed.