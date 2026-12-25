
package com.example.task_management.controller;

import com.example.task_management.dto.TaskRequestDTO;
import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.dto.TaskPageResponseDTO;
import com.example.task_management.model.TaskStatus;
import com.example.task_management.service.TaskService;
import com.example.task_management.service.TaskCreationService;
import com.example.task_management.exception.InvalidIdempotencyKeyException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskCreationService taskCreationService;

    // Constructor injection
    public TaskController(
            TaskService taskService,
            TaskCreationService taskCreationService) {

        this.taskService = taskService;
        this.taskCreationService = taskCreationService;
    }

    // Creates a task and returns HTTP 201.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponseDTO addTask(
            @RequestHeader(
                    value = "Idempotency-Key",
                    required = false) String key,
            HttpServletRequest servletRequest,
            @Valid @RequestBody TaskRequestDTO request) {

        return taskCreationService.create(
                (Integer) servletRequest.getAttribute(
                        "authenticatedUserId"),
                key,
                request
        );
    }

    // Retrieves tasks using cursor-based pagination.
    @GetMapping
    public TaskPageResponseDTO getAllTasks(
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) Integer after,
            @RequestParam(required = false) TaskStatus status) {

        int size = limit == null ? 20 : limit;

        if (size < 1) {
            throw new InvalidIdempotencyKeyException(
                    "limit must be at least 1.");
        }

        if (after != null && after < 1) {
            throw new InvalidIdempotencyKeyException(
                    "after must be a positive task ID.");
        }

        return taskService.getTaskPage(
                status,
                after,
                Math.min(size, 100)
        );
    }

    // Retrieves a task using its ID.
    @GetMapping("/{id}")
    public TaskResponseDTO getTaskById(
            @PathVariable Integer id) {

        return taskService.getTaskById(id);
    }

    // Updates the complete task details.
    @PutMapping("/{id}")
    public TaskResponseDTO updateTask(
            @PathVariable Integer id,
            @Valid @RequestBody TaskRequestDTO request) {

        return taskService.updateTask(id, request);
    }

    // Deletes a task after verifying ownership.
    // ADMIN can delete any task.
    // USER can delete only their assigned tasks.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(
            @PathVariable Integer id,
            HttpServletRequest servletRequest) {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication is required.");
        }

        Integer authenticatedUserId =
                (Integer) servletRequest.getAttribute(
                        "authenticatedUserId");

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(
                                authority.getAuthority()));

        taskService.deleteTask(
                id,
                authenticatedUserId,
                isAdmin
        );
    }

    // Searches tasks by their status.
    @GetMapping("/status/{status}")
    public List<TaskResponseDTO> getTasksByStatus(
            @PathVariable TaskStatus status) {

        return taskService.getTasksByStatus(status);
    }

    // Retrieves tasks assigned to a particular user.
    @GetMapping("/user/{userId}")
    public List<TaskResponseDTO> getTasksByUserId(
            @PathVariable Integer userId) {

        return taskService.getTasksByUserId(userId);
    }
}
