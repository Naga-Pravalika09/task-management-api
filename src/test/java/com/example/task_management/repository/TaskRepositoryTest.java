
package com.example.task_management.repository;

import com.example.task_management.model.Task;
import com.example.task_management.model.TaskStatus;
import com.example.task_management.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;


    // Helper method to create and save a user
    private User createUser() {
        User user = new User(
                "Harshini",
                "harshini@gmail.com"
        );

        return userRepository.save(user);
    }


    // TEST 1: Save task
    @Test
    void shouldSaveTask() {

        User user = createUser();

        Task task = new Task(
                "Learn Spring Boot",
                "Complete repository testing",
                TaskStatus.TODO,
                user,
                LocalDate.now().plusDays(2)
        );

        Task savedTask = taskRepository.save(task);

        assertNotNull(savedTask.getId());
        assertEquals("Learn Spring Boot", savedTask.getTitle());
    }


    // TEST 2: Find task by ID
    @Test
    void shouldFindTaskById() {

        User user = createUser();

        Task task = new Task(
                "Learn Java",
                "Practice Java",
                TaskStatus.TODO,
                user,
                LocalDate.now().plusDays(2)
        );

        Task savedTask = taskRepository.save(task);

        Optional<Task> result =
                taskRepository.findById(savedTask.getId());

        assertTrue(result.isPresent());
        assertEquals("Learn Java", result.get().getTitle());
    }


    // TEST 3: Find all tasks
    @Test
    void shouldFindAllTasks() {

        User user = createUser();

        taskRepository.save(new Task(
                "Task 1", "Description 1",
                TaskStatus.TODO, user, LocalDate.now().plusDays(1)
        ));

        taskRepository.save(new Task(
                "Task 2", "Description 2",
                TaskStatus.IN_PROGRESS, user, LocalDate.now().plusDays(2)
        ));

        List<Task> tasks = taskRepository.findAll();

        assertEquals(2, tasks.size());
    }


    // TEST 4: Find tasks by status
    @Test
    void shouldFindTasksByStatus() {

        User user = createUser();

        taskRepository.save(new Task(
                "Task 1", "Description 1",
                TaskStatus.TODO, user, LocalDate.now().plusDays(1)
        ));

        taskRepository.save(new Task(
                "Task 2", "Description 2",
                TaskStatus.IN_PROGRESS, user, LocalDate.now().plusDays(2)
        ));

        List<Task> tasks =
                taskRepository.findByStatus(TaskStatus.TODO);

        assertEquals(1, tasks.size());
        assertEquals(TaskStatus.TODO, tasks.get(0).getStatus());
    }


    // TEST 5: Find tasks by user ID
    @Test
    void shouldFindTasksByUserId() {

        User user = createUser();

        taskRepository.save(new Task(
                "Learn SQL", "Practice queries",
                TaskStatus.TODO, user, LocalDate.now().plusDays(1)
        ));

        List<Task> tasks =
                taskRepository.findByUserId(user.getId());

        assertEquals(1, tasks.size());
        assertEquals(user.getId(), tasks.get(0).getUser().getId());
    }


    // TEST 6: Check whether user has tasks
    @Test
    void shouldReturnTrue_whenUserHasTasks() {

        User user = createUser();

        taskRepository.save(new Task(
                "Learn SQL", "Practice queries",
                TaskStatus.TODO, user, LocalDate.now().plusDays(1)
        ));

        assertTrue(taskRepository.existsByUserId(user.getId()));
    }


    // TEST 7: Check whether user has no tasks
    @Test
    void shouldReturnFalse_whenUserHasNoTasks() {

        User user = createUser();

        assertFalse(taskRepository.existsByUserId(user.getId()));
    }


    // TEST 8: Delete task
    @Test
    void shouldDeleteTask() {

        User user = createUser();

        Task task = taskRepository.save(new Task(
                "Delete me", "Testing delete",
                TaskStatus.TODO, user, LocalDate.now().plusDays(1)
        ));

        taskRepository.delete(task);

        assertFalse(taskRepository.existsById(task.getId()));
    }

    @Test
    void cursorQueriesOrderByDescendingIdAndApplyStatusAndAfterFilters() {
        User user = createUser();
        Task first = taskRepository.save(new Task("First", "d", TaskStatus.TODO, user, LocalDate.now()));
        Task second = taskRepository.save(new Task("Second", "d", TaskStatus.DONE, user, LocalDate.now()));
        Task third = taskRepository.save(new Task("Third", "d", TaskStatus.TODO, user, LocalDate.now()));
        taskRepository.flush();

        assertEquals(List.of(third.getId(), second.getId()), taskRepository.findAllByOrderByIdDesc(PageRequest.of(0, 2))
                .stream().map(Task::getId).toList());
        assertEquals(List.of(second.getId(), first.getId()), taskRepository.findByIdLessThanOrderByIdDesc(third.getId(), PageRequest.of(0, 2))
                .stream().map(Task::getId).toList());
        assertEquals(List.of(third.getId(), first.getId()), taskRepository.findByStatusOrderByIdDesc(TaskStatus.TODO, PageRequest.of(0, 2))
                .stream().map(Task::getId).toList());
        assertEquals(List.of(first.getId()), taskRepository.findByStatusAndIdLessThanOrderByIdDesc(TaskStatus.TODO, third.getId(), PageRequest.of(0, 2))
                .stream().map(Task::getId).toList());
    }
}
