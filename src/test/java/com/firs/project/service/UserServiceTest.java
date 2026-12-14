package com.firs.project.service;

import com.firs.project.model.User;
import com.firs.project.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUserSavesNewEmail() {
        User user = new User();
        user.setName("Test User");
        user.setEmail("new@test.com");
        user.setPassword("test123");
        when(userRepository.findByEmail("new@test.com")).thenReturn(Optional.empty());
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.registerUser(user);

        assertSame(user, result);
        assertTrue(user.getPassword().startsWith("$2"));
        assertNotEquals("test123", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void registerUserRejectsDuplicateEmail() {
        User existing = new User();
        existing.setEmail("used@test.com");
        User request = new User();
        request.setEmail("used@test.com");
        when(userRepository.findByEmail("used@test.com")).thenReturn(Optional.of(existing));

        RuntimeException exception = assertThrows(
                RuntimeException.class, () -> userService.registerUser(request));

        assertEquals("Email already registered", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerUserCannotSelfAssignAdminRole() {
        User user = new User();
        user.setName("Escalation Attempt");
        user.setEmail("attacker@test.com");
        user.setPassword("test123");
        user.setRole("admin");
        when(userRepository.findByEmail("attacker@test.com")).thenReturn(Optional.empty());
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.registerUser(user);

        assertEquals("customer", result.getRole());
        verify(userRepository).save(user);
    }
}
