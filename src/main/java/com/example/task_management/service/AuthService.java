package com.example.task_management.service;

import com.example.task_management.dto.LoginRequestDTO;
import com.example.task_management.dto.LoginResponseDTO;
import com.example.task_management.model.User;
import com.example.task_management.repository.UserRepository;
import com.example.task_management.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByEmailIgnoreCase(
                        request.email().trim().toLowerCase(Locale.ROOT))
                .filter(candidate -> candidate.getPasswordHash() != null)
                .filter(candidate -> candidate.getRole() != null)
                .filter(candidate -> passwordEncoder.matches(
                        request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password."));
        return new LoginResponseDTO(
                jwtService.issueToken(user.getId(), user.getRole(), Instant.now()),
                "Bearer", JwtService.TOKEN_TTL_SECONDS);
    }
}
