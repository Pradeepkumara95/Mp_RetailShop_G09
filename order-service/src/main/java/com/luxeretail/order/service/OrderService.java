package com.luxeretail.order.service;

import com.luxeretail.order.dto.InventoryResponse;
import com.luxeretail.order.dto.OrderRequest;
import com.luxeretail.order.model.FlashOrder;
import com.luxeretail.order.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Coordinates stock reservation via Eureka and async order queuing via SQS.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final SqsOrderPublisher sqsOrderPublisher;

    public OrderService(
            OrderRepository orderRepository,
            InventoryClient inventoryClient,
            SqsOrderPublisher sqsOrderPublisher) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
        this.sqsOrderPublisher = sqsOrderPublisher;
    }

    public FlashOrder placeOrder(OrderRequest request) {
        InventoryResponse inventory = inventoryClient.reserveStock(request.productId(), request.quantity());
        BigDecimal total = inventory.price().multiply(BigDecimal.valueOf(request.quantity()));
        String sqsMessageId = sqsOrderPublisher.publishOrderEvent(
                request.productId(), request.quantity(), request.customerEmail());

        FlashOrder order = new FlashOrder(
                request.productId(),
                request.quantity(),
                request.customerEmail(),
                total,
                "QUEUED_FOR_FULFILLMENT",
                sqsMessageId
        );
        return orderRepository.save(order);
    }

    public List<FlashOrder> findAll() {
        return orderRepository.findAll();
    }

    public FlashOrder findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));
    }
}
