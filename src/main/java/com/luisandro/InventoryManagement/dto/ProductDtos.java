package com.luisandro.InventoryManagement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public final class ProductDtos {

    private ProductDtos() {
    }

    public record ProductRequest(
            @NotBlank String sku,
            @NotBlank String name,
            String description,
            @NotNull Long categoryId,
            @NotNull Long supplierId,
            @NotNull @DecimalMin("0.0") BigDecimal unitPrice,
            @Min(0) int quantityOnHand,
            @Min(0) int reorderLevel
    ) {
    }

    public record ProductResponse(
            Long id,
            String sku,
            String name,
            String description,
            CategoryDtos.CategoryResponse category,
            SupplierDtos.SupplierResponse supplier,
            BigDecimal unitPrice,
            Integer quantityOnHand,
            Integer reorderLevel,
            boolean lowStock
    ) {
    }
}
