package com.shop.notification.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutcomeListener {

    private final ObjectMapper mapper;
    private final NotificationService notifications;

    // One shape for all three topics: unknown fields are ignored and missing ones stay null.
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Outcome(String eventId, Long orderId, String orderTrackingNumber,
                          String customerEmail, String reason) {
    }

    @KafkaListener(topics = {"payment.succeeded", "payment.failed", "inventory.failed"}, groupId = "notification-service")
    public void onOutcome(ConsumerRecord<String, String> record) throws JsonProcessingException {
        log.info("Received {} key={} partition={} offset={}", record.topic(), record.key(), record.partition(), record.offset());
        Outcome o = mapper.readValue(record.value(), Outcome.class);
        switch (record.topic()) {
            case "payment.succeeded" -> notifications.send(o.eventId(), o.orderId(), o.customerEmail(),
                    "ORDER_CONFIRMED", "Your order " + o.orderTrackingNumber() + " is confirmed. Thank you!");
            case "payment.failed" -> notifications.send(o.eventId(), o.orderId(), o.customerEmail(),
                    "PAYMENT_FAILED", "Payment for order " + o.orderTrackingNumber()
                            + " was declined, so the order was cancelled.");
            case "inventory.failed" -> notifications.send(o.eventId(), o.orderId(), o.customerEmail(),
                    "ORDER_CANCELLED", "Sorry, order " + o.orderTrackingNumber()
                            + " was cancelled because an item is out of stock (" + o.reason() + ").");
            default -> log.warn("Unexpected topic {}", record.topic());
        }
    }
}