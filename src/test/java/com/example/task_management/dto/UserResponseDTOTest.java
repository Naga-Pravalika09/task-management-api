package com.example.task_management.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserResponseDTOTest {

    @Test
    void shouldCreateDTOUsingDefaultConstructor() {
        UserResponseDTO dto = new UserResponseDTO();

        assertNull(dto.getId());
        assertNull(dto.getName());
        assertNull(dto.getEmail());
        assertNull(dto.getCreatedAt());
        assertNull(dto.getUpdatedAt());
    }

    @Test
    void shouldSetAndGetAllFields() {
        UserResponseDTO dto = new UserResponseDTO();

        LocalDateTime now = LocalDateTime.now();

        dto.setId(1);
        dto.setName("Harshini");
        dto.setEmail("harshini@gmail.com");
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);

        assertEquals(1, dto.getId());
        assertEquals("Harshini", dto.getName());
        assertEquals("harshini@gmail.com", dto.getEmail());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
    }
}