
package com.example.task_management.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserRequestDTOTest {

    @Test
    void testDefaultConstructor() {
        UserRequestDTO dto = new UserRequestDTO();

        assertNull(dto.getName());
        assertNull(dto.getEmail());
        assertNull(dto.getPassword());
    }

    @Test
    void testParameterizedConstructor() {
        UserRequestDTO dto =
                new UserRequestDTO("Pravalika", "test@gmail.com");

        assertEquals("Pravalika", dto.getName());
        assertEquals("test@gmail.com", dto.getEmail());
    }

    @Test
    void testSettersAndGetters() {
        UserRequestDTO dto = new UserRequestDTO();

        dto.setName("Harshini");
        dto.setEmail("harshini@gmail.com");
        dto.setPassword("SecurePass123!");

        assertEquals("Harshini", dto.getName());
        assertEquals("harshini@gmail.com", dto.getEmail());
        assertEquals("SecurePass123!", dto.getPassword());
    }
}
