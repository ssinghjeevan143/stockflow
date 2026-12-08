package com.stockflow.dto;

import com.stockflow.entity.Product;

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
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getDescription(),
                product.getQuantityOnHand(),
                product.getCostPrice(),
                product.getSellingPrice(),
                product.getLowStockThreshold(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
