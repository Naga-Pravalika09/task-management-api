package com.example.task_management.dto;

import com.example.task_management.model.TaskStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TaskResponseDTOTest {

    @Test
    void shouldCreateDTOUsingDefaultConstructor() {
        TaskResponseDTO dto = new TaskResponseDTO();

        assertNull(dto.getId());
        assertNull(dto.getTitle());
        assertNull(dto.getDescription());
        assertNull(dto.getStatus());
        assertNull(dto.getUserId());
        assertNull(dto.getUserName());
        assertNull(dto.getDueDate());
        assertNull(dto.getCreatedAt());
        assertNull(dto.getUpdatedAt());
    }

    @Test
    void shouldSetAndGetAllFields() {
        TaskResponseDTO dto = new TaskResponseDTO();

        LocalDate dueDate = LocalDate.of(2026, 12, 31);
        LocalDateTime now = LocalDateTime.now();

        dto.setId(1);
        dto.setTitle("Learn Spring Boot");
        dto.setDescription("Complete unit testing");
        dto.setStatus(TaskStatus.IN_PROGRESS);
        dto.setUserId(10);
        dto.setUserName("Harshini");
        dto.setDueDate(dueDate);
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);

        assertEquals(1, dto.getId());
        assertEquals("Learn Spring Boot", dto.getTitle());
        assertEquals("Complete unit testing", dto.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, dto.getStatus());
        assertEquals(10, dto.getUserId());
        assertEquals("Harshini", dto.getUserName());
        assertEquals(dueDate, dto.getDueDate());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now, dto.getUpdatedAt());
    }
}