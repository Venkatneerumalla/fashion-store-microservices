package com.shop.inventory.event;

import java.time.Instant;

public record PaymentFailedEvent(
        String eventId,
        Long orderId,
        String orderTrackingNumber,
        String reason,
        Instant occurredAt) {
}