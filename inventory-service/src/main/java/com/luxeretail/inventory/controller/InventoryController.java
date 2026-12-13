package com.luxeretail.inventory.controller;

import com.luxeretail.inventory.model.InventoryItem;
import com.luxeretail.inventory.service.InventoryService;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for querying and reserving flash-sale inventory.
 */
@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<InventoryItem> getAllInventory() {
        return inventoryService.findAll();
    }

    @GetMapping("/{productId}")
    public InventoryItem getProduct(@PathVariable String productId) {
        return inventoryService.findById(productId);
    }

    @PostMapping("/{productId}/reserve")
    public InventoryItem reserveStock(
            @PathVariable String productId,
            @RequestParam(defaultValue = "1") int quantity) {
        return inventoryService.reserveStock(productId, quantity);
    }

    @PostMapping("/{productId}/restock")
    public InventoryItem restock(
            @PathVariable String productId,
            @RequestParam(defaultValue = "10") int quantity) {
        return inventoryService.restock(productId, quantity);
    }
}
