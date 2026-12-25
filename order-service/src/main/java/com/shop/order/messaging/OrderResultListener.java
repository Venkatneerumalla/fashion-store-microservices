package com.shop.order.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.order.event.ResultEvents.InventoryFailed;
import com.shop.order.event.ResultEvents.PaymentFailed;
import com.shop.order.event.ResultEvents.PaymentSucceeded;
import com.shop.order.service.OrderStatusUpdater;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderResultListener {

    private final ObjectMapper mapper;
    private final OrderStatusUpdater updater;

    @KafkaListener(topics = {"inventory.failed", "payment.succeeded", "payment.failed"}, groupId = "order-service")
    public void onResult(ConsumerRecord<String, String> record) throws JsonProcessingException {
        log.info("Received {} key={} partition={} offset={}", record.topic(), record.key(), record.partition(), record.offset());
        switch (record.topic()) {
            case "payment.succeeded" -> {
                PaymentSucceeded event = mapper.readValue(record.value(), PaymentSucceeded.class);
                updater.confirm(event.eventId(), event.orderId());
            }
            case "payment.failed" -> {
                PaymentFailed event = mapper.readValue(record.value(), PaymentFailed.class);
                updater.cancel(event.eventId(), event.orderId(), "PAYMENT_FAILED:" + event.reason());
            }
            case "inventory.failed" -> {
                InventoryFailed event = mapper.readValue(record.value(), InventoryFailed.class);
                updater.cancel(event.eventId(), event.orderId(), event.reason());
            }
            default -> log.warn("Unexpected topic {}", record.topic());
        }
    }
}