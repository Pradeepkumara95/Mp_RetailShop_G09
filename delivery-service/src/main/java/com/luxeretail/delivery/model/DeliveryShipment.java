package com.luxeretail.delivery.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Scheduled delivery dispatch record for a flash-sale order.
 */
@Entity
@Table(name = "delivery_shipments")
public class DeliveryShipment {

    @Id
    @Column(length = 64)
    private String trackingNumber;

    @Column(nullable = false, length = 64)
    private String productId;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private String customerEmail;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(nullable = false)
    private Instant scheduledAt;

    protected DeliveryShipment() {
    }

    public DeliveryShipment(
            String trackingNumber,
            String productId,
            int quantity,
            String customerEmail,
            String status) {
        this.trackingNumber = trackingNumber;
        this.productId = productId;
        this.quantity = quantity;
        this.customerEmail = customerEmail;
        this.status = status;
        this.scheduledAt = Instant.now();
    }

    public String getTrackingNumber() {
        return trackingNumber;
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

    public String getStatus() {
        return status;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }
}
