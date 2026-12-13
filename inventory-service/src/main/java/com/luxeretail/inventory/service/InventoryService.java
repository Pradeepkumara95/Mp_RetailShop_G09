package com.luxeretail.inventory.service;

import com.luxeretail.inventory.model.InventoryItem;
import com.luxeretail.inventory.repository.InventoryRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for flash-sale inventory lookup, atomic reservation, and restocking.
 */
@Service
public class InventoryService {

    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }

    public List<InventoryItem> findAll() {
        return repository.findAll();
    }

    public InventoryItem findById(String productId) {
        return repository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found: " + productId));
    }

    @Transactional
    public InventoryItem reserveStock(String productId, int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be positive");
        }
        InventoryItem item = findById(productId);
        if (item.getAvailableStock() < quantity) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock for " + productId + ". Remaining: " + item.getAvailableStock());
        }
        item.setAvailableStock(item.getAvailableStock() - quantity);
        return repository.save(item);
    }

    @Transactional
    public InventoryItem restock(String productId, int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be positive");
        }
        InventoryItem item = findById(productId);
        item.setAvailableStock(item.getAvailableStock() + quantity);
        return repository.save(item);
    }
}
