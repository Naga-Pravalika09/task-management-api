
package com.example.task_management.controller;

import com.example.task_management.dto.UserRequestDTO;
import com.example.task_management.dto.UserResponseDTO;
import com.example.task_management.dto.UserUpdateRequestDTO;
import com.example.task_management.service.UserService;
import com.example.task_management.TestSecurityEnvironment;
import com.example.task_management.security.JwtService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@WebMvcTest(UserController.class)
class UserControllerTest extends TestSecurityEnvironment {

    @Autowired
    private MockMvc mockMvc;

    // Mocks the service because this test focuses on the controller.
    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    // Creates sample response data for controller tests.
    private UserResponseDTO createResponse() {
        return new UserResponseDTO(
                1,
                "Harshini",
                "harshini@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    // TEST 1: Create user
    @Test
    void shouldCreateUser() throws Exception {

        when(userService.addUser(any(UserRequestDTO.class)))
                .thenReturn(createResponse());

        String requestJson = """
                {
                    "name": "Harshini",
                    "email": "harshini@gmail.com",
                    "password": "SecurePass123!"
                }
                """;

        mockMvc.perform(post("/api/users").with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Harshini"))
                .andExpect(jsonPath("$.email").value("harshini@gmail.com"));

        verify(userService).addUser(any(UserRequestDTO.class));
    }

    // TEST 2: Get all users
    @Test
    void shouldGetAllUsers() throws Exception {

        when(userService.getAllUsers())
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/users").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Harshini"));

        verify(userService).getAllUsers();
    }

    // TEST 3: Get user by ID
    @Test
    void shouldGetUserById() throws Exception {

        when(userService.getUserById(1))
                .thenReturn(createResponse());

        mockMvc.perform(get("/api/users/1").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Harshini"));

        verify(userService).getUserById(1);
    }

    // TEST 4: Update user
    @Test
    void shouldUpdateUser() throws Exception {

        when(userService.updateUser(
                eq(1), any(UserUpdateRequestDTO.class)))
                .thenReturn(createResponse());

        String requestJson = """
                {
                    "name": "Harshini",
                    "email": "harshini@gmail.com"
                }
                """;

        mockMvc.perform(put("/api/users/1").with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Harshini"));

        verify(userService).updateUser(
                eq(1), any(UserUpdateRequestDTO.class));
    }

    // TEST 5: Delete user
    @Test
    void shouldDeleteUser() throws Exception {

        doNothing().when(userService).deleteUser(1);

        mockMvc.perform(delete("/api/users/1").with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1);
    }

    // TEST 6: Validation - blank name
    @Test
    void shouldReturnBadRequest_whenNameIsBlank() throws Exception {

        String requestJson = """
                {
                    "name": "",
                    "email": "harshini@gmail.com",
                    "password": "SecurePass123!"
                }
                """;

        mockMvc.perform(post("/api/users").with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        verify(userService, never())
                .addUser(any(UserRequestDTO.class));
    }

    // TEST 7: Validation - invalid email
    @Test
    void shouldReturnBadRequest_whenEmailIsInvalid() throws Exception {

        String requestJson = """
                {
                    "name": "Harshini",
                    "email": "invalid-email",
                    "password": "SecurePass123!"
                }
                """;

        mockMvc.perform(post("/api/users").with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        verify(userService, never())
                .addUser(any(UserRequestDTO.class));
    }
}
