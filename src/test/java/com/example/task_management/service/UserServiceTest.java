
package com.example.task_management.service;

import com.example.task_management.dto.UserRequestDTO;
import com.example.task_management.dto.UserResponseDTO;
import com.example.task_management.dto.UserUpdateRequestDTO;
import com.example.task_management.dto.PasswordChangeRequestDTO;
import com.example.task_management.exception.DuplicateResourceException;
import com.example.task_management.exception.ResourceConflictException;
import com.example.task_management.exception.ResourceNotFoundException;
import com.example.task_management.mapper.UserMapper;
import com.example.task_management.model.User;
import com.example.task_management.model.Role;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    // Uses the real mapper to test actual DTO conversion.
    @Spy
    private UserMapper userMapper = new UserMapper();

    @InjectMocks
    private UserService userService;

    private User createUser() {
        User user = new User("Harshini", "harshini@gmail.com");
        user.setId(1);
        return user;
    }

    private UserRequestDTO createRequest() {
        return new UserRequestDTO("Harshini", "harshini@gmail.com", "SecurePass123!");
    }

    private UserUpdateRequestDTO createUpdateRequest() {
        return new UserUpdateRequestDTO("Harshini", "harshini@gmail.com");
    }

    // 1. Create user successfully
    @Test
    void shouldCreateUser_whenEmailIsUnique() {

        when(passwordEncoder.encode("SecurePass123!")).thenReturn("hashed-password");
        when(userRepository.existsByEmailIgnoreCase("harshini@gmail.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(i -> {
                    User user = i.getArgument(0);
                    user.setId(1);
                    return user;
                });

        UserResponseDTO result = userService.addUser(createRequest());

        assertEquals(1, result.getId());
        assertEquals("Harshini", result.getName());
        assertEquals("harshini@gmail.com", result.getEmail());
    }

    // 2. Normalize email
    @Test
    void shouldNormalizeEmail_whenCreatingUser() {

        UserRequestDTO request =
                new UserRequestDTO(" Harshini ", " HARSHINI@GMAIL.COM ", "SecurePass123!");

        when(userRepository.existsByEmailIgnoreCase("harshini@gmail.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(i -> {
                    User user = i.getArgument(0);
                    user.setId(1);
                    return user;
                });

        UserResponseDTO result = userService.addUser(request);

        assertEquals("Harshini", result.getName());
        assertEquals("harshini@gmail.com", result.getEmail());
    }

    // 3. Duplicate email
    @Test
    void shouldThrowDuplicateException_whenEmailAlreadyExists() {

        when(userRepository.existsByEmailIgnoreCase("harshini@gmail.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.addUser(createRequest())
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // 4. Get all users
    @Test
    void shouldReturnAllUsers() {

        when(userRepository.findAll())
                .thenReturn(List.of(createUser()));

        assertEquals(1, userService.getAllUsers().size());
    }

    // 5. Get empty user list
    @Test
    void shouldReturnEmptyList_whenNoUsersExist() {

        when(userRepository.findAll()).thenReturn(List.of());

        assertTrue(userService.getAllUsers().isEmpty());
    }

    // 6. Get user by ID
    @Test
    void shouldReturnUser_whenIdExists() {

        when(userRepository.findById(1))
                .thenReturn(Optional.of(createUser()));

        UserResponseDTO result = userService.getUserById(1);

        assertEquals("Harshini", result.getName());
    }

    // 7. User not found
    @Test
    void shouldThrowNotFound_whenUserDoesNotExist() {

        when(userRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(1)
        );
    }

    // 8. Update user successfully
    @Test
    void shouldUpdateUser_whenUserExists() {

        User user = createUser();

        UserUpdateRequestDTO request =
                new UserUpdateRequestDTO("Pravalika", "pravalika@gmail.com");

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(userRepository.findByEmailIgnoreCase("pravalika@gmail.com"))
                .thenReturn(Optional.empty());

        when(userRepository.save(user)).thenReturn(user);

        UserResponseDTO result = userService.updateUser(1, request);

        assertEquals("Pravalika", result.getName());
        assertEquals("pravalika@gmail.com", result.getEmail());
    }

    // 9. Update user with same email
    @Test
    void shouldAllowSameEmail_whenUpdatingSameUser() {

        User user = createUser();

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(userRepository.findByEmailIgnoreCase("harshini@gmail.com"))
                .thenReturn(Optional.of(user));

        when(userRepository.save(user)).thenReturn(user);

        UserResponseDTO result =
                userService.updateUser(1, createUpdateRequest());

        assertEquals("harshini@gmail.com", result.getEmail());
    }

    // 10. Update with another user's email
    @Test
    void shouldThrowDuplicateException_whenUpdatingToAnotherUsersEmail() {

        User user = createUser();

        User anotherUser =
                new User("Other", "other@gmail.com");
        anotherUser.setId(2);

        UserUpdateRequestDTO request =
                new UserUpdateRequestDTO("Harshini", "other@gmail.com");

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(userRepository.findByEmailIgnoreCase("other@gmail.com"))
                .thenReturn(Optional.of(anotherUser));

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.updateUser(1, request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // 11. Update unknown user
    @Test
    void shouldThrowNotFound_whenUpdatingUnknownUser() {

        when(userRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateUser(1, createUpdateRequest())
        );
    }

    // 12. Delete user successfully
    @Test
    void shouldDeleteUser_whenNoTasksExist() {

        when(userRepository.findById(1))
                .thenReturn(Optional.of(createUser()));

        when(taskRepository.existsByUserId(1))
                .thenReturn(false);

        userService.deleteUser(1);

        verify(userRepository).deleteById(1);
    }

    @Test
    void shouldPreventDeletingLastAdministrator() {
        User administrator = createUser();
        administrator.setRole(Role.ADMIN);
        when(userRepository.findById(1)).thenReturn(Optional.of(administrator));
        when(userRepository.findByRoleForUpdate(Role.ADMIN)).thenReturn(List.of(administrator));

        assertThrows(ResourceConflictException.class, () -> userService.deleteUser(1));

        verify(userRepository, never()).deleteById(1);
        verifyNoInteractions(taskRepository);
    }

    @Test
    void shouldAllowDeletingAdministratorWhenAnotherAdminRemains() {
        User administrator = createUser();
        administrator.setRole(Role.ADMIN);
        User otherAdministrator = new User("Other Admin", "other-admin@example.test");
        otherAdministrator.setId(2);
        otherAdministrator.setRole(Role.ADMIN);
        when(userRepository.findById(1)).thenReturn(Optional.of(administrator));
        when(userRepository.findByRoleForUpdate(Role.ADMIN))
                .thenReturn(List.of(administrator, otherAdministrator));
        when(taskRepository.existsByUserId(1)).thenReturn(false);

        userService.deleteUser(1);

        verify(userRepository).deleteById(1);
    }

    // 13. Prevent deletion when tasks exist
    @Test
    void shouldThrowConflict_whenUserHasTasks() {

        when(userRepository.findById(1))
                .thenReturn(Optional.of(createUser()));

        when(taskRepository.existsByUserId(1))
                .thenReturn(true);

        assertThrows(
                ResourceConflictException.class,
                () -> userService.deleteUser(1)
        );

        verify(userRepository, never()).deleteById(1);
    }

    // 14. Delete unknown user
    @Test
    void shouldThrowNotFound_whenDeletingUnknownUser() {

        when(userRepository.findById(1))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteUser(1)
        );

        verify(userRepository, never()).deleteById(1);
    }

    @Test
    void adminPasswordChangeSetsHashAndBackfillsMissingRoleToUser() {
        User user = createUser();
        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("NewSecurePass123!")).thenReturn("new-hash");
        when(userRepository.save(user)).thenReturn(user);

        userService.changeUserPassword(1, new PasswordChangeRequestDTO("NewSecurePass123!"));

        assertEquals("new-hash", user.getPasswordHash());
        assertEquals(Role.USER, user.getRole());
        verify(userRepository).save(user);
    }

    @Test
    void adminPasswordChangePreservesExistingRole() {
        User user = createUser();
        user.setRole(Role.ADMIN);
        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("NewSecurePass123!")).thenReturn("new-hash");
        when(userRepository.save(user)).thenReturn(user);

        userService.changeUserPassword(1, new PasswordChangeRequestDTO("NewSecurePass123!"));

        assertEquals(Role.ADMIN, user.getRole());
        assertEquals("new-hash", user.getPasswordHash());
    }

    @Test
    void adminPasswordChangeRejectsUnknownUser() {
        when(userRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.changeUserPassword(1,
                        new PasswordChangeRequestDTO("NewSecurePass123!")));
    }
}
