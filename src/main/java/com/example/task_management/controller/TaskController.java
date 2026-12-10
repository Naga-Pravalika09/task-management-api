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
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // CREATE TASK
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponseDTO addTask(
            @Valid @RequestBody TaskRequestDTO request) {
        return taskService.addTask(request);
    }

    // GET ALL TASKS
    @GetMapping
    public List<TaskResponseDTO> getAllTasks() {
        return taskService.getAllTasks();
    }

    // GET TASK BY ID
    @GetMapping("/{id}")
    public TaskResponseDTO getTaskById(@PathVariable Integer id) {
        return taskService.getTaskById(id);
    }

    // UPDATE TASK
    @PutMapping("/{id}")
    public TaskResponseDTO updateTask(
            @PathVariable Integer id,
            @Valid @RequestBody TaskRequestDTO request) {

        return taskService.updateTask(id, request);
    }

    // DELETE TASK
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Integer id) {
        taskService.deleteTask(id);
    }

    // SEARCH TASKS BY STATUS
    @GetMapping("/status/{status}")
    public List<TaskResponseDTO> getTasksByStatus(
            @PathVariable TaskStatus status) {
        return taskService.getTasksByStatus(status);
    }

    // SEARCH TASKS BY USER ID
    @GetMapping("/user/{userId}")
    public List<TaskResponseDTO> getTasksByUserId(
            @PathVariable Integer userId) {
        return taskService.getTasksByUserId(userId);
    }
}