package com.calculadoramenu.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateOrderItemRequest(
    @NotNull Integer productId,
    @NotNull @Min(1) Integer quantity
) {
}

