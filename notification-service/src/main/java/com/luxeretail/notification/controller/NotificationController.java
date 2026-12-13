package com.luxeretail.notification.controller;

import com.luxeretail.notification.model.NotificationRecord;
import com.luxeretail.notification.repository.NotificationRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for dispatching flash-sale order notifications.
 */
@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);
    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    public record NotificationRequest(
            @NotBlank @Email String recipientEmail,
            @NotBlank String message
    ) {
    }

    @PostMapping("/send")
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationRecord send(@Valid @RequestBody NotificationRequest request) {
        String id = "NTF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("Dispatching notification {} to {}: {}", id, request.recipientEmail(), request.message());
        return repository.save(new NotificationRecord(id, request.recipientEmail(), request.message(), "EMAIL"));
    }

    @GetMapping
    public List<NotificationRecord> listNotifications() {
        return repository.findAll();
    }
}
