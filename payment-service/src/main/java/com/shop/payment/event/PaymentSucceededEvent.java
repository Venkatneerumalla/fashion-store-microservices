package com.shop.payment.event;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentSucceededEvent(
        String eventId,
        Long orderId,
        String orderTrackingNumber,
        String customerEmail,
        BigDecimal amount,
        Instant occurredAt) {
}