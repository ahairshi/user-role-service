package com.example.userrole.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@ConfigurationProperties(prefix = "app.redis")
@Validated
public record RedisConfigProperties(
    @NotNull Boolean enableRedis,
    @NotBlank String host,
    @Min(1) @Max(65535) Integer port,
    String password,
    @Min(0) Integer database,
    @Min(1000) Integer connectionTimeout,
    @Min(1000) Integer socketTimeout,
    @Min(1) Integer maxRetries,
    @Min(100) Long retryDelayMs,
    Pool pool,
    Cache cache
) {
    
    public record Pool(
        @Min(1) Integer maxTotal,
        @Min(0) Integer maxIdle,
        @Min(0) Integer minIdle,
        @NotNull Boolean testOnBorrow,
        @NotNull Boolean testOnReturn,
        @NotNull Boolean testWhileIdle
    ) {}
    
    public record Cache(
        @Min(60) Integer defaultTtlSeconds,
        @Min(1) Integer nearCacheMaxSize,
        @Min(60) Integer nearCacheTtlSeconds
    ) {}
}