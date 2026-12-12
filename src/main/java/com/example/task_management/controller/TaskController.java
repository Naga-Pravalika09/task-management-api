
package com.example.task_management.controller;

import com.example.task_management.dto.TaskRequestDTO;
import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.model.TaskStatus;
import com.example.task_management.service.TaskService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    // Constructor injection provides the service dependency.
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // Creates a task and returns HTTP 201.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponseDTO addTask(
            @Valid @RequestBody TaskRequestDTO request) {

        return taskService.addTask(request);
    }

    // Retrieves all tasks.
    @GetMapping
    public List<TaskResponseDTO> getAllTasks() {
        return taskService.getAllTasks();
    }

    // Retrieves a task using its ID.
    @GetMapping("/{id}")
    public TaskResponseDTO getTaskById(@PathVariable Integer id) {
        return taskService.getTaskById(id);
    }

    // Updates the complete task details.
    @PutMapping("/{id}")
    public TaskResponseDTO updateTask(
            @PathVariable Integer id,
            @Valid @RequestBody TaskRequestDTO request) {

        return taskService.updateTask(id, request);
    }

    // Deletes a task and returns HTTP 204.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Integer id) {
        taskService.deleteTask(id);
    }

    // Searches tasks by their status.
    @GetMapping("/status/{status}")
    public List<TaskResponseDTO> getTasksByStatus(
            @PathVariable TaskStatus status) {

        return taskService.getTasksByStatus(status);
    }

    // Retrieves all tasks assigned to a particular user.
    @GetMapping("/user/{userId}")
    public List<TaskResponseDTO> getTasksByUserId(
            @PathVariable Integer userId) {

        return taskService.getTasksByUserId(userId);
    }
}
