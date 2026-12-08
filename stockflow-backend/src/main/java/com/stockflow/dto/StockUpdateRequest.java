package com.stockflow.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record StockUpdateRequest(
        @NotNull(message = "quantityOnHand is required")
        @PositiveOrZero(message = "quantityOnHand cannot be negative")
        Integer quantityOnHand
) {
}
