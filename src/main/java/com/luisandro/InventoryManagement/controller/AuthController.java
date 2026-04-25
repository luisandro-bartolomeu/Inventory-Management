package com.luisandro.InventoryManagement.controller;

import com.luisandro.InventoryManagement.annotation.RateLimit;
import com.luisandro.InventoryManagement.auth.AuthenticatedUser;
import com.luisandro.InventoryManagement.dto.AuthDtos.LoginRequest;
import com.luisandro.InventoryManagement.dto.AuthDtos.RegisterRequest;
import com.luisandro.InventoryManagement.dto.AuthDtos.TokenResponse;
import com.luisandro.InventoryManagement.dto.AuthDtos.UserProfileResponse;
import com.luisandro.InventoryManagement.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @RateLimit
    @Operation(summary = "Register a user")
    public TokenResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @RateLimit
    @Operation(summary = "Login with email and password")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public UserProfileResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return authService.me(user);
    }
}
