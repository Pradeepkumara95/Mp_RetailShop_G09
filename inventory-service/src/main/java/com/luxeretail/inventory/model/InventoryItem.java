package com.luxeretail.inventory.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Represents a flash-sale product and its current stock level.
 */
@Entity
@Table(name = "inventory_items")
public class InventoryItem {

    @Id
    @Column(length = 64)
    private String productId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int availableStock;

    protected InventoryItem() {
    }

    public InventoryItem(String productId, String name, BigDecimal price, int availableStock) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.availableStock = availableStock;
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(int availableStock) {
        this.availableStock = availableStock;
    }
}
