package com.luisandro.InventoryManagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class SupplierDtos {

    private SupplierDtos() {
    }

    public record SupplierRequest(
            @NotBlank String name,
            @Email @NotBlank String contactEmail,
            @NotBlank String contactPhone
    ) {
    }

    public record SupplierResponse(
            Long id,
            String name,
            String contactEmail,
            String contactPhone
    ) {
    }
}
