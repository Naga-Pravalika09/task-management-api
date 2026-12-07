package com.example.task_management.service;

import com.example.task_management.dto.TaskRequestDTO;
import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.exception.ResourceNotFoundException;
import com.example.task_management.model.Task;
import com.example.task_management.model.User;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository) {

        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // CREATE TASK
    public TaskResponseDTO addTask(TaskRequestDTO request) {

        User user = userRepository.findById(request.getUserId());

        if (user == null) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + request.getUserId()
            );
        }

        Task task = new Task(
                null,
                request.getTitle(),
                request.getDescription(),
                request.getStatus(),
                user
        );

        Task savedTask = taskRepository.save(task);

        return convertToResponseDTO(savedTask);
    }

    // GET ALL TASKS
    public Collection<TaskResponseDTO> getAllTasks() {

        return taskRepository.findAll()
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // GET TASK BY ID
    public TaskResponseDTO getTaskById(Integer id) {

        Task task = taskRepository.findById(id);

        if (task == null) {
            throw new ResourceNotFoundException(
                    "Task not found with ID: " + id
            );
        }

        return convertToResponseDTO(task);
    }

    // UPDATE TASK
    public TaskResponseDTO updateTask(Integer id, TaskRequestDTO request) {

        Task task = taskRepository.findById(id);

        if (task == null) {
            throw new ResourceNotFoundException(
                    "Task not found with ID: " + id
            );
        }

        User user = userRepository.findById(request.getUserId());

        if (user == null) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + request.getUserId()
            );
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setUser(user);

        Task updatedTask = taskRepository.save(task);

        return convertToResponseDTO(updatedTask);
    }

    // DELETE TASK
    public void deleteTask(Integer id) {

        boolean deleted = taskRepository.deleteById(id);

        if (!deleted) {
            throw new ResourceNotFoundException(
                    "Task not found with ID: " + id
            );
        }
    }

    // SEARCH TASKS BY STATUS
    public List<TaskResponseDTO> getTasksByStatus(String status) {

        return taskRepository.findByStatus(status)
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // SEARCH TASKS BY USER ID
    public List<TaskResponseDTO> getTasksByUserId(Integer userId) {

        User user = userRepository.findById(userId);

        if (user == null) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + userId
            );
        }

        return taskRepository.findByUserId(userId)
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // CONVERT MODEL TO RESPONSE DTO
    private TaskResponseDTO convertToResponseDTO(Task task) {

        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUser().getId(),
                task.getUser().getName()
        );
    }
}