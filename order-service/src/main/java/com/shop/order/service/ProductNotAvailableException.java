package com.shop.order.service;

public class ProductNotAvailableException extends RuntimeException {

    private final Long productId;

    public ProductNotAvailableException(Long productId) {
        super("Product not available: " + productId);
        this.productId = productId;
    }

    public Long getProductId() {
        return productId;
    }
}