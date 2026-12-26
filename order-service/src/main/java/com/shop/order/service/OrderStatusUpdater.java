package com.shop.order.service;

import com.shop.order.domain.Order;
import com.shop.order.domain.OrderStatus;
import com.shop.order.domain.ProcessedEvent;
import com.shop.order.repository.OrderRepository;
import com.shop.order.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderStatusUpdater {

    private final ProcessedEventRepository processed;
    private final OrderRepository orders;

    @Transactional
    public void confirm(String eventId, Long orderId) {
        apply(eventId, orderId, OrderStatus.CONFIRMED, null);
    }

    @Transactional
    public void cancel(String eventId, Long orderId, String reason) {
        apply(eventId, orderId, OrderStatus.CANCELLED, reason);
    }

    private void apply(String eventId, Long orderId, OrderStatus target, String reason) {
        if (processed.existsById(eventId)) {
            log.info("Duplicate event {} for order {} ignored", eventId, orderId);
            return;
        }
        processed.saveAndFlush(new ProcessedEvent(eventId));

        Order order = orders.findById(orderId).orElse(null);
        if (order == null) {
            log.warn("Order {} not found for event {}", orderId, eventId);
            return;
        }
        // Only a PENDING order can change, so a late or repeated event never flips a decided order.
        if (order.getStatus() != OrderStatus.PENDING) {
            log.info("Order {} is already {}, ignoring change to {}", orderId, order.getStatus(), target);
            return;
        }
        order.setStatus(target);
        order.setCancellationReason(reason);
        log.info("Order {} is now {}{}", orderId, target, reason == null ? "" : " (" + reason + ")");
    }
}