
package com.example.task_management.service;

import com.example.task_management.dto.TaskRequestDTO;
import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.dto.TaskPageResponseDTO;
import com.example.task_management.exception.ResourceNotFoundException;
import com.example.task_management.mapper.TaskMapper;
import com.example.task_management.model.Task;
import com.example.task_management.model.TaskStatus;
import com.example.task_management.model.User;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;
    private final TaskStatusTransitionValidator statusValidator;

    // Constructor injection
    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            TaskMapper taskMapper,
            TaskStatusTransitionValidator statusValidator) {

        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskMapper = taskMapper;
        this.statusValidator = statusValidator;
    }

    // Creates a task after verifying the assigned user.
    public TaskResponseDTO addTask(TaskRequestDTO request) {

        User user = getUserOrThrow(request.getUserId());

        Task task = new Task(
                request.getTitle().trim(),
                request.getDescription().trim(),
                request.getStatus(),
                user,
                request.getDueDate()
        );

        Task savedTask = taskRepository.save(task);

        return taskMapper.toResponseDTO(savedTask);
    }

    // Retrieves all tasks.
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks() {

        return taskRepository.findAll()
                .stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }

    // Retrieves tasks using cursor-based pagination.
    @Transactional(readOnly = true)
    public TaskPageResponseDTO getTaskPage(
            TaskStatus status,
            Integer after,
            int limit) {

        var page = PageRequest.of(0, limit + 1);

        List<Task> found;

        if (status == null) {

            found = after == null
                    ? taskRepository
                    .findAllByOrderByIdDesc(page)
                    : taskRepository
                    .findByIdLessThanOrderByIdDesc(
                            after, page);

        } else {

            found = after == null
                    ? taskRepository
                    .findByStatusOrderByIdDesc(
                            status, page)
                    : taskRepository
                    .findByStatusAndIdLessThanOrderByIdDesc(
                            status, after, page);
        }

        boolean more = found.size() > limit;

        List<TaskResponseDTO> items = found.stream()
                .limit(limit)
                .map(taskMapper::toResponseDTO)
                .toList();

        Integer cursor = more
                ? items.getLast().getId()
                : null;

        return new TaskPageResponseDTO(items, cursor);
    }

    // Retrieves a task by ID.
    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Integer id) {

        return taskMapper.toResponseDTO(
                getTaskOrThrow(id));
    }

    // Updates task details after validating status transition.
    public TaskResponseDTO updateTask(
            Integer id,
            TaskRequestDTO request) {

        Task task = getTaskOrThrow(id);

        User user = getUserOrThrow(request.getUserId());

        if (task.getStatus() != request.getStatus()) {

            statusValidator.validate(
                    task.getStatus(),
                    request.getStatus());
        }

        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription().trim());
        task.setStatus(request.getStatus());
        task.setUser(user);
        task.setDueDate(request.getDueDate());

        return taskMapper.toResponseDTO(
                taskRepository.save(task));
    }

    // Updates only the task status.
    public TaskResponseDTO updateTaskStatus(
            Integer id,
            TaskStatus newStatus) {

        Task task = getTaskOrThrow(id);

        statusValidator.validate(
                task.getStatus(),
                newStatus);

        task.setStatus(newStatus);

        return taskMapper.toResponseDTO(
                taskRepository.save(task));
    }

    // Deletes a task after ownership authorization.
    public void deleteTask(
            Integer id,
            Integer authenticatedUserId,
            boolean isAdmin) {

        // Reject if authenticated identity is unavailable.
        if (authenticatedUserId == null) {

            throw new AccessDeniedException(
                    "Authenticated user ID is missing.");
        }

        // Retrieve the task from the database.
        Task task = getTaskOrThrow(id);

        // Get the user assigned to the task.
        Integer taskOwnerId = task.getUser().getId();

        // Normal users cannot delete other users' tasks.
        if (!isAdmin &&
                !Objects.equals(
                        taskOwnerId,
                        authenticatedUserId)) {

            throw new AccessDeniedException(
                    "You cannot delete another user's task.");
        }

        // ADMIN or assigned user can delete the task.
        taskRepository.delete(task);
    }

    // Retrieves tasks by status.
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByStatus(
            TaskStatus status) {

        return taskRepository.findByStatus(status)
                .stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }

    // Retrieves tasks assigned to a particular user.
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByUserId(
            Integer userId) {

        getUserOrThrow(userId);

        return taskRepository.findByUserId(userId)
                .stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }

    // Retrieves a user or throws a not-found exception.
    private User getUserOrThrow(Integer id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id));
    }

    // Retrieves a task or throws a not-found exception.
    private Task getTaskOrThrow(Integer id) {

        return taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with ID: " + id));
    }
}
