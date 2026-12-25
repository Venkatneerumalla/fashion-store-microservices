package com.shop.payment.event;

import java.math.BigDecimal;
import java.time.Instant;

public record InventoryReservedEvent(
        String eventId,
        Long orderId,
        String orderTrackingNumber,
        String customerEmail,
        BigDecimal totalPrice,
        Instant occurredAt) {
}