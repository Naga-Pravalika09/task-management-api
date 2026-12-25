package com.example.task_management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserUpdateRequestDTO(
        @NotBlank(message = "Name is required")
        @Size(min = 3, max = 100, message = "Name must contain between 3 and 100 characters")
        String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email) {
}
