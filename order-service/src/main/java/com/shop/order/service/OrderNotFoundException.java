package com.shop.order.service;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String trackingNumber) {
        super("Order not found: " + trackingNumber);
    }
}