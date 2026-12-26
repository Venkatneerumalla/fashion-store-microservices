package com.shop.inventory.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.inventory.event.PaymentFailedEvent;
import com.shop.inventory.service.ReleaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentFailedListener {

    private final ObjectMapper mapper;
    private final ReleaseService releases;

    @KafkaListener(topics = "payment.failed", groupId = "inventory-service")
    public void onPaymentFailed(ConsumerRecord<String, String> record) throws JsonProcessingException {
        log.info("Received payment.failed key={} partition={} offset={}", record.key(), record.partition(), record.offset());
        releases.release(mapper.readValue(record.value(), PaymentFailedEvent.class));
    }
}