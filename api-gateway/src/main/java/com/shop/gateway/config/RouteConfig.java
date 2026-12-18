package com.shop.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    RouteLocator routes(RouteLocatorBuilder builder,
                        @Value("${app.services.auth-url}") String authUrl) {
        return builder.routes()
                .route("auth-service", r -> r.path("/auth/**").uri(authUrl))
                .build();
    }
}