
package com.example.task_management.repository;

import com.example.task_management.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Provides database operations for User.
public interface UserRepository extends JpaRepository<User, Integer> {

    // Finds a user by email without considering uppercase/lowercase.
    Optional<User> findByEmailIgnoreCase(String email);

    // Checks whether an email is already registered.
    boolean existsByEmailIgnoreCase(String email);
}
