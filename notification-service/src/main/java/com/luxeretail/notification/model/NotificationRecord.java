package com.luxeretail.notification.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Customer order confirmation notification record.
 */
@Entity
@Table(name = "notification_logs")
public class NotificationRecord {

    @Id
    @Column(length = 64)
    private String notificationId;

    @Column(nullable = false)
    private String recipientEmail;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false, length = 32)
    private String channel;

    @Column(nullable = false)
    private Instant sentAt;

    protected NotificationRecord() {
    }

    public NotificationRecord(String notificationId, String recipientEmail, String message, String channel) {
        this.notificationId = notificationId;
        this.recipientEmail = recipientEmail;
        this.message = message;
        this.channel = channel;
        this.sentAt = Instant.now();
    }

    public String getNotificationId() {
        return notificationId;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getMessage() {
        return message;
    }

    public String getChannel() {
        return channel;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
