package com.example.task_management.dto;

import com.example.task_management.model.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskStatusUpdateDTOTest {

    @Test
    void shouldCreateDTOUsingConstructor() {
        TaskStatusUpdateDTO dto =
                new TaskStatusUpdateDTO(TaskStatus.IN_PROGRESS);

        assertEquals(TaskStatus.IN_PROGRESS, dto.getStatus());
    }

    @Test
    void shouldCreateDTOUsingDefaultConstructor() {
        TaskStatusUpdateDTO dto = new TaskStatusUpdateDTO();

        assertNull(dto.getStatus());
    }

    @Test
    void shouldSetAndGetStatus() {
        TaskStatusUpdateDTO dto = new TaskStatusUpdateDTO();

        dto.setStatus(TaskStatus.DONE);

        assertEquals(TaskStatus.DONE, dto.getStatus());
    }
}