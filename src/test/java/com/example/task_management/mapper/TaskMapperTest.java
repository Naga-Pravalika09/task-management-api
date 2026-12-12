
package com.example.task_management.mapper;

import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.model.Task;
import com.example.task_management.model.TaskStatus;
import com.example.task_management.model.User;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TaskMapperTest {

    private final TaskMapper taskMapper = new TaskMapper();

    // Test that Task entity values are correctly copied into the response DTO.
    @Test
    void shouldConvertTaskToResponseDTO() {

        User user = new User("Alice", "alice@example.com");
        user.setId(1);

        LocalDate dueDate = LocalDate.of(2027, 1, 1);
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        Task task = new Task(
                "Learn Spring Boot",
                "Complete testing",
                TaskStatus.TODO,
                user,
                dueDate
        );

        task.setId(10);
        task.setCreatedAt(createdAt);
        task.setUpdatedAt(updatedAt);

        TaskResponseDTO result = taskMapper.toResponseDTO(task);

        assertNotNull(result);
        assertEquals(10, result.getId());
        assertEquals("Learn Spring Boot", result.getTitle());
        assertEquals("Complete testing", result.getDescription());
        assertEquals(TaskStatus.TODO, result.getStatus());
        assertEquals(1, result.getUserId());
        assertEquals("Alice", result.getUserName());
        assertEquals(dueDate, result.getDueDate());
        assertEquals(createdAt, result.getCreatedAt());
        assertEquals(updatedAt, result.getUpdatedAt());
    }
}
