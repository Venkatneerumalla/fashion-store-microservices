package com.shop.payment.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.payment.event.InventoryReservedEvent;
import com.shop.payment.service.PaymentProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryReservedListener {

    private final ObjectMapper mapper;
    private final PaymentProcessor processor;

    @KafkaListener(topics = "inventory.reserved", groupId = "payment-service")
    public void onInventoryReserved(ConsumerRecord<String, String> record) throws JsonProcessingException {
        log.info("Received inventory.reserved key={} partition={} offset={}", record.key(), record.partition(), record.offset());
        processor.process(mapper.readValue(record.value(), InventoryReservedEvent.class));
    }
}