package com.shop.inventory.event;

import java.time.Instant;

public record InventoryFailedEvent(
        String eventId,
        Long orderId,
        String orderTrackingNumber,
        String customerEmail,
        String reason,
        Instant occurredAt) {
}