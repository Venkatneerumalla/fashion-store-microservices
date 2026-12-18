package com.shop.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Configuration
public class RouteConfig {

    // 1 request per second refill, burst of 3 (small on purpose, so we can see it work)
    @Bean
    RedisRateLimiter authRateLimiter() {
        return new RedisRateLimiter(1, 3, 1);
    }

    @Bean
    KeyResolver ipKeyResolver() {
        return exchange -> Mono.just(Optional.ofNullable(exchange.getRequest().getRemoteAddress())
                .map(a -> a.getAddress().getHostAddress())
                .orElse("unknown"));
    }

    @Bean
    RouteLocator routes(RouteLocatorBuilder builder,
                        RedisRateLimiter authRateLimiter,
                        KeyResolver ipKeyResolver,
                        @Value("${app.services.auth-url}") String authUrl,
                        @Value("${app.services.monolith-url}") String monolithUrl) {
        return builder.routes()
                .route("auth-service", r -> r.path("/auth/**")
                        .filters(f -> f.requestRateLimiter(c -> c
                                .setRateLimiter(authRateLimiter)
                                .setKeyResolver(ipKeyResolver)))
                        .uri(authUrl))
                .route("legacy-monolith", r -> r.path("/api/**").uri(monolithUrl))
                .build();
    }
}