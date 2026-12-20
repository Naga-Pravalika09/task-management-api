package com.example.task_management.security;

import com.example.task_management.model.Role;
import com.example.task_management.model.User;
import com.example.task_management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class BootstrapAdminRunner implements ApplicationRunner {
    private static final System.Logger LOGGER = System.getLogger(BootstrapAdminRunner.class.getName());
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String name;
    private final String email;
    private final String password;

    public BootstrapAdminRunner(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                @Value("${BOOTSTRAP_ADMIN_NAME:}") String name,
                                @Value("${BOOTSTRAP_ADMIN_EMAIL:}") String email,
                                @Value("${BOOTSTRAP_ADMIN_PASSWORD:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean anyConfigured = !name.isBlank() || !email.isBlank() || !password.isBlank();
        if (!anyConfigured) {
            return;
        }
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            throw new IllegalStateException("All bootstrap admin environment values must be set together.");
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        var existingAdmin = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (existingAdmin.isPresent()) {
            if (existingAdmin.get().getRole() == Role.ADMIN) {
                LOGGER.log(System.Logger.Level.INFO, "Bootstrap admin already exists; credentials were left unchanged.");
            } else {
                LOGGER.log(System.Logger.Level.WARNING,
                        "Bootstrap email matches an existing non-admin account; no account changes were made.");
            }
            return;
        }
        User admin = new User(name.trim(), normalizedEmail);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        try {
            userRepository.saveAndFlush(admin);
        } catch (DataIntegrityViolationException concurrentBootstrap) {
            if (userRepository.findByEmailIgnoreCase(normalizedEmail).isEmpty()) {
                throw concurrentBootstrap;
            }
        }
    }
}
