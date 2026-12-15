package com.sketchverse.task_manager_backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.dto.UserRequestDTO;
import com.sketchverse.task_manager_backend.dto.UserResponseDTO;
import com.sketchverse.task_manager_backend.exception.UserAlreadyExistsException;
import com.sketchverse.task_manager_backend.exception.UserNotFoundException;
import com.sketchverse.task_manager_backend.model.TaskStatus;
import com.sketchverse.task_manager_backend.service.TaskService;
import com.sketchverse.task_manager_backend.service.UserService;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private TaskService taskService;

    @Test
    void addUserReturnsCreatedUser() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class)))
                .thenReturn(new UserResponseDTO(17L, "Ada", "ada@gmail.com"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "Ada",
                                  "email": "ada@gmail.com",
                                  "password": "test-password"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(17))
                .andExpect(jsonPath("$.username").value("Ada"));

        ArgumentCaptor<UserRequestDTO> requestCaptor = ArgumentCaptor.forClass(UserRequestDTO.class);
        verify(userService).createUser(requestCaptor.capture());
        assertEquals("Ada", requestCaptor.getValue().getUsername());
        assertEquals("ada@gmail.com", requestCaptor.getValue().getEmail());
    }

    @Test
    void addUserRejectsBlankUsernameAndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": " ",
                                  "email": "ada@gmail.com",
                                  "password": "test-password"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.username").value("User name cannot be empty"));

        verifyNoInteractions(userService);
    }

    @Test
    void addUserRejectsInvalidEmailFormatAndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "Ada",
                                  "email": "ada@example.com",
                                  "password": "test-password"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.email").value("Email must be a gmail account!"));

        verifyNoInteractions(userService);
    }

    @Test
    void addUserReturnsConflictWhenEmailAlreadyExists() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class)))
                .thenThrow(new UserAlreadyExistsException("User already exists!"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "Ada",
                                  "email": "ada@gmail.com",
                                  "password": "test-password"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("User already exists!"));

        verify(userService).createUser(any(UserRequestDTO.class));
    }

    @Test
    void getUserTasksReturnsTasksForUser() throws Exception {
        when(taskService.getTasksByUserId(17L)).thenReturn(List.of(
                taskResponse(31L, "First task"),
                taskResponse(32L, "Second task")));

        mockMvc.perform(get("/api/users/{userId}/tasks", 17L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(31))
                .andExpect(jsonPath("$[0].title").value("First task"))
                .andExpect(jsonPath("$[1].id").value(32))
                .andExpect(jsonPath("$[1].title").value("Second task"));

        verify(taskService).getTasksByUserId(17L);
    }

    @Test
    void getUserTasksReturnsNotFoundWhenUserDoesNotExist() throws Exception {
        when(taskService.getTasksByUserId(17L))
                .thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/users/{userId}/tasks", 17L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("User not found!"));

        verify(taskService).getTasksByUserId(17L);
    }

    @Test
    void getUserTasksReturnsEmptyArrayWhenUserHasNoTasks() throws Exception {
        when(taskService.getTasksByUserId(17L)).thenReturn(List.of());

        mockMvc.perform(get("/api/users/{userId}/tasks", 17L))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(taskService).getTasksByUserId(17L);
    }

    private static TaskResponseDTO taskResponse(Long id, String title) {
        return new TaskResponseDTO(
                id,
                title,
                "Task description",
                TaskStatus.PENDING,
                null,
                null,
                17L);
    }
}
