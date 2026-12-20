package com.example.task_management.dto;

public record LoginResponseDTO(String accessToken, String tokenType, long expiresIn) {
}
