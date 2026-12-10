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
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public UserService(UserRepository userRepository, TaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }


    public UserResponseDTO addUser(UserRequestDTO request) {

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already exists");
        }

        User user = new User(
                request.getName().trim(),
                email
        );

        LocalDateTime now = LocalDateTime.now();

        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        return convertToResponseDTO(userRepository.save(user));
    }


    public Collection<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToResponseDTO).toList();
    }

    public UserResponseDTO getUserById(Integer id) {
        return convertToResponseDTO(getUserOrThrow(id));
    }

    public UserResponseDTO updateUser(Integer id, UserRequestDTO request) {
        User user = getUserOrThrow(id);
        String email = normalizeEmail(request.getEmail());
        User existing = userRepository.findByEmail(email);
        if (existing != null && !existing.getId().equals(id)) {
            throw new DuplicateResourceException("Email already exists");
        }
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setUpdatedAt(LocalDateTime.now());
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
        User user = userRepository.findById(id);
        if (user == null) throw new ResourceNotFoundException("User not found with ID: " + id);
        return user;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponseDTO convertToResponseDTO(User user) {
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail(),
                user.getCreatedAt(), user.getUpdatedAt());
    }
}