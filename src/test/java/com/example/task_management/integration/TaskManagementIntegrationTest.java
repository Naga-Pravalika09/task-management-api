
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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TaskManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;


    @Test
    void shouldCompleteUserAndTaskFlow() throws Exception {

        // STEP 1: Create a user
        String userJson = """
                {
                    "name": "Harshini",
                    "email": "integration@gmail.com"
                }
                """;

        String userResponse = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Harshini"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer userId = JsonPath.read(userResponse, "$.id");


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

        String taskResponse = mockMvc.perform(post("/api/tasks")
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


        // STEP 3: Retrieve task by ID
        mockMvc.perform(get("/api/tasks/" + taskId))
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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedTaskJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Updated Integration Testing"));


        // STEP 5: Delete task
        mockMvc.perform(delete("/api/tasks/" + taskId))
                .andExpect(status().isNoContent());


        // STEP 6: Verify task is deleted
        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isNotFound());
    }
}
