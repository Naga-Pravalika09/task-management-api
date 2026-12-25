package com.example.task_management;

import com.example.task_management.model.Role;
import com.example.task_management.model.User;
import com.example.task_management.repository.UserRepository;
import com.example.task_management.repository.MockEmailReceiptRepository;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.repository.EmailJobRepository;
import com.example.task_management.security.BootstrapAdminRunner;
import com.example.task_management.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.jayway.jsonpath.JsonPath;
import tools.jackson.databind.ObjectMapper;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthSecurityIntegrationTest extends TestSecurityEnvironment {
    @Autowired private MockMvc mockMvc;
    @Autowired private JwtService jwtService;
    @Autowired private UserRepository userRepository;
    @Autowired private MockEmailReceiptRepository mockEmailReceiptRepository;
    @Autowired private TaskRepository taskRepository;
    @Autowired private EmailJobRepository emailJobRepository;
    @Autowired private BootstrapAdminRunner bootstrapAdminRunner;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserDetailsService userDetailsService;

    @Test
    void loginReturnsShortLivedBearerTokenWithoutCredentialFields() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(ADMIN_EMAIL, ADMIN_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void invalidCredentialsReturnUnauthorizedWithoutEchoingPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(ADMIN_EMAIL, "wrong-secret-value")))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("wrong-secret-value"))));
    }

    @Test
    void missingTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication is required."));
    }

    @Test
    void expiredTokenReturnsUnauthorized() throws Exception {
        String token = jwtService.issueToken(1, Role.ADMIN, Instant.now().minusSeconds(901));
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidSignatureReturnsUnauthorized() throws Exception {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        String otherSecret = Base64.getEncoder().encodeToString(bytes);
        String token = new JwtService(otherSecret, "task-management")
                .issueToken(1, Role.ADMIN, Instant.now());
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userRoleCannotAccessAdminRoute() throws Exception {
        String token = jwtService.issueToken(2, Role.USER, Instant.now());
        mockMvc.perform(get("/api/admin/jobs?status=DEAD").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/admin/users/1/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"NoAccessPass123!\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanInspectDeadEmailJobs() throws Exception {
        String token = login(ADMIN_EMAIL, ADMIN_PASSWORD);
        mockMvc.perform(get("/api/admin/jobs?status=DEAD").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
    }

    @Test
    void concurrentSameKeyCreatesExactlyOneTaskAndEmailJob() throws Exception {
        var user = new User("Concurrent User", "concurrent-" + UUID.randomUUID() + "@example.test");
        user.setRole(Role.USER);
        user.setPasswordHash(passwordEncoder.encode("ConcurrencyPass123!"));
        user = userRepository.saveAndFlush(user);
        String token = jwtService.issueToken(user.getId(), Role.USER, Instant.now());
        String key = UUID.randomUUID().toString();
        String body = objectMapper.writeValueAsString(Map.of("title", "Concurrent", "description", "same request",
                "status", "TODO", "userId", user.getId(), "dueDate", "2099-12-31"));
        long beforeTasks = taskRepository.count();
        long beforeJobs = emailJobRepository.count();
        var gate = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var one = executor.submit(() -> { gate.await(); return mockMvc.perform(post("/api/tasks")
                    .header("Authorization", "Bearer " + token).header("Idempotency-Key", key)
                    .contentType(MediaType.APPLICATION_JSON).content(body)).andReturn().getResponse(); });
            var two = executor.submit(() -> { gate.await(); return mockMvc.perform(post("/api/tasks")
                    .header("Authorization", "Bearer " + token).header("Idempotency-Key", key)
                    .contentType(MediaType.APPLICATION_JSON).content(body)).andReturn().getResponse(); });
            gate.countDown();
            var first = one.get(); var second = two.get();
            assertEquals(201, first.getStatus());
            assertEquals(201, second.getStatus());
            int firstId = ((Number) JsonPath.read(first.getContentAsString(), "$.id")).intValue();
            int secondId = ((Number) JsonPath.read(second.getContentAsString(), "$.id")).intValue();
            assertEquals(firstId, secondId);
        }
        assertEquals(beforeTasks + 1, taskRepository.count());
        assertEquals(beforeJobs + 1, emailJobRepository.count());
    }

    @Test
    void ordinaryUsersCanReadUsersButCannotMutateAnyAccount() throws Exception {
        String userToken = jwtService.issueToken(2, Role.USER, Instant.now());
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/users").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/users/1").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/users/1").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/users/1"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/users/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCanCreateUpdateAndDeleteAnAccount() throws Exception {
        String adminToken = login(ADMIN_EMAIL, ADMIN_PASSWORD);
        String email = "managed-" + UUID.randomUUID() + "@example.test";
        String response = mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Managed User", "email", email,
                                "password", "InitialPass123!"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(response, "$.id");
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/users/" + id)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Updated User", "email", email))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated User"));
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/users/" + id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void cannotDeleteTheLastAdmin() throws Exception {
        String adminToken = login(ADMIN_EMAIL, ADMIN_PASSWORD);
        int id = userRepository.findByEmailIgnoreCase(ADMIN_EMAIL).orElseThrow().getId();
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/users/" + id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());
        assertEquals(1, userRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.ADMIN).count());
    }

    @Test
    void adminCanProvisionUsersAndResetLegacyPasswords() throws Exception {
        String adminToken = login(ADMIN_EMAIL, ADMIN_PASSWORD);
        String email = "backfill-" + UUID.randomUUID() + "@example.test";
        String body = objectMapper.writeValueAsString(Map.of(
                "name", "Backfill User", "email", email, "password", "InitialPass123!"));
        String response = mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        int userId = JsonPath.read(response, "$.id");
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/admin/users/" + userId + "/password")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"BackfilledPass123!\"}"))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(email, "BackfilledPass123!")))
                .andExpect(status().isOk());
    }

    @Test
    void usersWithoutBackfilledCredentialsCannotLogin() throws Exception {
        User noHash = userRepository.save(new User("Legacy Hash", "legacy-hash-" + UUID.randomUUID() + "@example.test"));
        noHash.setRole(Role.USER);
        userRepository.save(noHash);
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(noHash.getEmail(), "AnyPassword123!")))
                .andExpect(status().isUnauthorized());

        User noRole = new User("Legacy Role", "legacy-role-" + UUID.randomUUID() + "@example.test");
        noRole.setPasswordHash(passwordEncoder.encode("AnyPassword123!"));
        userRepository.save(noRole);
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(noRole.getEmail(), "AnyPassword123!")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedRoleClaimsAreRejected() throws Exception {
        String missingRole = customToken(null);
        String invalidRole = customToken("SUPERUSER");
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + missingRole))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + invalidRole))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/users").header("Authorization", "Basic abc"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jwtServiceRequiresExpirationAndSubjectClaims() throws Exception {
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + customToken("ADMIN", true, false)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + customToken("ADMIN", false, true)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jwtServiceRejectsOtherSigningAlgorithms() {
        byte[] bytes = new byte[48];
        new SecureRandom().nextBytes(bytes);
        String secret = Base64.getEncoder().encodeToString(bytes);
        JwtService service = new JwtService(secret, "task-management");
        var key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        String token = Jwts.builder().subject("1").claim("role", "ADMIN")
                .issuer("task-management").issuedAt(java.util.Date.from(Instant.now()))
                .expiration(java.util.Date.from(Instant.now().plusSeconds(60)))
                .signWith(key, Jwts.SIG.HS384).compact();
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> service.parseToken(token));
    }

    @Test
    void wrongIssuerTokenReturnsUnauthorized() throws Exception {
        String token = new JwtService(
                SECRET_BASE64,
                "wrong-issuer"
        ).issueToken(1, Role.ADMIN, Instant.now());

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void servletCredentialLookupIsNotUsedForBearerAuthentication() {
        org.junit.jupiter.api.Assertions.assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("unconfigured"));
    }

    @Test
    void onlyExactLoginAndMockEmailRoutesArePublic() throws Exception {
        mockMvc.perform(post("/api/auth/other"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/mock/email"))
                .andExpect(result -> assertNotEquals(401, result.getResponse().getStatus()));
    }

    @Test
    void mockEmailRouteIsPublicAndDeduplicatesSuccessfulKeys() throws Exception {
        String key = "job-" + UUID.randomUUID();
        String email = "{\"to\":\"assignee@example.test\",\"subject\":\"Task assigned\","
                + "\"body\":\"A task was assigned\"}";
        mockMvc.perform(post("/mock/email").header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON).content(email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sent").value(true))
                .andExpect(jsonPath("$.duplicate").value(false));
        mockMvc.perform(post("/mock/email").header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON).content(email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duplicate").value(true));
        assertEquals(1, mockEmailReceiptRepository.count());
        mockMvc.perform(post("/mock/email").contentType(MediaType.APPLICATION_JSON).content(email))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bootstrapDoesNotDuplicateOrResetAnExistingAdmin() throws Exception {
        var admin = userRepository.findByEmailIgnoreCase(ADMIN_EMAIL).orElseThrow();
        String oldHash = admin.getPasswordHash();
        long count = userRepository.count();
        ApplicationArguments arguments = new DefaultApplicationArguments(new String[0]);
        bootstrapAdminRunner.run(arguments);
        var unchanged = userRepository.findByEmailIgnoreCase(ADMIN_EMAIL).orElseThrow();
        assertEquals(count, userRepository.count());
        assertEquals(oldHash, unchanged.getPasswordHash());
        assertEquals(Role.ADMIN, unchanged.getRole());
        assertNotEquals(ADMIN_PASSWORD, oldHash);
    }

    private String loginJson(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    private String login(String email, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(email, password)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.accessToken");
    }

    private String customToken(String role) {
        return customToken(role, true, true);
    }

    private String customToken(String role, boolean includeSubject, boolean includeExpiration) {
        var key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET_BASE64));
        var builder = Jwts.builder().issuer("task-management")
                .issuedAt(java.util.Date.from(Instant.now()));
        if (includeSubject) {
            builder.subject("2");
        }
        if (includeExpiration) {
            builder.expiration(java.util.Date.from(Instant.now().plusSeconds(60)));
        }
        if (role != null) {
            builder.claim("role", role);
        }
        return builder.signWith(key, Jwts.SIG.HS256).compact();
    }
}
