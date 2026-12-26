package com.shop.notification.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

// The id is the event id of the message that caused the notification, so a duplicate event can never send twice.
@Entity
@Table(name = "notification", indexes = @Index(name = "idx_notification_order", columnList = "order_id"))
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id
    @Column(name = "event_id", length = 36)
    private String eventId;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "recipient", length = 150)
    private String recipient;

    @Column(name = "type", nullable = false, length = 40)
    private String type;

    @Column(name = "message", nullable = false, length = 500)
    private String message;

    @CreationTimestamp
    @Column(name = "date_created", updatable = false)
    private Instant dateCreated;
}