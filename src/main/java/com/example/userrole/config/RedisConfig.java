package com.example.userrole.config;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import redis.clients.jedis.Protocol;

@Configuration
@ConditionalOnProperty(name = "app.redis.enable-redis", havingValue = "true")
public class RedisConfig {

    @Bean
    public JedisPoolConfig jedisPoolConfig(RedisConfigProperties properties) {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        
        RedisConfigProperties.Pool pool = properties.pool();
        poolConfig.setMaxTotal(pool.maxTotal());
        poolConfig.setMaxIdle(pool.maxIdle());
        poolConfig.setMinIdle(pool.minIdle());
        poolConfig.setTestOnBorrow(pool.testOnBorrow());
        poolConfig.setTestOnReturn(pool.testOnReturn());
        poolConfig.setTestWhileIdle(pool.testWhileIdle());
        
        // Additional pool configurations for better performance
        poolConfig.setBlockWhenExhausted(true);
        poolConfig.setMaxWaitMillis(2000);
        poolConfig.setTimeBetweenEvictionRunsMillis(30000);
        poolConfig.setMinEvictableIdleTimeMillis(60000);
        poolConfig.setNumTestsPerEvictionRun(3);
        
        return poolConfig;
    }

    @Bean
    public JedisPool jedisPool(RedisConfigProperties properties, JedisPoolConfig poolConfig) {
        if (StringUtils.hasText(properties.password())) {
            return new JedisPool(
                poolConfig,
                properties.host(),
                properties.port(),
                properties.connectionTimeout(),
                properties.socketTimeout(),
                properties.password(),
                properties.database(),
                null
            );
        } else {
            return new JedisPool(
                poolConfig,
                properties.host(),
                properties.port(),
                properties.connectionTimeout(),
                properties.socketTimeout(),
                properties.database()
            );
        }
    }
}