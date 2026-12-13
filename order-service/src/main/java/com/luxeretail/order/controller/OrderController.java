package com.luxeretail.order.controller;

import com.luxeretail.order.dto.OrderRequest;
import com.luxeretail.order.model.FlashOrder;
import com.luxeretail.order.service.OrderService;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for flash-sale checkout and Eureka service discovery diagnostics.
 */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private static final List<String> EXPECTED_MICROSERVICES = List.of(
            "inventory-service",
            "order-service",
            "payment-service",
            "notification-service",
            "delivery-service"
    );

    private final OrderService orderService;
    private final DiscoveryClient discoveryClient;

    public OrderController(OrderService orderService, DiscoveryClient discoveryClient) {
        this.orderService = orderService;
        this.discoveryClient = discoveryClient;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlashOrder createOrder(@Valid @RequestBody OrderRequest request) {
        return orderService.placeOrder(request);
    }

    @GetMapping
    public List<FlashOrder> listOrders() {
        return orderService.findAll();
    }

    @GetMapping("/{id}")
    public FlashOrder getOrder(@PathVariable Long id) {
        return orderService.findById(id);
    }

    @GetMapping("/discovery-status")
    public Map<String, Object> discoveryStatus() {
        Map<String, List<String>> instancesByService = new LinkedHashMap<>();
        for (String service : EXPECTED_MICROSERVICES) {
            List<String> uris = discoveryClient.getInstances(service).stream()
                    .map(ServiceInstance::getUri)
                    .map(Object::toString)
                    .toList();
            instancesByService.put(service, uris);
        }
        return Map.of(
                "registeredServices", discoveryClient.getServices(),
                "microserviceInstances", instancesByService
        );
    }
}
