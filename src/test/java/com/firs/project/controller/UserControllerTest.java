package com.firs.project.controller;

import com.firs.project.model.User;
import com.firs.project.repository.UserRepository;
import com.firs.project.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import com.firs.project.config.SecurityConfig;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private UserRepository userRepository;

    @Test
    void registerReturnsSavedUser() throws Exception {
        User saved = new User();
        saved.setName("Test User");
        saved.setEmail("new@test.com");
        saved.setRole("customer");
        when(userService.registerUser(any(User.class))).thenReturn(saved);

        mockMvc.perform(post("/api/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Test User\",\"email\":\"new@test.com\",\"password\":\"test123\",\"role\":\"customer\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@test.com"));
    }

    @Test
    void registerReturnsBadRequestWhenServiceRejectsUser() throws Exception {
        when(userService.registerUser(any(User.class)))
                .thenThrow(new RuntimeException("Email already registered"));

        mockMvc.perform(post("/api/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Test User\",\"email\":\"used@test.com\",\"password\":\"test123\",\"role\":\"customer\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllUsersReturnsUserList() throws Exception {
        User user = new User();
        user.setEmail("customer@test.com");
        when(userRepository.findAll()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/users")
                        .with(user("admin@firs.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("customer@test.com"));
    }
}
