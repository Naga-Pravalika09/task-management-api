
package com.example.task_management.repository;

import com.example.task_management.model.User;
import com.example.task_management.model.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Provides database operations for User.
public interface UserRepository extends JpaRepository<User, Integer> {

    // Finds a user by email without considering uppercase/lowercase.
    Optional<User> findByEmailIgnoreCase(String email);

    // Checks whether an email is already registered.
    boolean existsByEmailIgnoreCase(String email);

    // Locks administrator rows in a stable order while enforcing the last-admin invariant.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select user from User user where user.role = :role order by user.id")
    List<User> findByRoleForUpdate(@Param("role") Role role);
}
