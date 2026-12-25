package com.shop.order.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Only the fields the order service needs from the other services' events.
public final class ResultEvents {

    private ResultEvents() {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PaymentSucceeded(String eventId, Long orderId) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PaymentFailed(String eventId, Long orderId, String reason) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record InventoryFailed(String eventId, Long orderId, String reason) {
    }
}