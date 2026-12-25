package com.example.task_management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MockEmailRequestDTO(
        @NotBlank @Email @Size(max = 100) String to,
        @NotBlank @Size(max = 180) String subject,
        @NotBlank @Size(max = 1000) String body) {
}
