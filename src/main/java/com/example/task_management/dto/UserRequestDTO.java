
package com.example.task_management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Carries user information received from the client.
public class UserRequestDTO {

    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 100,
            message = "Name must contain between 3 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    @Size(max = 100, message = "Email must be at most 100 characters")
    private String email;

    public UserRequestDTO() {
    }

    public UserRequestDTO(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
