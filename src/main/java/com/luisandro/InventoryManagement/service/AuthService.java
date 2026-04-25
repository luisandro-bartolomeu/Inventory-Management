package com.luisandro.InventoryManagement.service;

import com.luisandro.InventoryManagement.auth.AuthenticatedUser;
import com.luisandro.InventoryManagement.auth.IssuedToken;
import com.luisandro.InventoryManagement.config.SecurityProperties;
import com.luisandro.InventoryManagement.dto.AuthDtos.LoginRequest;
import com.luisandro.InventoryManagement.dto.AuthDtos.RegisterRequest;
import com.luisandro.InventoryManagement.dto.AuthDtos.TokenResponse;
import com.luisandro.InventoryManagement.dto.AuthDtos.UserProfileResponse;
import com.luisandro.InventoryManagement.exception.ApiException;
import com.luisandro.InventoryManagement.model.User;
import com.luisandro.InventoryManagement.model.UserRole;
import com.luisandro.InventoryManagement.repository.UserRepository;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final SecurityProperties securityProperties;

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered.");
        }
        User user = new User();
        user.setEmail(request.email().toLowerCase());
        user.setFullName(request.fullName());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.USER);
        userRepository.save(user);
        return toTokenResponse(user, tokenService.issue(user, OffsetDateTime.now().plus(securityProperties.tokenTtl())));
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials."));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials.");
        }
        return toTokenResponse(user, tokenService.issue(user, OffsetDateTime.now().plus(securityProperties.tokenTtl())));
    }

    public UserProfileResponse me(AuthenticatedUser user) {
        return new UserProfileResponse(user.id(), user.email(), user.fullName(), user.role().name());
    }

    public User getRequiredUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
    }

    private TokenResponse toTokenResponse(User user, IssuedToken token) {
        return new TokenResponse(
                token.token(),
                "Bearer",
                token.expiresAt(),
                new UserProfileResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole().name())
        );
    }
}
