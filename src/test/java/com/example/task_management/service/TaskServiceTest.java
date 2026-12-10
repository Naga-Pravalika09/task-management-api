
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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    TaskRepository taskRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    TaskService taskService;

    private User user() {
        User u = new User("Alice", "alice@example.com");
        u.setId(1);
        return u;
    }

    private Task task(TaskStatus status) {
        Task t = new Task(
                "Title",
                "Description",
                status,
                user(),
                LocalDate.of(2027, 1, 1)
        );

        t.setId(10);
        t.setCreatedAt(LocalDateTime.now());
        t.setUpdatedAt(LocalDateTime.now());

        return t;
    }

    private TaskRequestDTO request(TaskStatus status) {
        return new TaskRequestDTO(
                " New title ",
                " New description ",
                status,
                1,
                LocalDate.of(2027, 1, 1)
        );
    }

    @Test
    void shouldCreateTask_whenUserExists() {
        when(userRepository.findById(1)).thenReturn(Optional.of(user()));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(i -> {
                    Task t = i.getArgument(0);
                    t.setId(10);
                    return t;
                });

        TaskResponseDTO result =
                taskService.addTask(request(TaskStatus.TODO));

        assertEquals(10, result.getId());
        assertEquals("New title", result.getTitle());
        assertEquals("Alice", result.getUserName());
    }

    @Test
    void shouldThrowNotFound_whenCreatingTaskForUnknownUser() {
        when(userRepository.findById(1)).thenReturn(Optional.empty());

        assertEquals(
                "User not found with ID: 1",
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> taskService.addTask(request(TaskStatus.TODO))
                ).getMessage()
        );
    }

    @Test
    void shouldReturnAllTasks_whenTasksExist() {
        when(taskRepository.findAll())
                .thenReturn(List.of(task(TaskStatus.TODO)));

        assertEquals(1, taskService.getAllTasks().size());
    }

    @Test
    void shouldReturnEmptyList_whenNoTasksExist() {
        when(taskRepository.findAll()).thenReturn(List.of());

        assertTrue(taskService.getAllTasks().isEmpty());
    }

    @Test
    void shouldReturnTask_whenIdExists() {
        when(taskRepository.findById(10))
                .thenReturn(Optional.of(task(TaskStatus.TODO)));

        assertEquals("Title", taskService.getTaskById(10).getTitle());
    }

    @Test
    void shouldThrowNotFound_whenGettingUnknownTask() {
        when(taskRepository.findById(99)).thenReturn(Optional.empty());

        assertEquals(
                "Task not found with ID: 99",
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> taskService.getTaskById(99)
                ).getMessage()
        );
    }

    @Test
    void shouldUpdateTask_whenStatusDoesNotChange() {
        Task t = task(TaskStatus.TODO);

        when(taskRepository.findById(10)).thenReturn(Optional.of(t));
        when(userRepository.findById(1)).thenReturn(Optional.of(user()));
        when(taskRepository.save(t)).thenReturn(t);

        TaskResponseDTO result =
                taskService.updateTask(10, request(TaskStatus.TODO));

        assertEquals("New title", result.getTitle());
    }

    @Test
    void shouldUpdateTask_whenStatusTransitionIsAllowed() {
        Task t = task(TaskStatus.TODO);

        when(taskRepository.findById(10)).thenReturn(Optional.of(t));
        when(userRepository.findById(1)).thenReturn(Optional.of(user()));
        when(taskRepository.save(t)).thenReturn(t);

        assertEquals(
                TaskStatus.IN_PROGRESS,
                taskService.updateTask(
                        10,
                        request(TaskStatus.IN_PROGRESS)
                ).getStatus()
        );
    }

    @Test
    void shouldThrowNotFound_whenUpdatingUnknownTask() {
        when(taskRepository.findById(10)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(10, request(TaskStatus.TODO))
        );
    }

    @Test
    void shouldThrowNotFound_whenUpdatingTaskToUnknownUser() {
        when(taskRepository.findById(10))
                .thenReturn(Optional.of(task(TaskStatus.TODO)));

        when(userRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(10, request(TaskStatus.TODO))
        );
    }

    // VALID STATUS TRANSITIONS

    @ParameterizedTest
    @CsvSource({
            "TODO, IN_PROGRESS",
            "TODO, CANCELLED",
            "IN_PROGRESS, IN_REVIEW",
            "IN_PROGRESS, DONE",
            "IN_PROGRESS, CANCELLED",
            "IN_REVIEW, IN_PROGRESS",
            "IN_REVIEW, DONE",
            "IN_REVIEW, CANCELLED"
    })
    void shouldAllowValidStatusTransitions(
            TaskStatus currentStatus,
            TaskStatus newStatus
    ) {
        Task t = task(currentStatus);

        when(taskRepository.findById(10)).thenReturn(Optional.of(t));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(i -> i.getArgument(0));

        TaskResponseDTO result =
                taskService.updateTaskStatus(10, newStatus);

        assertEquals(newStatus, result.getStatus());
    }

    // INVALID STATUS TRANSITIONS

    @ParameterizedTest
    @CsvSource({
            "TODO, DONE",
            "TODO, IN_REVIEW",
            "IN_PROGRESS, TODO",
            "IN_REVIEW, TODO",
            "DONE, IN_PROGRESS",
            "DONE, CANCELLED",
            "CANCELLED, IN_PROGRESS",
            "CANCELLED, DONE"
    })
    void shouldRejectInvalidStatusTransitions(
            TaskStatus currentStatus,
            TaskStatus newStatus
    ) {
        Task t = task(currentStatus);

        when(taskRepository.findById(10)).thenReturn(Optional.of(t));

        assertThrows(
                ResourceConflictException.class,
                () -> taskService.updateTaskStatus(10, newStatus)
        );

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldThrowNotFound_whenUpdatingStatusForUnknownTask() {
        when(taskRepository.findById(10)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTaskStatus(10, TaskStatus.DONE)
        );
    }

    @Test
    void shouldDeleteTask_whenTaskExists() {
        Task t = task(TaskStatus.TODO);

        when(taskRepository.findById(10)).thenReturn(Optional.of(t));

        taskService.deleteTask(10);

        verify(taskRepository).delete(t);
    }

    @Test
    void shouldThrowNotFound_whenDeletingUnknownTask() {
        when(taskRepository.findById(10)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.deleteTask(10)
        );
    }

    @Test
    void shouldReturnTasksByStatus_whenMatchesExist() {
        when(taskRepository.findByStatus(TaskStatus.TODO))
                .thenReturn(List.of(task(TaskStatus.TODO)));

        assertEquals(
                1,
                taskService.getTasksByStatus(TaskStatus.TODO).size()
        );
    }

    @Test
    void shouldReturnEmptyTasksByStatus_whenNoMatchesExist() {
        when(taskRepository.findByStatus(TaskStatus.DONE))
                .thenReturn(List.of());

        assertTrue(taskService.getTasksByStatus(TaskStatus.DONE).isEmpty());
    }

    @Test
    void shouldReturnTasksByUser_whenUserExists() {
        when(userRepository.findById(1)).thenReturn(Optional.of(user()));

        when(taskRepository.findByUserId(1))
                .thenReturn(List.of(task(TaskStatus.TODO)));

        assertEquals(1, taskService.getTasksByUserId(1).size());
    }

    @Test
    void shouldReturnEmptyTasksByUser_whenUserHasNoTasks() {
        when(userRepository.findById(1)).thenReturn(Optional.of(user()));

        when(taskRepository.findByUserId(1)).thenReturn(List.of());

        assertTrue(taskService.getTasksByUserId(1).isEmpty());
    }

    @Test
    void shouldThrowNotFound_whenSearchingTasksForUnknownUser() {
        when(userRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTasksByUserId(1)
        );
    }
}
