package com.shop.order.service;

public class ProductServiceUnavailableException extends RuntimeException {

    public ProductServiceUnavailableException(Throwable cause) {
        super("Product service is temporarily unavailable, please try again shortly", cause);
    }
}