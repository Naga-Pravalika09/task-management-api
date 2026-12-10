package com.example.task_management.service;

import com.example.task_management.dto.TaskRequestDTO;
import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.exception.ResourceConflictException;
import com.example.task_management.exception.ResourceNotFoundException;
import com.example.task_management.model.Task;
import com.example.task_management.model.TaskStatus;
import com.example.task_management.model.User;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public TaskResponseDTO addTask(TaskRequestDTO request) {
        User user = getUserOrThrow(request.getUserId());
        Task task = new Task(
                request.getTitle().trim(),
                request.getDescription().trim(),
                request.getStatus(),
                user,
                request.getDueDate()
        );
        return convertToResponseDTO(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks() {
        return taskRepository.findAll().stream()
                .map(this::convertToResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Integer id) {
        return convertToResponseDTO(getTaskOrThrow(id));
    }

    public TaskResponseDTO updateTask(Integer id, TaskRequestDTO request) {
        Task task = getTaskOrThrow(id);
        User user = getUserOrThrow(request.getUserId());

        if (task.getStatus() != request.getStatus()) {
            validateStatusTransition(task.getStatus(), request.getStatus());
        }
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription().trim());
        task.setStatus(request.getStatus());
        task.setUser(user);
        task.setDueDate(request.getDueDate());
        return convertToResponseDTO(taskRepository.save(task));
    }

    public TaskResponseDTO updateTaskStatus(Integer id, TaskStatus newStatus) {
        Task task = getTaskOrThrow(id);
        validateStatusTransition(task.getStatus(), newStatus);
        task.setStatus(newStatus);
        return convertToResponseDTO(taskRepository.save(task));
    }

    private void validateStatusTransition(TaskStatus current, TaskStatus next) {
        boolean allowed = switch (current) {
            case TODO -> next == TaskStatus.IN_PROGRESS || next == TaskStatus.CANCELLED;
            case IN_PROGRESS -> next == TaskStatus.IN_REVIEW ||
                    next == TaskStatus.DONE || next == TaskStatus.CANCELLED;
            case IN_REVIEW -> next == TaskStatus.IN_PROGRESS ||
                    next == TaskStatus.DONE || next == TaskStatus.CANCELLED;
            case DONE, CANCELLED -> false;
        };
        if (!allowed) {
            throw new ResourceConflictException(
                    "Status cannot be changed from " + current + " to " + next);
        }
    }

    public void deleteTask(Integer id) {
        taskRepository.delete(getTaskOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status).stream()
                .map(this::convertToResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByUserId(Integer userId) {
        getUserOrThrow(userId);
        return taskRepository.findByUserId(userId).stream()
                .map(this::convertToResponseDTO).toList();
    }

    private User getUserOrThrow(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    private Task getTaskOrThrow(Integer id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + id));
    }

    private TaskResponseDTO convertToResponseDTO(Task task) {
        return new TaskResponseDTO(task.getId(), task.getTitle(), task.getDescription(),
                task.getStatus(), task.getUser().getId(), task.getUser().getName(),
                task.getDueDate(), task.getCreatedAt(), task.getUpdatedAt());
    }
}