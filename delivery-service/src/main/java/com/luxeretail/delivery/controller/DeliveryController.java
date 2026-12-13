package com.luxeretail.delivery.controller;

import com.luxeretail.delivery.model.DeliveryShipment;
import com.luxeretail.delivery.repository.DeliveryRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
 * REST endpoints for scheduling and tracking flash-sale deliveries.
 */
@RestController
@RequestMapping("/api/deliveries")
@CrossOrigin(origins = "*")
public class DeliveryController {

    private final DeliveryRepository repository;

    public DeliveryController(DeliveryRepository repository) {
        this.repository = repository;
    }

    public record ScheduleRequest(
            @NotBlank String productId,
            @Min(1) int quantity,
            @NotBlank @Email String customerEmail
    ) {
    }

    @PostMapping("/schedule")
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryShipment schedule(@Valid @RequestBody ScheduleRequest request) {
        String tracking = "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return repository.save(new DeliveryShipment(
                tracking, request.productId(), request.quantity(), request.customerEmail(), "DISPATCH_SCHEDULED"));
    }

    @GetMapping
    public List<DeliveryShipment> listDeliveries() {
        return repository.findAll();
    }
}
