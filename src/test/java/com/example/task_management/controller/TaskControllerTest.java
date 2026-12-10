
package com.example.task_management.controller;

import com.example.task_management.dto.TaskRequestDTO;
import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.model.TaskStatus;
import com.example.task_management.service.TaskService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TaskService taskService;


    // Helper method to create response DTO
    private TaskResponseDTO createResponse() {
        return new TaskResponseDTO(
                1,
                "Learn Spring Boot",
                "Complete testing",
                TaskStatus.TODO,
                1,
                "Harshini",
                LocalDate.now().plusDays(2),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }


    // TEST 1: Create task
    @Test
    void shouldCreateTask() throws Exception {

        TaskResponseDTO response = createResponse();

        when(taskService.addTask(any(TaskRequestDTO.class)))
                .thenReturn(response);

        String requestJson = """
                {
                    "title": "Learn Spring Boot",
                    "description": "Complete testing",
                    "status": "TODO",
                    "userId": 1,
                    "dueDate": "2026-12-20"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Learn Spring Boot"))
                .andExpect(jsonPath("$.status").value("TODO"));

        verify(taskService).addTask(any(TaskRequestDTO.class));
    }


    // TEST 2: Get all tasks
    @Test
    void shouldGetAllTasks() throws Exception {

        when(taskService.getAllTasks())
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title")
                        .value("Learn Spring Boot"));

        verify(taskService).getAllTasks();
    }


    // TEST 3: Get task by ID
    @Test
    void shouldGetTaskById() throws Exception {

        when(taskService.getTaskById(1))
                .thenReturn(createResponse());

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Learn Spring Boot"));

        verify(taskService).getTaskById(1);
    }


    // TEST 4: Update task
    @Test
    void shouldUpdateTask() throws Exception {

        when(taskService.updateTask(
                eq(1), any(TaskRequestDTO.class)))
                .thenReturn(createResponse());

        String requestJson = """
                {
                    "title": "Learn Spring Boot",
                    "description": "Complete testing",
                    "status": "TODO",
                    "userId": 1,
                    "dueDate": "2026-12-20"
                }
                """;

        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Learn Spring Boot"));

        verify(taskService).updateTask(
                eq(1), any(TaskRequestDTO.class));
    }


    // TEST 5: Delete task
    @Test
    void shouldDeleteTask() throws Exception {

        doNothing().when(taskService).deleteTask(1);

        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(1);
    }


    // TEST 6: Search tasks by status
    @Test
    void shouldGetTasksByStatus() throws Exception {

        when(taskService.getTasksByStatus(TaskStatus.TODO))
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/tasks/status/TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("TODO"));

        verify(taskService).getTasksByStatus(TaskStatus.TODO);
    }


    // TEST 7: Search tasks by user ID
    @Test
    void shouldGetTasksByUserId() throws Exception {

        when(taskService.getTasksByUserId(1))
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/tasks/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(1));

        verify(taskService).getTasksByUserId(1);
    }


    // TEST 8: Validation - blank title
    @Test
    void shouldReturnBadRequest_whenTitleIsBlank() throws Exception {

        String requestJson = """
                {
                    "title": "",
                    "description": "Complete testing",
                    "status": "TODO",
                    "userId": 1,
                    "dueDate": "2026-12-20"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        verify(taskService, never())
                .addTask(any(TaskRequestDTO.class));
    }
}
