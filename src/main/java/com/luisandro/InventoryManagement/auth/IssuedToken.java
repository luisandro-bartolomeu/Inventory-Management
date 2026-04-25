package com.luisandro.InventoryManagement.auth;

import java.time.OffsetDateTime;

public record IssuedToken(
        String token,
        OffsetDateTime expiresAt
) {
}
