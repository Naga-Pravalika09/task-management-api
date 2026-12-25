
package com.example.task_management.service;

import com.example.task_management.dto.UserRequestDTO;
import com.example.task_management.dto.UserResponseDTO;
import com.example.task_management.exception.DuplicateResourceException;
import com.example.task_management.exception.ResourceConflictException;
import com.example.task_management.exception.ResourceNotFoundException;
import com.example.task_management.mapper.UserMapper;
import com.example.task_management.model.User;
import com.example.task_management.model.Role;
import com.example.task_management.dto.UserUpdateRequestDTO;
import com.example.task_management.dto.PasswordChangeRequestDTO;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection provides the required dependencies.
    public UserService(UserRepository userRepository,
                       TaskRepository taskRepository,
                       UserMapper userMapper,
                       PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    // Creates a user after checking for duplicate email addresses.
    public UserResponseDTO addUser(UserRequestDTO request) {

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already exists");
        }

        User user = new User(request.getName().trim(), email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);

        return userMapper.toResponseDTO(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll().stream()
                .map(userMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Integer id) {

        return userMapper.toResponseDTO(getUserOrThrow(id));
    }

    // Updates user details while preventing duplicate email addresses.
    public UserResponseDTO updateUser(Integer id, UserUpdateRequestDTO request) {

        User user = getUserOrThrow(id);

        String email = normalizeEmail(request.email());

        userRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Email already exists");
                });

        user.setName(request.name().trim());
        user.setEmail(email);

        return userMapper.toResponseDTO(userRepository.save(user));
    }

    public void changeUserPassword(Integer id, PasswordChangeRequestDTO request) {
        User user = getUserOrThrow(id);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        if (user.getRole() == null) {
            user.setRole(Role.USER);
        }
        userRepository.save(user);
    }

    // Prevents deleting users who still have assigned tasks.
    public void deleteUser(Integer id) {

        User user = getUserOrThrow(id);

        if (user.getRole() == Role.ADMIN
                && userRepository.findByRoleForUpdate(Role.ADMIN).size() <= 1) {
            throw new ResourceConflictException("Cannot delete the last administrator");
        }

        if (taskRepository.existsByUserId(id)) {
            throw new ResourceConflictException(
                    "Cannot delete user because the user has existing tasks"
            );
        }

        userRepository.deleteById(id);
    }

    // Reusable lookup that throws an exception if the user is missing.
    private User getUserOrThrow(Integer id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        ));
    }

    // Standardizes emails before saving or checking duplicates.
    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }
}
