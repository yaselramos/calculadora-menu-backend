package com.calculadoramenu.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CreateOrderRequest(
    @NotEmpty List<@Valid CreateOrderItemRequest> items,
    @NotNull @Min(0) @Max(100) Integer tipPercent
) {
}

