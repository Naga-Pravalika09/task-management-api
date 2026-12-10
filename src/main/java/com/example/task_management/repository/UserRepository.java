
package com.example.task_management.repository;

import com.example.task_management.model.User;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class UserRepository {

    private final Map<Integer, User> users = new HashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    // Save user
    public User save(User user) {
        if (user.getId() == null) {
            user.setId(nextId.getAndIncrement());
        }

        users.put(user.getId(), user);
        return user;
    }

    // Find user by ID
    public User findById(Integer id) {
        return users.get(id);
    }

    // Get all users
    public Collection<User> findAll() {
        return users.values();
    }

    // Delete user
    public boolean deleteById(Integer id) {
        return users.remove(id) != null;
    }

    // Find user by email (case-insensitive)
    public User findByEmailIgnoreCase(String email) {
        if (email == null) {
            return null;
        }

        return users.values().stream()
                .filter(user -> user.getEmail() != null &&
                        user.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    // Check whether email already exists
    public boolean existsByEmail(String email) {
        return findByEmailIgnoreCase(email) != null;
    }

    // Backward-compatible method
    public User findByEmail(String email) {
        return findByEmailIgnoreCase(email);
    }
}