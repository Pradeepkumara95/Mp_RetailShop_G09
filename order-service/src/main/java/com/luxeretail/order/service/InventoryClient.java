package com.luxeretail.order.service;

import com.luxeretail.order.dto.InventoryResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

/**
 * Calls inventory-service using Eureka logical service name.
 */
@Service
public class InventoryClient {

    private static final String INVENTORY_SERVICE_URL = "http://inventory-service/api/inventory";

    private final RestTemplate restTemplate;

    public InventoryClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public InventoryResponse reserveStock(String productId, int quantity) {
        String url = INVENTORY_SERVICE_URL + "/" + productId + "/reserve?quantity=" + quantity;
        try {
            InventoryResponse response = restTemplate.postForObject(url, null, InventoryResponse.class);
            if (response == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Empty response from inventory-service");
            }
            return response;
        } catch (HttpClientErrorException ex) {
            throw new ResponseStatusException(ex.getStatusCode(), ex.getResponseBodyAsString(), ex);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "inventory-service unreachable via Eureka: " + ex.getMessage(),
                    ex);
        }
    }
}
