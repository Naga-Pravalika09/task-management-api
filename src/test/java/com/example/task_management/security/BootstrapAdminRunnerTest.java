package com.example.task_management.security;

import com.example.task_management.model.Role;
import com.example.task_management.model.User;
import com.example.task_management.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BootstrapAdminRunnerTest {
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @Test
    void noConfigurationDoesNothing() {
        runner("", "", "").run(new DefaultApplicationArguments(new String[0]));
        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void partialConfigurationFailsClosed() {
        assertThrows(IllegalStateException.class,
                () -> runner("Admin", "", "secret").run(new DefaultApplicationArguments(new String[0])));
        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void emailAloneIsNotPartialConfigurationAccepted() {
        assertThrows(IllegalStateException.class,
                () -> runner("", "admin@example.test", "").run(new DefaultApplicationArguments(new String[0])));
    }

    @Test
    void passwordAloneIsNotPartialConfigurationAccepted() {
        assertThrows(IllegalStateException.class,
                () -> runner("", "", "secret").run(new DefaultApplicationArguments(new String[0])));
    }

    @Test
    void missingPasswordFailsWhenNameAndEmailArePresent() {
        assertThrows(IllegalStateException.class,
                () -> runner("Admin", "admin@example.test", "").run(new DefaultApplicationArguments(new String[0])));
    }

    @Test
    void existingAccountIsNotResetOrPromoted() {
        User legacy = new User("Legacy", "admin@example.test");
        when(userRepository.findByEmailIgnoreCase("admin@example.test")).thenReturn(Optional.of(legacy));
        runner("Admin", "ADMIN@example.test", "secret").run(new DefaultApplicationArguments(new String[0]));
        assertNull(legacy.getPasswordHash());
        assertNull(legacy.getRole());
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void createsHashedAdminWhenEmailIsNew() {
        when(userRepository.findByEmailIgnoreCase("admin@example.test")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret-password")).thenReturn("encoded-value");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        runner(" Admin ", "ADMIN@example.test", "secret-password")
                .run(new DefaultApplicationArguments(new String[0]));
        var captor = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(captor.capture());
        assertEquals("Admin", captor.getValue().getName());
        assertEquals("admin@example.test", captor.getValue().getEmail());
        assertEquals("encoded-value", captor.getValue().getPasswordHash());
        assertEquals(Role.ADMIN, captor.getValue().getRole());
    }

    @Test
    void concurrentDuplicateIsAcceptedWhenAccountNowExists() {
        when(userRepository.findByEmailIgnoreCase("admin@example.test"))
                .thenReturn(Optional.empty(), Optional.of(new User("Admin", "admin@example.test")));
        when(passwordEncoder.encode("secret-password")).thenReturn("encoded-value");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"));
        assertDoesNotThrow(() -> runner("Admin", "admin@example.test", "secret-password")
                .run(new DefaultApplicationArguments(new String[0])));
    }

    @Test
    void concurrentDuplicateWithoutPersistedAccountIsRethrown() {
        when(userRepository.findByEmailIgnoreCase("admin@example.test"))
                .thenReturn(Optional.empty(), Optional.empty());
        when(passwordEncoder.encode("secret-password")).thenReturn("encoded-value");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"));
        assertThrows(DataIntegrityViolationException.class,
                () -> runner("Admin", "admin@example.test", "secret-password")
                        .run(new DefaultApplicationArguments(new String[0])));
    }

    private BootstrapAdminRunner runner(String name, String email, String password) {
        return new BootstrapAdminRunner(userRepository, passwordEncoder, name, email, password);
    }
}
