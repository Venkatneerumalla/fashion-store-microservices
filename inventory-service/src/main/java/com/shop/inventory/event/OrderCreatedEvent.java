package com.shop.inventory.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderCreatedEvent(
        String eventId,
        Long orderId,
        String orderTrackingNumber,
        String customerEmail,
        BigDecimal totalPrice,
        List<Item> items,
        Instant occurredAt) {

    public record Item(Long productId, int quantity, BigDecimal unitPrice) {
    }
}