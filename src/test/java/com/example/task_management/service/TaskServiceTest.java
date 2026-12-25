
package com.example.task_management.service;
import org.springframework.security.access.AccessDeniedException;
import com.example.task_management.dto.TaskRequestDTO;
import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.exception.ResourceConflictException;
import com.example.task_management.exception.ResourceNotFoundException;
import com.example.task_management.mapper.TaskMapper;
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
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.eq;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    TaskRepository taskRepository;

    @Mock
    UserRepository userRepository;

    // Uses the real mapper for entity-to-DTO conversion.
    @Spy
    TaskMapper taskMapper = new TaskMapper();

    // Uses the real validator to check status transitions.
    @Spy
    TaskStatusTransitionValidator statusValidator =
            new TaskStatusTransitionValidator();

    @InjectMocks
    TaskService taskService;

    // Creates a sample user for testing.
    private User user() {
        User u = new User("Alice", "alice@example.com");
        u.setId(1);
        return u;
    }

    // Creates a sample task for testing.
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

    // Creates a sample request DTO.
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
    void cursorPageFetchesOneExtraAndUsesLastReturnedIdWhenMoreExist() {
        Task first = task(TaskStatus.TODO); first.setId(10);
        Task second = task(TaskStatus.TODO); second.setId(9);
        when(taskRepository.findByIdLessThanOrderByIdDesc(eq(12), any(Pageable.class)))
                .thenReturn(List.of(first, second));
        var page = taskService.getTaskPage(null, 12, 1);
        assertEquals(List.of(10), page.items().stream().map(TaskResponseDTO::getId).toList());
        assertEquals(10, page.nextCursor());
    }

    @Test
    void cursorPageStatusFilterAndTerminalPageReturnNullCursor() {
        Task item = task(TaskStatus.DONE);
        when(taskRepository.findByStatusOrderByIdDesc(eq(TaskStatus.DONE), any(Pageable.class)))
                .thenReturn(List.of(item));
        var page = taskService.getTaskPage(TaskStatus.DONE, null, 2);
        assertEquals(1, page.items().size());
        assertNull(page.nextCursor());
    }

    @Test
    void cursorPageWithoutStatusOrCursorUsesNewestFirstQuery() {
        when(taskRepository.findAllByOrderByIdDesc(any(Pageable.class))).thenReturn(List.of());
        var page = taskService.getTaskPage(null, null, 20);
        assertTrue(page.items().isEmpty());
        assertNull(page.nextCursor());
    }

    @Test
    void cursorPageCombinesStatusAndCursor() {
        when(taskRepository.findByStatusAndIdLessThanOrderByIdDesc(eq(TaskStatus.TODO), eq(6), any(Pageable.class)))
                .thenReturn(List.of(task(TaskStatus.TODO)));
        assertNull(taskService.getTaskPage(TaskStatus.TODO, 6, 20).nextCursor());
    }

    // Test 1: Create task successfully.
    @Test
    void shouldCreateTask_whenUserExists() {
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user()));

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

    // Test 2: Reject task creation for an unknown user.
    @Test
    void shouldThrowNotFound_whenCreatingTaskForUnknownUser() {
        when(userRepository.findById(1))
                .thenReturn(Optional.empty());

        assertEquals(
                "User not found with ID: 1",
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> taskService.addTask(request(TaskStatus.TODO))
                ).getMessage()
        );
    }

    // Test 3: Get all tasks.
    @Test
    void shouldReturnAllTasks_whenTasksExist() {
        when(taskRepository.findAll())
                .thenReturn(List.of(task(TaskStatus.TODO)));

        assertEquals(1, taskService.getAllTasks().size());
    }

    // Test 4: Return an empty list when no tasks exist.
    @Test
    void shouldReturnEmptyList_whenNoTasksExist() {
        when(taskRepository.findAll())
                .thenReturn(List.of());

        assertTrue(taskService.getAllTasks().isEmpty());
    }

    // Test 5: Get a task using its ID.
    @Test
    void shouldReturnTask_whenIdExists() {
        when(taskRepository.findById(10))
                .thenReturn(Optional.of(task(TaskStatus.TODO)));

        assertEquals("Title", taskService.getTaskById(10).getTitle());
    }

    // Test 6: Handle an unknown task ID.
    @Test
    void shouldThrowNotFound_whenGettingUnknownTask() {
        when(taskRepository.findById(99))
                .thenReturn(Optional.empty());

        assertEquals(
                "Task not found with ID: 99",
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> taskService.getTaskById(99)
                ).getMessage()
        );
    }

    // Test 7: Update task without changing its status.
    @Test
    void shouldUpdateTask_whenStatusDoesNotChange() {
        Task t = task(TaskStatus.TODO);

        when(taskRepository.findById(10))
                .thenReturn(Optional.of(t));
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user()));
        when(taskRepository.save(t))
                .thenReturn(t);

        TaskResponseDTO result =
                taskService.updateTask(10, request(TaskStatus.TODO));

        assertEquals("New title", result.getTitle());
    }

    // Test 8: Update task with an allowed status transition.
    @Test
    void shouldUpdateTask_whenStatusTransitionIsAllowed() {
        Task t = task(TaskStatus.TODO);

        when(taskRepository.findById(10))
                .thenReturn(Optional.of(t));
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user()));
        when(taskRepository.save(t))
                .thenReturn(t);

        assertEquals(
                TaskStatus.IN_PROGRESS,
                taskService.updateTask(
                        10,
                        request(TaskStatus.IN_PROGRESS)
                ).getStatus()
        );
    }

    // Test 9: Reject updating an unknown task.
    @Test
    void shouldThrowNotFound_whenUpdatingUnknownTask() {
        when(taskRepository.findById(10))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(10, request(TaskStatus.TODO))
        );
    }

    // Test 10: Reject updating a task with an unknown user.
    @Test
    void shouldThrowNotFound_whenUpdatingTaskToUnknownUser() {
        when(taskRepository.findById(10))
                .thenReturn(Optional.of(task(TaskStatus.TODO)));

        when(userRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(10, request(TaskStatus.TODO))
        );
    }

    // Test 11: Check all valid status transitions.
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

        when(taskRepository.findById(10))
                .thenReturn(Optional.of(t));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(i -> i.getArgument(0));

        TaskResponseDTO result =
                taskService.updateTaskStatus(10, newStatus);

        assertEquals(newStatus, result.getStatus());
    }

    // Test 12: Reject all invalid status transitions.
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

        when(taskRepository.findById(10))
                .thenReturn(Optional.of(t));

        assertThrows(
                ResourceConflictException.class,
                () -> taskService.updateTaskStatus(10, newStatus)
        );

        verify(taskRepository, never()).save(any(Task.class));
    }

    // Test 13: Handle status update for an unknown task.
    @Test
    void shouldThrowNotFound_whenUpdatingStatusForUnknownTask() {
        when(taskRepository.findById(10))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTaskStatus(10, TaskStatus.DONE)
        );
    }

    // Test 14: Delete an existing task.

    // Test 14: USER can delete their own task.
    @Test
    void shouldDeleteTask_whenTaskExists() {

        Task t = task(TaskStatus.TODO);

        when(taskRepository.findById(10))
                .thenReturn(Optional.of(t));

        taskService.deleteTask(10, 1, false);

        verify(taskRepository).delete(t);
    }

    // Test 15: Handle deleting an unknown task.
    @Test
    void shouldThrowNotFound_whenDeletingUnknownTask() {

        when(taskRepository.findById(10))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.deleteTask(10, 1, false)
        );

        verify(taskRepository, never())
                .delete(any(Task.class));
    }

    // Test 16: USER cannot delete another user's task.
    @Test
    void shouldRejectDeletingOtherUsersTask() {

        Task t = task(TaskStatus.TODO);

        when(taskRepository.findById(10))
                .thenReturn(Optional.of(t));

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> taskService.deleteTask(10, 2, false)
        );

        assertEquals(
                "You cannot delete another user's task.",
                exception.getMessage()
        );

        verify(taskRepository, never())
                .delete(any(Task.class));
    }

    // Test 17: ADMIN can delete another user's task.
    @Test
    void shouldAllowAdminToDeleteAnyTask() {

        Task t = task(TaskStatus.TODO);

        when(taskRepository.findById(10))
                .thenReturn(Optional.of(t));

        taskService.deleteTask(10, 2, true);

        verify(taskRepository).delete(t);
    }

    // Test 18: Reject deletion when user ID is missing.
    @Test
    void shouldRejectDeleteWhenAuthenticatedUserIdIsMissing() {

        assertThrows(
                AccessDeniedException.class,
                () -> taskService.deleteTask(10, null, false)
        );

        verifyNoInteractions(taskRepository);
    }


    // Test 16: Search tasks by status.
    @Test
    void shouldReturnTasksByStatus_whenMatchesExist() {
        when(taskRepository.findByStatus(TaskStatus.TODO))
                .thenReturn(List.of(task(TaskStatus.TODO)));

        assertEquals(
                1,
                taskService.getTasksByStatus(TaskStatus.TODO).size()
        );
    }

    // Test 17: Return an empty list when status has no matching tasks.
    @Test
    void shouldReturnEmptyTasksByStatus_whenNoMatchesExist() {
        when(taskRepository.findByStatus(TaskStatus.DONE))
                .thenReturn(List.of());

        assertTrue(
                taskService.getTasksByStatus(TaskStatus.DONE).isEmpty()
        );
    }

    // Test 18: Search tasks belonging to an existing user.
    @Test
    void shouldReturnTasksByUser_whenUserExists() {
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user()));

        when(taskRepository.findByUserId(1))
                .thenReturn(List.of(task(TaskStatus.TODO)));

        assertEquals(1, taskService.getTasksByUserId(1).size());
    }

    // Test 19: Return an empty list when the user has no tasks.
    @Test
    void shouldReturnEmptyTasksByUser_whenUserHasNoTasks() {
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user()));

        when(taskRepository.findByUserId(1))
                .thenReturn(List.of());

        assertTrue(taskService.getTasksByUserId(1).isEmpty());
    }

    // Test 20: Reject searching tasks for an unknown user.
    @Test
    void shouldThrowNotFound_whenSearchingTasksForUnknownUser() {
        when(userRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTasksByUserId(1)
        );
    }
}
