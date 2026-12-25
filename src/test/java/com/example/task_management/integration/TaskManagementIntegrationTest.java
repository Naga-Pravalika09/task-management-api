
package com.example.task_management.integration;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import com.example.task_management.TestSecurityEnvironment;
import com.example.task_management.repository.UserRepository;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.repository.EmailJobRepository;
import tools.jackson.databind.ObjectMapper;
import java.util.Map;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TaskManagementIntegrationTest extends TestSecurityEnvironment {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired private TaskRepository taskRepository;
    @Autowired private EmailJobRepository emailJobRepository;


    @Test
    void shouldCompleteUserAndTaskFlow() throws Exception {

        String adminToken = login(ADMIN_EMAIL, ADMIN_PASSWORD);

        // STEP 1: Create a user
        String userJson = """
                {
                    "name": "Harshini",
                    "email": "integration@gmail.com",
                    "password": "IntegrationPass123!"
                }
                """;

        String userResponse = mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Harshini"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer userId = JsonPath.read(userResponse, "$.id");
        var createdUser = userRepository.findById(userId).orElseThrow();
        String originalHash = createdUser.getPasswordHash();
        mockMvc.perform(put("/api/users/" + userId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Harshini\",\"email\":\"integration@gmail.com\","
                                + "\"password\":\"AttemptedChange123!\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertEquals(originalHash,
                userRepository.findById(userId).orElseThrow().getPasswordHash());
        org.junit.jupiter.api.Assertions.assertEquals(com.example.task_management.model.Role.USER,
                userRepository.findById(userId).orElseThrow().getRole());


        // STEP 2: Create a task for that user
        String taskJson = """
                {
                    "title": "Integration Testing",
                    "description": "Test complete application flow",
                    "status": "TODO",
                    "userId": %d,
                    "dueDate": "2099-12-31"
                }
                """.formatted(userId);

        String bearer = userToken("integration@gmail.com", "IntegrationPass123!");
        String idempotencyKey = "b68832fc-3ed7-4af7-b89e-a66c5f1a14ac";
        String taskResponse = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + bearer)
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title")
                        .value("Integration Testing"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer taskId = JsonPath.read(taskResponse, "$.id");

        long tasksBeforeReplay = taskRepository.count();
        long jobsBeforeReplay = emailJobRepository.count();
        mockMvc.perform(post("/api/tasks").header("Authorization", "Bearer " + bearer)
                        .header("Idempotency-Key", idempotencyKey).contentType(MediaType.APPLICATION_JSON).content(taskJson))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(taskId));
        org.junit.jupiter.api.Assertions.assertEquals(tasksBeforeReplay, taskRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(jobsBeforeReplay, emailJobRepository.count());
        mockMvc.perform(post("/api/tasks").header("Authorization", "Bearer " + bearer)
                        .header("Idempotency-Key", idempotencyKey).contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson.replace("Integration Testing", "Different payload")))
                .andExpect(status().isUnprocessableEntity());


        // STEP 3: Retrieve task by ID
        String userToken = userToken("integration@gmail.com", "IntegrationPass123!");
        mockMvc.perform(get("/api/tasks/" + taskId).header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.userId").value(userId));


        // STEP 4: Update task
        String updatedTaskJson = """
                {
                    "title": "Updated Integration Testing",
                    "description": "Updated task description",
                    "status": "TODO",
                    "userId": %d,
                    "dueDate": "2099-12-31"
                }
                """.formatted(userId);

        mockMvc.perform(put("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedTaskJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Updated Integration Testing"));


        // STEP 5: Delete task
        mockMvc.perform(delete("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNoContent());


        // STEP 6: Verify task is deleted
        mockMvc.perform(get("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNotFound());
    }

    private String login(String email, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.accessToken");
    }

    private String userToken(String email, String password) throws Exception {
        return login(email, password);
    }
}
