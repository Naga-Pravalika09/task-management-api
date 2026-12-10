package com.example.task_management.service;

import com.example.task_management.dto.UserRequestDTO;
import com.example.task_management.dto.UserResponseDTO;
import com.example.task_management.exception.DuplicateResourceException;
import com.example.task_management.exception.ResourceConflictException;
import com.example.task_management.exception.ResourceNotFoundException;
import com.example.task_management.model.User;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Locale;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public UserService(UserRepository userRepository, TaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    public UserResponseDTO addUser(UserRequestDTO request) {
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already exists");
        }
        User user = new User(request.getName().trim(), email);
        return convertToResponseDTO(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public Collection<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Integer id) {
        return convertToResponseDTO(getUserOrThrow(id));
    }

    public UserResponseDTO updateUser(Integer id, UserRequestDTO request) {
        User user = getUserOrThrow(id);
        String email = normalizeEmail(request.getEmail());
        userRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Email already exists");
                });
        user.setName(request.getName().trim());
        user.setEmail(email);
        return convertToResponseDTO(userRepository.save(user));
    }

    public void deleteUser(Integer id) {
        getUserOrThrow(id);
        if (taskRepository.existsByUserId(id)) {
            throw new ResourceConflictException(
                    "Cannot delete user because the user has existing tasks");
        }
        userRepository.deleteById(id);
    }

    private User getUserOrThrow(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponseDTO convertToResponseDTO(User user) {
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail(),
                user.getCreatedAt(), user.getUpdatedAt());
    }
}