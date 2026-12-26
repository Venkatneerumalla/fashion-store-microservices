package com.shop.payment.service;

import com.shop.payment.domain.Payment;
import com.shop.payment.domain.PaymentStatus;
import com.shop.payment.domain.ProcessedEvent;
import com.shop.payment.event.InventoryReservedEvent;
import com.shop.payment.event.PaymentFailedEvent;
import com.shop.payment.event.PaymentSucceededEvent;
import com.shop.payment.outbox.OutboxService;
import com.shop.payment.repository.PaymentRepository;
import com.shop.payment.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentProcessor {

    private final ProcessedEventRepository processed;
    private final PaymentRepository payments;
    private final OutboxService outbox;

    @Value("${app.payment.force-failure:false}")
    private boolean forceFailure;

    @Transactional
    public void process(InventoryReservedEvent event) {
        if (processed.existsById(event.eventId())) {
            log.info("Duplicate event {} for order {} ignored", event.eventId(), event.orderId());
            return;
        }
        processed.saveAndFlush(new ProcessedEvent(event.eventId()));

        // Second guard: the same order is never charged twice, even if a different event arrives for it.
        if (payments.existsByOrderId(event.orderId())) {
            log.info("Order {} already has a payment, ignored", event.orderId());
            return;
        }

        // Mock charge: declined when the failure switch is on, or when the email starts with "fail".
        String email = event.customerEmail() == null ? "" : event.customerEmail().toLowerCase();
        boolean declined = forceFailure || email.startsWith("fail");

        Payment payment = new Payment();
        payment.setOrderId(event.orderId());
        payment.setOrderTrackingNumber(event.orderTrackingNumber());
        payment.setAmount(event.totalPrice());
        payment.setStatus(declined ? PaymentStatus.FAILED : PaymentStatus.SUCCEEDED);
        payment.setReason(declined ? "CARD_DECLINED" : null);
        payments.save(payment);

        String id = UUID.randomUUID().toString();
        String orderKey = String.valueOf(event.orderId());
        if (declined) {
            outbox.record(id, orderKey, "PaymentFailed", "payment.failed",
                    new PaymentFailedEvent(id, event.orderId(), event.orderTrackingNumber(),
                            event.customerEmail(), event.totalPrice(), "CARD_DECLINED", Instant.now()));
            log.info("Payment FAILED for order {}", event.orderId());
        } else {
            outbox.record(id, orderKey, "PaymentSucceeded", "payment.succeeded",
                    new PaymentSucceededEvent(id, event.orderId(), event.orderTrackingNumber(),
                            event.customerEmail(), event.totalPrice(), Instant.now()));
            log.info("Payment SUCCEEDED for order {}", event.orderId());
        }
    }
}