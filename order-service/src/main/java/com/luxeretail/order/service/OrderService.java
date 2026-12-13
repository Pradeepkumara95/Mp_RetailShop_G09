package com.luxeretail.order.service;

import com.luxeretail.order.dto.DeliveryResponse;
import com.luxeretail.order.dto.InventoryResponse;
import com.luxeretail.order.dto.NotificationResponse;
import com.luxeretail.order.dto.OrderRequest;
import com.luxeretail.order.dto.PaymentResponse;
import com.luxeretail.order.model.FlashOrder;
import com.luxeretail.order.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Orchestrates flash-sale checkout across Inventory, Payment, Delivery, Notification, and SQS.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderDownstreamClient downstreamClient;
    private final SqsOrderPublisher sqsOrderPublisher;

    public OrderService(
            OrderRepository orderRepository,
            OrderDownstreamClient downstreamClient,
            SqsOrderPublisher sqsOrderPublisher) {
        this.orderRepository = orderRepository;
        this.downstreamClient = downstreamClient;
        this.sqsOrderPublisher = sqsOrderPublisher;
    }

    public FlashOrder placeOrder(OrderRequest request) {
        InventoryResponse inventory = downstreamClient.reserveStock(request.productId(), request.quantity());
        BigDecimal total = inventory.price().multiply(BigDecimal.valueOf(request.quantity()));

        PaymentResponse payment = downstreamClient.chargePayment(request.customerEmail(), total);
        DeliveryResponse delivery = downstreamClient.scheduleDelivery(
                request.productId(), request.quantity(), request.customerEmail());
        NotificationResponse notification = downstreamClient.sendNotification(
                request.customerEmail(),
                "Order confirmed for " + request.quantity() + "x " + inventory.name()
                        + " | Tracking: " + delivery.trackingNumber());
        String sqsMessageId = sqsOrderPublisher.publishOrderEvent(
                request.productId(), request.quantity(), request.customerEmail());

        FlashOrder order = new FlashOrder(
                request.productId(),
                request.quantity(),
                request.customerEmail(),
                total,
                "CONFIRMED_AND_QUEUED",
                payment.paymentId(),
                delivery.trackingNumber(),
                notification.notificationId(),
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
