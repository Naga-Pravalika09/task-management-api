
package com.example.task_management.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomExceptionsTest {

    @Test
    void shouldCreateDuplicateResourceException() {
        DuplicateResourceException exception =
                new DuplicateResourceException("Email already exists");

        assertEquals("Email already exists", exception.getMessage());
    }

    @Test
    void shouldCreateResourceConflictException() {
        ResourceConflictException exception =
                new ResourceConflictException("User has existing tasks");

        assertEquals("User has existing tasks", exception.getMessage());
    }

    @Test
    void shouldCreateResourceNotFoundException() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException("User not found");

        assertEquals("User not found", exception.getMessage());
    }
}
