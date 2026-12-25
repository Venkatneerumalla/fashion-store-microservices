package com.shop.inventory.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

// Carries what the payment and notification steps will need, so they never have to ask another service.
public record InventoryReservedEvent(
        String eventId,
        Long orderId,
        String orderTrackingNumber,
        String customerEmail,
        BigDecimal totalPrice,
        List<Item> items,
        Instant occurredAt) {

    public record Item(Long productId, int quantity) {
    }
}