package com.shop.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", url = "${app.services.product-url}")
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ProductInfo getProduct(@PathVariable("id") Long id);
}