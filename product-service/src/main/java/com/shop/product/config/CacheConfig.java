package com.shop.product.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.product.dto.ApiDtos.CategoryList;
import com.shop.product.dto.ApiDtos.ProductPage;
import com.shop.product.dto.ApiDtos.ProductResponse;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory, ObjectMapper mapper) {
        Map<String, RedisCacheConfiguration> caches = Map.of(
                "product", config(mapper, ProductResponse.class, 300),      // one product: 5 minutes
                "productPage", config(mapper, ProductPage.class, 60),       // lists and searches: 1 minute
                "categories", config(mapper, CategoryList.class, 3600));    // categories: 1 hour

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(RedisCacheConfiguration.defaultCacheConfig())
                .withInitialCacheConfigurations(caches)
                .disableCreateOnMissingCache()   // a typo in a cache name fails at startup
                .build();
    }

    // Base TTL plus up to 10% random jitter, so keys written together do not expire together.
    private <T> RedisCacheConfiguration config(ObjectMapper mapper, Class<T> type, long baseSeconds) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()
                .prefixCacheNameWith("fashion:")
                .entryTtl((key, value) -> Duration.ofSeconds(
                        baseSeconds + ThreadLocalRandom.current().nextLong(baseSeconds / 10 + 1)))
                .serializeValuesWith(SerializationPair.fromSerializer(
                        new Jackson2JsonRedisSerializer<>(mapper, type)));
    }
}