package com.calculadoramenu.backend.dto;

import java.time.OffsetDateTime;

public record CreateOrderResponse(
    Long orderId,
    String status,
    OffsetDateTime createdAt
) {
}

