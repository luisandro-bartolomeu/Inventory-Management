package com.luisandro.InventoryManagement.dto;

import jakarta.validation.constraints.NotBlank;

public final class CategoryDtos {

    private CategoryDtos() {
    }

    public record CategoryRequest(
            @NotBlank String name,
            String description
    ) {
    }

    public record CategoryResponse(
            Long id,
            String name,
            String description
    ) {
    }
}
