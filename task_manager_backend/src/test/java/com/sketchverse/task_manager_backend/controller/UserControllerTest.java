package com.sketchverse.task_manager_backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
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

import com.sketchverse.task_manager_backend.config.OAuth2LoginSuccessHandler;
import com.sketchverse.task_manager_backend.config.SecurityConfig;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.dto.UserRequestDTO;
import com.sketchverse.task_manager_backend.dto.UserResponseDTO;
import com.sketchverse.task_manager_backend.exception.UserAlreadyExistsException;
import com.sketchverse.task_manager_backend.exception.UserNotFoundException;
import com.sketchverse.task_manager_backend.model.Role;
import com.sketchverse.task_manager_backend.model.TaskStatus;
import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.model.UserPrincipal;
import com.sketchverse.task_manager_backend.service.JWTService;
import com.sketchverse.task_manager_backend.service.MyUserDetailsService;
import com.sketchverse.task_manager_backend.service.TaskService;
import com.sketchverse.task_manager_backend.service.UserService;

//SecurityConfig is imported so the real security rules (permitAll, hasRole, authenticated) are applied in these tests
@WebMvcTest(UserController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class UserControllerTest {

    //logged-in users used in the tests: a normal USER with id 17 and an ADMIN with id 1
    private static final UserPrincipal NORMAL_USER = principal(17L, "Ada", Role.USER);
    private static final UserPrincipal ADMIN = principal(1L, "Admin", Role.ADMIN);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private TaskService taskService;

    //needed by JwtFilter, which is part of the security filter chain
    @MockitoBean
    private JWTService jwtService;

    @MockitoBean
    private MyUserDetailsService myUserDetailsService;

    //needed by SecurityConfig for "Login with Google"
    @MockitoBean
    private OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    // ---------- POST /api/register (open to everyone) ----------

    @Test
    void registerReturnsCreatedUserWithoutLogin() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class)))
                .thenReturn(new UserResponseDTO(17L, "Ada", "ada@gmail.com"));

        mockMvc.perform(post("/api/register")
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
                .andExpect(jsonPath("$.username").value("Ada"))
                .andExpect(jsonPath("$.password").doesNotExist());

        ArgumentCaptor<UserRequestDTO> requestCaptor = ArgumentCaptor.forClass(UserRequestDTO.class);
        verify(userService).createUser(requestCaptor.capture());
        assertEquals("Ada", requestCaptor.getValue().getUsername());
        assertEquals("ada@gmail.com", requestCaptor.getValue().getEmail());
    }

    @Test
    void registerRejectsBlankUsernameAndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/register")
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
    void registerRejectsInvalidEmailFormatAndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/register")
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
    void registerReturnsConflictWhenEmailAlreadyExists() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class)))
                .thenThrow(new UserAlreadyExistsException("User already exists!"));

        mockMvc.perform(post("/api/register")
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

    // ---------- POST /api/login (open to everyone) ----------

    @Test
    void loginReturnsTokenFromServiceWithoutLogin() throws Exception {
        when(userService.verify(any(UserRequestDTO.class))).thenReturn("jwt-token");

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "Ada",
                                  "password": "test-password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("jwt-token"));

        verify(userService).verify(any(UserRequestDTO.class));
    }

    // ---------- GET /api/users (ADMIN only) ----------

    @Test
    void getAllUsersReturnsUsersForAdmin() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(
                new UserResponseDTO(1L, "Admin", "admin@gmail.com"),
                new UserResponseDTO(17L, "Ada", "ada@gmail.com")));

        mockMvc.perform(get("/api/users").with(user(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(userService).getAllUsers();
    }

    @Test
    void getAllUsersIsForbiddenForNormalUser() throws Exception {
        mockMvc.perform(get("/api/users").with(user(NORMAL_USER)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void getAllUsersIsUnauthorizedWithoutLogin() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    // ---------- GET /api/users/me/tasks ----------

    @Test
    void getMyTasksReturnsTasksOfLoggedInUser() throws Exception {
        when(taskService.getTasksByUserId(17L)).thenReturn(List.of(
                taskResponse(31L, "First task"),
                taskResponse(32L, "Second task")));

        mockMvc.perform(get("/api/users/me/tasks").with(user(NORMAL_USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(31))
                .andExpect(jsonPath("$[0].title").value("First task"))
                .andExpect(jsonPath("$[1].id").value(32))
                .andExpect(jsonPath("$[1].title").value("Second task"));

        verify(taskService).getTasksByUserId(17L);
    }

    @Test
    void getMyTasksReturnsEmptyArrayWhenUserHasNoTasks() throws Exception {
        when(taskService.getTasksByUserId(17L)).thenReturn(List.of());

        mockMvc.perform(get("/api/users/me/tasks").with(user(NORMAL_USER)))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(taskService).getTasksByUserId(17L);
    }

    @Test
    void getMyTasksReturnsNotFoundWhenUserNoLongerExists() throws Exception {
        when(taskService.getTasksByUserId(17L))
                .thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/users/me/tasks").with(user(NORMAL_USER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("User not found!"));

        verify(taskService).getTasksByUserId(17L);
    }

    @Test
    void getMyTasksIsUnauthorizedWithoutLogin() throws Exception {
        mockMvc.perform(get("/api/users/me/tasks"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(taskService);
    }

    private static UserPrincipal principal(Long userId, String username, Role role) {
        User user = new User();
        user.setUserId(userId);
        user.setUsername(username);
        user.setPassword("hashed-password");
        user.setRole(role);
        return new UserPrincipal(user);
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
