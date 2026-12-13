package com.luxeretail.order.dto;

import java.math.BigDecimal;

public record InventoryResponse(
        String productId,
        String name,
        BigDecimal price,
        int availableStock
) {
}
