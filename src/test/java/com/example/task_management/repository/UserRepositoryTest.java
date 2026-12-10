
package com.example.task_management.repository;

import com.example.task_management.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;


    // Helper method to create a user
    private User createUser() {
        return new User(
                "Harshini",
                "harshini@gmail.com"
        );
    }


    // TEST 1: Save user
    @Test
    void shouldSaveUser() {

        User user = createUser();

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("Harshini", savedUser.getName());
        assertEquals("harshini@gmail.com", savedUser.getEmail());
    }


    // TEST 2: Find user by ID
    @Test
    void shouldFindUserById() {

        User savedUser = userRepository.save(createUser());

        Optional<User> result =
                userRepository.findById(savedUser.getId());

        assertTrue(result.isPresent());
        assertEquals("Harshini", result.get().getName());
    }


    // TEST 3: Find all users
    @Test
    void shouldFindAllUsers() {

        userRepository.save(createUser());

        userRepository.save(new User(
                "Pravalika",
                "pravalika@gmail.com"
        ));

        List<User> users = userRepository.findAll();

        assertEquals(2, users.size());
    }


    // TEST 4: Find user by email
    @Test
    void shouldFindUserByEmailIgnoringCase() {

        userRepository.save(createUser());

        Optional<User> result =
                userRepository.findByEmailIgnoreCase(
                        "HARSHINI@GMAIL.COM"
                );

        assertTrue(result.isPresent());
        assertEquals("Harshini", result.get().getName());
    }


    // TEST 5: Check whether email exists
    @Test
    void shouldReturnTrue_whenEmailExists() {

        userRepository.save(createUser());

        boolean result =
                userRepository.existsByEmailIgnoreCase(
                        "harshini@gmail.com"
                );

        assertTrue(result);
    }


    // TEST 6: Check whether email does not exist
    @Test
    void shouldReturnFalse_whenEmailDoesNotExist() {

        boolean result =
                userRepository.existsByEmailIgnoreCase(
                        "unknown@gmail.com"
                );

        assertFalse(result);
    }


    // TEST 7: Delete user
    @Test
    void shouldDeleteUser() {

        User savedUser = userRepository.save(createUser());

        userRepository.delete(savedUser);

        assertFalse(
                userRepository.existsById(savedUser.getId())
        );
    }


    // TEST 8: Verify user count
    @Test
    void shouldCountUsers() {

        userRepository.save(createUser());

        userRepository.save(new User(
                "Pravalika",
                "pravalika@gmail.com"
        ));

        assertEquals(2, userRepository.count());
    }
}
