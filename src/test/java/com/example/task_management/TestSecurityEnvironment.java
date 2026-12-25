package com.example.task_management;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

public abstract class TestSecurityEnvironment {
    public static final String ADMIN_EMAIL = "admin-" + UUID.randomUUID() + "@example.test";
    public static final String ADMIN_PASSWORD = UUID.randomUUID() + "-A9!";
    public static final String SECRET_BASE64 = createSecret();

    @DynamicPropertySource
    static void securityProperties(DynamicPropertyRegistry registry) {
        registry.add("app.jwt.secret-base64", () -> SECRET_BASE64);
        registry.add("BOOTSTRAP_ADMIN_NAME", () -> "Test Administrator");
        registry.add("BOOTSTRAP_ADMIN_EMAIL", () -> ADMIN_EMAIL);
        registry.add("BOOTSTRAP_ADMIN_PASSWORD", () -> ADMIN_PASSWORD);
    }

    private static String createSecret() {
        byte[] secret = new byte[32];
        new SecureRandom().nextBytes(secret);
        return Base64.getEncoder().encodeToString(secret);
    }
}
