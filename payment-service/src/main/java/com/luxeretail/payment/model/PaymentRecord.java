package com.luxeretail.payment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Persisted payment transaction for a flash-sale order.
 */
@Entity
@Table(name = "payment_records")
public class PaymentRecord {

    @Id
    @Column(length = 64)
    private String paymentId;

    @Column(nullable = false)
    private String customerEmail;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(nullable = false)
    private Instant processedAt;

    protected PaymentRecord() {
    }

    public PaymentRecord(String paymentId, String customerEmail, BigDecimal amount, String status) {
        this.paymentId = paymentId;
        this.customerEmail = customerEmail;
        this.amount = amount;
        this.status = status;
        this.processedAt = Instant.now();
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }
}
