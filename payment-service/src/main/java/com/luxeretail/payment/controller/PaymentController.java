package com.luxeretail.payment.controller;

import com.luxeretail.payment.model.PaymentRecord;
import com.luxeretail.payment.repository.PaymentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for authorizing flash-sale payments.
 */
@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentRepository paymentRepository;

    public PaymentController(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public record ChargeRequest(
            @NotBlank @Email String customerEmail,
            @NotNull @DecimalMin("0.01") BigDecimal amount
    ) {
    }

    @PostMapping("/charge")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentRecord charge(@Valid @RequestBody ChargeRequest request) {
        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return paymentRepository.save(new PaymentRecord(
                paymentId, request.customerEmail(), request.amount(), "AUTHORIZED"));
    }

    @GetMapping
    public List<PaymentRecord> listPayments() {
        return paymentRepository.findAll();
    }
}
