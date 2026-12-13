package com.luxeretail.order.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Represents a flash-sale customer order orchestrated across all 5 microservices.
 */
@Entity
@Table(name = "flash_orders")
public class FlashOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String productId;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private String customerEmail;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(length = 64)
    private String paymentId;

    @Column(length = 64)
    private String trackingNumber;

    @Column(length = 64)
    private String notificationId;

    @Column(length = 128)
    private String sqsMessageId;

    @Column(nullable = false)
    private Instant createdAt;

    protected FlashOrder() {
    }

    public FlashOrder(
            String productId,
            int quantity,
            String customerEmail,
            BigDecimal totalAmount,
            String status,
            String paymentId,
            String trackingNumber,
            String notificationId,
            String sqsMessageId) {
        this.productId = productId;
        this.quantity = quantity;
        this.customerEmail = customerEmail;
        this.totalAmount = totalAmount;
        this.status = status;
        this.paymentId = paymentId;
        this.trackingNumber = trackingNumber;
        this.notificationId = notificationId;
        this.sqsMessageId = sqsMessageId;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public String getSqsMessageId() {
        return sqsMessageId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
