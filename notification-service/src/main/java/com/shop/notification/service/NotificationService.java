package com.shop.notification.service;

import com.shop.notification.domain.Notification;
import com.shop.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notifications;

    // The message is "sent" by logging it. Replace the log line with a mail client to send real email.
    @Transactional
    public void send(String eventId, Long orderId, String recipient, String type, String message) {
        if (notifications.existsById(eventId)) {
            log.info("Duplicate event {} for order {} ignored, no second message sent", eventId, orderId);
            return;
        }
        Notification n = new Notification();
        n.setEventId(eventId);
        n.setOrderId(orderId);
        n.setRecipient(recipient);
        n.setType(type);
        n.setMessage(message);
        notifications.save(n);
        log.info("NOTIFY to={} type={} :: {}", recipient, type, message);
    }
}