package com.luisandro.InventoryManagement.config;

import com.luisandro.InventoryManagement.model.User;
import com.luisandro.InventoryManagement.model.UserRole;
import com.luisandro.InventoryManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BootstrapAdminRunner implements ApplicationRunner {

    private final SecurityProperties securityProperties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (!securityProperties.bootstrapAdminEnabled()
                || userRepository.existsByEmailIgnoreCase(securityProperties.bootstrapAdminEmail())) {
            return;
        }
        User admin = new User();
        admin.setEmail(securityProperties.bootstrapAdminEmail().toLowerCase());
        admin.setFullName("Bootstrap Admin");
        admin.setPasswordHash(passwordEncoder.encode(securityProperties.bootstrapAdminPassword()));
        admin.setRole(UserRole.ADMIN);
        userRepository.save(admin);
    }
}
