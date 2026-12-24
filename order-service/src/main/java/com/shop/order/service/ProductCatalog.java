package com.shop.order.service;

import com.shop.order.client.ProductClient;
import com.shop.order.client.ProductInfo;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductCatalog {

    private final ProductClient client;

    // Retry is the outer layer, the circuit breaker the inner one: every attempt is counted by the breaker.
    // The fallback sits on the outer layer, so it runs only after the retries are used up
    // or when the breaker is open and rejects the call.
    @Retry(name = "product", fallbackMethod = "unavailable")
    @CircuitBreaker(name = "product")
    public ProductInfo fetch(Long productId) {
        log.info("Calling product-service for product {}", productId);
        try {
            ProductInfo product = client.getProduct(productId);
            if (!product.active()) {
                throw new ProductNotAvailableException(productId);
            }
            return product;
        } catch (FeignException.NotFound e) {
            throw new ProductNotAvailableException(productId);
        }
    }

    // A business answer ("no such product") is passed on unchanged.
    @SuppressWarnings("unused")
    private ProductInfo unavailable(Long productId, ProductNotAvailableException e) {
        throw e;
    }

    // Anything else means the product service could not be used.
    @SuppressWarnings("unused")
    private ProductInfo unavailable(Long productId, Throwable t) {
        log.warn("Product service unavailable for product {}: {}", productId, t.toString());
        throw new ProductServiceUnavailableException(t);
    }
}