package com.shop.payment.event;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentFailedEvent(
        String eventId,
        Long orderId,
        String orderTrackingNumber,
        String customerEmail,
        BigDecimal amount,
        String reason,
        Instant occurredAt) {
}