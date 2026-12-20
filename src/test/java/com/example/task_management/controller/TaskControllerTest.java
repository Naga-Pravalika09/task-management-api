
package com.example.task_management.controller;

import com.example.task_management.dto.TaskRequestDTO;
import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.dto.TaskPageResponseDTO;
import com.example.task_management.service.TaskCreationService;
import com.example.task_management.model.TaskStatus;
import com.example.task_management.service.TaskService;
import com.example.task_management.TestSecurityEnvironment;
import com.example.task_management.security.JwtService;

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
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@WebMvcTest(TaskController.class)
class TaskControllerTest extends TestSecurityEnvironment {

    @Autowired
    private MockMvc mockMvc;

    // Mock the service because this test focuses on the controller.
    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private TaskCreationService taskCreationService;

    @MockitoBean
    private JwtService jwtService;

    // Creates a sample response for testing.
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

    // Test 1: Create task.
    @Test
    void shouldCreateTask() throws Exception {
        when(taskCreationService.create(eq(1), any(), any(TaskRequestDTO.class)))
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

        mockMvc.perform(post("/api/tasks").with(user("1").roles("USER")).requestAttr("authenticatedUserId", 1).header("Idempotency-Key", "27a18daf-cf0b-48c2-b18a-9a3886043a19")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Learn Spring Boot"))
                .andExpect(jsonPath("$.status").value("TODO"));

        verify(taskCreationService).create(eq(1), any(), any(TaskRequestDTO.class));
    }

    // Test 2: Get all tasks.
    @Test
    void shouldGetAllTasks() throws Exception {
        when(taskService.getTaskPage(null, null, 20))
                .thenReturn(new TaskPageResponseDTO(List.of(createResponse()), null));

        mockMvc.perform(get("/api/tasks").with(user("test").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Learn Spring Boot"))
                .andExpect(jsonPath("$.nextCursor").value(org.hamcrest.Matchers.nullValue()));

        verify(taskService).getTaskPage(null, null, 20);
    }

    @Test
    void shouldUseRequestedCursorStatusAndPageSize() throws Exception {
        when(taskService.getTaskPage(TaskStatus.TODO, 8, 100))
                .thenReturn(new TaskPageResponseDTO(List.of(createResponse()), 1));
        mockMvc.perform(get("/api/tasks?limit=101&after=8&status=TODO").with(user("test").roles("USER")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nextCursor").value(1));
        verify(taskService).getTaskPage(TaskStatus.TODO, 8, 100);
    }

    @Test
    void shouldRejectInvalidCursorAndLimit() throws Exception {
        mockMvc.perform(get("/api/tasks?limit=0").with(user("test").roles("USER")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/tasks?after=-1").with(user("test").roles("USER")))
                .andExpect(status().isBadRequest());
    }

    // Test 3: Get task by ID.
    @Test
    void shouldGetTaskById() throws Exception {
        when(taskService.getTaskById(1))
                .thenReturn(createResponse());

        mockMvc.perform(get("/api/tasks/1").with(user("test").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Learn Spring Boot"));

        verify(taskService).getTaskById(1);
    }

    // Test 4: Update task.
    @Test
    void shouldUpdateTask() throws Exception {
        when(taskService.updateTask(eq(1), any(TaskRequestDTO.class)))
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

        mockMvc.perform(put("/api/tasks/1").with(user("test").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Learn Spring Boot"));

        verify(taskService).updateTask(eq(1), any(TaskRequestDTO.class));
    }

    // Test 5: Delete task.
    @Test
    void shouldDeleteTask() throws Exception {
        doNothing().when(taskService).deleteTask(1);

        mockMvc.perform(delete("/api/tasks/1").with(user("test").roles("USER")))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(1);
    }

    // Test 6: Search tasks by status.
    @Test
    void shouldGetTasksByStatus() throws Exception {
        when(taskService.getTasksByStatus(TaskStatus.TODO))
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/tasks/status/TODO").with(user("test").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("TODO"));

        verify(taskService).getTasksByStatus(TaskStatus.TODO);
    }

    // Test 7: Search tasks by user ID.
    @Test
    void shouldGetTasksByUserId() throws Exception {
        when(taskService.getTasksByUserId(1))
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/tasks/user/1").with(user("test").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(1));

        verify(taskService).getTasksByUserId(1);
    }

    // Test 8: Reject a task with a blank title.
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

        mockMvc.perform(post("/api/tasks").with(user("1").roles("USER")).requestAttr("authenticatedUserId", 1).header("Idempotency-Key", "27a18daf-cf0b-48c2-b18c-9a3886043a19")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        // Invalid input should not reach the service.
        verify(taskCreationService, never()).create(any(), any(), any());
    }
}
