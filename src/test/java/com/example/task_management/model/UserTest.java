
package com.example.task_management.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateUserUsingDefaultConstructor() {
        User user = new User();

        assertNull(user.getId());
        assertNull(user.getName());
        assertNull(user.getEmail());
        assertNull(user.getCreatedAt());
        assertNull(user.getUpdatedAt());
    }

    @Test
    void shouldCreateUserUsingParameterizedConstructor() {
        User user = new User(
                "Harshini",
                "harshini@gmail.com"
        );

        assertEquals("Harshini", user.getName());
        assertEquals("harshini@gmail.com", user.getEmail());
    }

    @Test
    void shouldSetAndGetAllFields() {
        User user = new User();

        LocalDateTime now = LocalDateTime.now();

        user.setId(1);
        user.setName("Harshini");
        user.setEmail("harshini@gmail.com");
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        assertEquals(1, user.getId());
        assertEquals("Harshini", user.getName());
        assertEquals("harshini@gmail.com", user.getEmail());
        assertEquals(now, user.getCreatedAt());
        assertEquals(now, user.getUpdatedAt());
    }

    @Test
    void shouldSetCreatedAndUpdatedTimestamps_whenOnCreateRuns() {
        User user = new User();

        user.onCreate();

        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());

        assertEquals(user.getCreatedAt(), user.getUpdatedAt());
    }

    @Test
    void shouldUpdateUpdatedAt_whenOnUpdateRuns() {
        User user = new User();

        LocalDateTime previousTime =
                LocalDateTime.now().minusSeconds(5);

        user.setUpdatedAt(previousTime);

        user.onUpdate();

        assertNotNull(user.getUpdatedAt());
        assertTrue(user.getUpdatedAt().isAfter(previousTime));
    }
}
