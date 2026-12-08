package com.stockflow.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        String sku,
        String description,
        Integer quantityOnHand,
        BigDecimal costPrice,
        BigDecimal sellingPrice,
        Integer lowStockThreshold,
        Long organizationId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
