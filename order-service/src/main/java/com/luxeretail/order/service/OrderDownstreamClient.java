package com.luxeretail.order.service;

import com.luxeretail.order.dto.DeliveryResponse;
import com.luxeretail.order.dto.InventoryResponse;
import com.luxeretail.order.dto.NotificationResponse;
import com.luxeretail.order.dto.PaymentResponse;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

/**
 * Communicates with inventory-service, payment-service, delivery-service, and
 * notification-service using logical Eureka service names.
 */
@Service
public class OrderDownstreamClient {

    private final RestTemplate restTemplate;

    public OrderDownstreamClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public InventoryResponse reserveStock(String productId, int quantity) {
        String url = "http://inventory-service/api/inventory/" + productId + "/reserve?quantity=" + quantity;
        return postViaEureka("inventory-service", url, null, InventoryResponse.class);
    }

    public PaymentResponse chargePayment(String customerEmail, BigDecimal amount) {
        return postViaEureka(
                "payment-service",
                "http://payment-service/api/payments/charge",
                Map.of("customerEmail", customerEmail, "amount", amount),
                PaymentResponse.class);
    }

    public DeliveryResponse scheduleDelivery(String productId, int quantity, String customerEmail) {
        return postViaEureka(
                "delivery-service",
                "http://delivery-service/api/deliveries/schedule",
                Map.of("productId", productId, "quantity", quantity, "customerEmail", customerEmail),
                DeliveryResponse.class);
    }

    public NotificationResponse sendNotification(String recipientEmail, String message) {
        return postViaEureka(
                "notification-service",
                "http://notification-service/api/notifications/send",
                Map.of("recipientEmail", recipientEmail, "message", message),
                NotificationResponse.class);
    }

    private <T> T postViaEureka(String serviceName, String url, Object body, Class<T> responseType) {
        try {
            T response = restTemplate.postForObject(url, body, responseType);
            if (response == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Empty response from " + serviceName);
            }
            return response;
        } catch (HttpClientErrorException ex) {
            throw new ResponseStatusException(ex.getStatusCode(), ex.getResponseBodyAsString(), ex);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    serviceName + " unreachable via Eureka: " + ex.getMessage(),
                    ex);
        }
    }
}
