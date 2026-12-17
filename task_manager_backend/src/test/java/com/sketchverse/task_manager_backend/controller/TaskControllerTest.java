package com.sketchverse.task_manager_backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import jakarta.servlet.ServletException;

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
import com.sketchverse.task_manager_backend.dto.TaskRequestDTO;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.exception.InvalidTaskInputException;
import com.sketchverse.task_manager_backend.exception.TaskNotFoundException;
import com.sketchverse.task_manager_backend.model.Role;
import com.sketchverse.task_manager_backend.model.TaskStatus;
import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.model.UserPrincipal;
import com.sketchverse.task_manager_backend.service.JWTService;
import com.sketchverse.task_manager_backend.service.MyUserDetailsService;
import com.sketchverse.task_manager_backend.service.TaskService;

//SecurityConfig is imported so the real security rules (permitAll, hasRole, authenticated) are applied in these tests
@WebMvcTest(TaskController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class TaskControllerTest {

    //logged-in users used in the tests: a normal USER with id 7 and an ADMIN with id 1
    private static final UserPrincipal NORMAL_USER = principal(7L, "Ada", Role.USER);
    private static final UserPrincipal ADMIN = principal(1L, "Admin", Role.ADMIN);

    @Autowired
    private MockMvc mockMvc;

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

    // ---------- GET /api/tasks (ADMIN only) ----------

    @Test
    void getAllTasksReturnsTaskListForAdmin() throws Exception {
        when(taskService.getAllTasks()).thenReturn(List.of(
                taskResponse(11L, "First task"),
                taskResponse(12L, "Second task")));

        mockMvc.perform(get("/api/tasks").with(user(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(11))
                .andExpect(jsonPath("$[0].title").value("First task"))
                .andExpect(jsonPath("$[1].id").value(12))
                .andExpect(jsonPath("$[1].title").value("Second task"));

        verify(taskService).getAllTasks();
    }

    @Test
    void getAllTasksReturnsEmptyArrayWhenNoTasksExist() throws Exception {
        when(taskService.getAllTasks()).thenReturn(List.of());

        mockMvc.perform(get("/api/tasks").with(user(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(taskService).getAllTasks();
    }

    @Test
    void getAllTasksIsForbiddenForNormalUser() throws Exception {
        mockMvc.perform(get("/api/tasks").with(user(NORMAL_USER)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(taskService);
    }

    @Test
    void requestWithoutLoginIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/tasks/{taskId}", 11L))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(taskService);
    }

    // ---------- GET /api/tasks/{taskId} ----------

    @Test
    void getTaskByIdPassesLoggedInUserIdToService() throws Exception {
        when(taskService.getTaskById(11L, 7L)).thenReturn(taskResponse(11L, "A task"));

        mockMvc.perform(get("/api/tasks/{taskId}", 11L).with(user(NORMAL_USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.title").value("A task"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.userId").value(7));

        verify(taskService).getTaskById(11L, 7L);
    }

    @Test
    void getTaskByIdReturnsNotFoundWhenTaskMissingOrNotOwned() throws Exception {
        when(taskService.getTaskById(11L, 7L))
                .thenThrow(new TaskNotFoundException("Task not found with id: 11"));

        mockMvc.perform(get("/api/tasks/{taskId}", 11L).with(user(NORMAL_USER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with id: 11"));

        verify(taskService).getTaskById(11L, 7L);
    }

    // ---------- POST /api/tasks ----------

    @Test
    void addTaskUsesLoggedInUserIdAndIgnoresUserIdInBody() throws Exception {
        when(taskService.addTask(any(TaskRequestDTO.class), eq(7L)))
                .thenReturn(taskResponse(11L, "New task"));

        //"userId": 99 is sent on purpose: the owner must still come from the logged-in user (7)
        mockMvc.perform(post("/api/tasks")
                        .with(user(NORMAL_USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "New task",
                                  "description": "Task description",
                                  "status": "PENDING",
                                  "userId": 99
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.title").value("New task"))
                .andExpect(jsonPath("$.userId").value(7));

        ArgumentCaptor<TaskRequestDTO> requestCaptor = ArgumentCaptor.forClass(TaskRequestDTO.class);
        verify(taskService).addTask(requestCaptor.capture(), eq(7L));
        assertEquals("New task", requestCaptor.getValue().getTitle());
    }

    @Test
    void addTaskRejectsBlankTitleAndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .with(user(NORMAL_USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " ",
                                  "description": "Task description",
                                  "status": "PENDING"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Title cannot be empty"));

        verifyNoInteractions(taskService);
    }

    @Test
    void addTaskRejectsTitleLongerThanAllowedAndDoesNotCallService() throws Exception {
        String title = "T".repeat(151);

        mockMvc.perform(post("/api/tasks")
                        .with(user(NORMAL_USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "description": "Task description",
                                  "status": "PENDING"
                                }
                                """.formatted(title)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Title should be less than 150 characters"));

        verifyNoInteractions(taskService);
    }

    @Test
    void addTaskRejectsDescriptionLongerThanAllowedAndDoesNotCallService() throws Exception {
        String description = "D".repeat(1001);

        mockMvc.perform(post("/api/tasks")
                        .with(user(NORMAL_USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "A task",
                                  "description": "%s",
                                  "status": "PENDING"
                                }
                                """.formatted(description)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.description").value("Description cannot be more than 1000 characters"));

        verifyNoInteractions(taskService);
    }

    @Test
    void addTaskWithMissingUserPropagatesUnmappedInvalidTaskInputException() throws Exception {
        when(taskService.addTask(any(TaskRequestDTO.class), eq(7L)))
                .thenThrow(new InvalidTaskInputException("User not found!"));

        ServletException exception = assertThrows(
                ServletException.class,
                () -> mockMvc.perform(post("/api/tasks")
                        .with(user(NORMAL_USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTaskRequest("A task"))));

        assertInstanceOf(InvalidTaskInputException.class, exception.getCause());
        verify(taskService).addTask(any(TaskRequestDTO.class), eq(7L));
    }

    // ---------- PUT /api/tasks/{taskId} ----------

    @Test
    void updateTaskPassesLoggedInUserIdToService() throws Exception {
        when(taskService.updateTask(any(TaskRequestDTO.class), eq(11L), eq(7L)))
                .thenReturn(taskResponse(11L, "Updated task"));

        mockMvc.perform(put("/api/tasks/{taskId}", 11L)
                        .with(user(NORMAL_USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTaskRequest("Updated task")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.title").value("Updated task"))
                .andExpect(jsonPath("$.userId").value(7));

        verify(taskService).updateTask(any(TaskRequestDTO.class), eq(11L), eq(7L));
    }

    @Test
    void updateTaskReturnsNotFoundWhenTaskMissingOrNotOwned() throws Exception {
        when(taskService.updateTask(any(TaskRequestDTO.class), eq(11L), eq(7L)))
                .thenThrow(new TaskNotFoundException("Task not found with id: 11"));

        mockMvc.perform(put("/api/tasks/{taskId}", 11L)
                        .with(user(NORMAL_USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTaskRequest("Updated task")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with id: 11"));

        verify(taskService).updateTask(any(TaskRequestDTO.class), eq(11L), eq(7L));
    }

    // ---------- DELETE /api/tasks/{taskId} ----------

    @Test
    void deleteTaskReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/tasks/{taskId}", 11L).with(user(NORMAL_USER)))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(taskService).deleteTask(11L, 7L);
    }

    @Test
    void deleteTaskReturnsNotFoundWhenTaskMissingOrNotOwned() throws Exception {
        doThrow(new TaskNotFoundException("Task not found with id: 11"))
                .when(taskService).deleteTask(11L, 7L);

        mockMvc.perform(delete("/api/tasks/{taskId}", 11L).with(user(NORMAL_USER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with id: 11"));

        verify(taskService).deleteTask(11L, 7L);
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
                TaskStatus.IN_PROGRESS,
                null,
                null,
                7L);
    }

    private static String validTaskRequest(String title) {
        return """
                {
                  "title": "%s",
                  "description": "Task description",
                  "status": "PENDING"
                }
                """.formatted(title);
    }
}
