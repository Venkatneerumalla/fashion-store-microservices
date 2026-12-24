package com.shop.order.service;

import com.shop.order.client.ProductClient;
import com.shop.order.client.ProductInfo;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductCatalog {

    private final ProductClient client;

    public ProductInfo fetch(Long productId) {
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
}
