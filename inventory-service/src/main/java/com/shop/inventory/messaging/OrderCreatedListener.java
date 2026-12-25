package com.shop.inventory.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.inventory.event.OrderCreatedEvent;
import com.shop.inventory.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedListener {

    private final ObjectMapper mapper;
    private final ReservationService reservations;

    @KafkaListener(topics = "order.created", groupId = "inventory-service")
    public void onOrderCreated(ConsumerRecord<String, String> record) throws JsonProcessingException {
        log.info("Received order.created key={} partition={} offset={}", record.key(), record.partition(), record.offset());
        OrderCreatedEvent event = mapper.readValue(record.value(), OrderCreatedEvent.class);
        reservations.reserve(event);
    }
}