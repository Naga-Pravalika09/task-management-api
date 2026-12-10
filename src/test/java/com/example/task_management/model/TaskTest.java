
package com.example.task_management.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void shouldCreateTaskUsingDefaultConstructor() {
        Task task = new Task();

        assertNull(task.getId());
        assertNull(task.getTitle());
        assertNull(task.getDescription());
        assertNull(task.getStatus());
        assertNull(task.getUser());
        assertNull(task.getDueDate());
        assertNull(task.getCreatedAt());
        assertNull(task.getUpdatedAt());
    }

    @Test
    void shouldCreateTaskUsingParameterizedConstructor() {
        User user = new User("Harshini", "harshini@gmail.com");
        LocalDate dueDate = LocalDate.of(2027, 1, 1);

        Task task = new Task(
                "Learn Spring Boot",
                "Complete testing",
                TaskStatus.TODO,
                user,
                dueDate
        );

        assertEquals("Learn Spring Boot", task.getTitle());
        assertEquals("Complete testing", task.getDescription());
        assertEquals(TaskStatus.TODO, task.getStatus());
        assertEquals(user, task.getUser());
        assertEquals(dueDate, task.getDueDate());
    }

    @Test
    void shouldSetAndGetAllFields() {
        Task task = new Task();

        User user = new User("Harshini", "harshini@gmail.com");
        LocalDate dueDate = LocalDate.of(2027, 1, 1);
        LocalDateTime now = LocalDateTime.now();

        task.setId(1);
        task.setTitle("Testing");
        task.setDescription("Unit testing");
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setUser(user);
        task.setDueDate(dueDate);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        assertEquals(1, task.getId());
        assertEquals("Testing", task.getTitle());
        assertEquals("Unit testing", task.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals(user, task.getUser());
        assertEquals(dueDate, task.getDueDate());
        assertEquals(now, task.getCreatedAt());
        assertEquals(now, task.getUpdatedAt());
    }

    @Test
    void shouldSetCreatedAndUpdatedTimestamps_whenOnCreateRuns() {
        Task task = new Task();

        task.onCreate();

        assertNotNull(task.getCreatedAt());
        assertNotNull(task.getUpdatedAt());

        assertEquals(task.getCreatedAt(), task.getUpdatedAt());
    }

    @Test
    void shouldUpdateUpdatedAt_whenOnUpdateRuns() throws InterruptedException {
        Task task = new Task();

        LocalDateTime previousTime =
                LocalDateTime.now().minusSeconds(5);

        task.setUpdatedAt(previousTime);

        task.onUpdate();

        assertNotNull(task.getUpdatedAt());
        assertTrue(task.getUpdatedAt().isAfter(previousTime));
    }
}
