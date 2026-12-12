
package com.example.task_management.mapper;

import com.example.task_management.dto.UserResponseDTO;
import com.example.task_management.model.User;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper userMapper = new UserMapper();

    // Test that User entity values are correctly copied into the response DTO.
    @Test
    void shouldConvertUserToResponseDTO() {

        User user = new User("Alice", "alice@example.com");

        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        user.setId(1);
        user.setCreatedAt(createdAt);
        user.setUpdatedAt(updatedAt);

        UserResponseDTO result = userMapper.toResponseDTO(user);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Alice", result.getName());
        assertEquals("alice@example.com", result.getEmail());
        assertEquals(createdAt, result.getCreatedAt());
        assertEquals(updatedAt, result.getUpdatedAt());
    }
}
