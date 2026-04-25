package com.luisandro.InventoryManagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @Email @NotBlank String email,
            @NotBlank String fullName,
            @NotBlank @Size(min = 8, max = 72) String password
    ) {
    }

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {
    }

    public record UserProfileResponse(
            Long id,
            String email,
            String fullName,
            String role
    ) {
    }

    public record TokenResponse(
            String accessToken,
            String tokenType,
            OffsetDateTime expiresAt,
            UserProfileResponse user
    ) {
    }
}
