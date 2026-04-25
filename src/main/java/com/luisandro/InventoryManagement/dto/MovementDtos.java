package com.luisandro.InventoryManagement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public final class MovementDtos {

    private MovementDtos() {
    }

    public record StockMovementRequest(
            @NotNull Long productId,
            @NotBlank String movementType,
            @Min(1) int quantity,
            String reason
    ) {
    }

    public record StockMovementResponse(
            Long id,
            String movementType,
            Integer quantity,
            Integer resultingQuantity,
            String reason,
            OffsetDateTime createdAt,
            ProductDtos.ProductResponse product,
            AuthDtos.UserProfileResponse performedBy
    ) {
    }
}
