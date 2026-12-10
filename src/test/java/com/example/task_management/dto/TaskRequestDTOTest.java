package com.example.task_management.dto;

import com.example.task_management.model.TaskStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskRequestDTOTest {

    @Test
    void shouldCreateDTOUsingDefaultConstructor() {
        TaskRequestDTO dto = new TaskRequestDTO();

        assertNull(dto.getTitle());
        assertNull(dto.getDescription());
        assertNull(dto.getStatus());
        assertNull(dto.getUserId());
        assertNull(dto.getDueDate());
    }

    @Test
    void shouldSetAndGetAllFields() {
        TaskRequestDTO dto = new TaskRequestDTO();

        LocalDate dueDate = LocalDate.of(2026, 12, 31);

        dto.setTitle("Learn Spring Boot");
        dto.setDescription("Complete testing");
        dto.setStatus(TaskStatus.IN_PROGRESS);
        dto.setUserId(1);
        dto.setDueDate(dueDate);

        assertEquals("Learn Spring Boot", dto.getTitle());
        assertEquals("Complete testing", dto.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, dto.getStatus());
        assertEquals(1, dto.getUserId());
        assertEquals(dueDate, dto.getDueDate());
    }
}