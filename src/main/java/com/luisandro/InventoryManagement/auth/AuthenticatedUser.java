package com.luisandro.InventoryManagement.auth;

import com.luisandro.InventoryManagement.model.UserRole;

public record AuthenticatedUser(
        Long id,
        String email,
        String fullName,
        UserRole role
) {
}
