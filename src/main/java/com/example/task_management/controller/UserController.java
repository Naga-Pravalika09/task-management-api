
package com.example.task_management.controller;

import com.example.task_management.dto.UserRequestDTO;
import com.example.task_management.dto.UserResponseDTO;
import com.example.task_management.dto.UserUpdateRequestDTO;
import com.example.task_management.service.UserService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Constructor injection provides the service dependency.
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Creates a user and returns HTTP 201.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO addUser(
            @Valid @RequestBody UserRequestDTO request) {

        return userService.addUser(request);
    }

    // Retrieves all users.
    @GetMapping
    public List<UserResponseDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    // Retrieves a user using their ID.
    @GetMapping("/{id}")
    public UserResponseDTO getUserById(@PathVariable Integer id) {
        return userService.getUserById(id);
    }

    // Updates user information.
    @PutMapping("/{id}")
    public UserResponseDTO updateUser(
            @PathVariable Integer id,
            @Valid @RequestBody UserUpdateRequestDTO request) {

        return userService.updateUser(id, request);
    }

    // Deletes a user and returns HTTP 204.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
    }

}
