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

import com.sketchverse.task_manager_backend.dto.TaskRequestDTO;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.exception.InvalidTaskInputException;
import com.sketchverse.task_manager_backend.exception.TaskNotFoundException;
import com.sketchverse.task_manager_backend.model.TaskStatus;
import com.sketchverse.task_manager_backend.service.TaskService;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void getAllTasksReturnsTaskList() throws Exception {
        when(taskService.getAllTasks()).thenReturn(List.of(
                taskResponse(11L, "First task"),
                taskResponse(12L, "Second task")));

        mockMvc.perform(get("/api/tasks"))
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

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(taskService).getAllTasks();
    }

    @Test
    void getTaskByIdReturnsTask() throws Exception {
        when(taskService.getTaskById(11L)).thenReturn(taskResponse(11L, "A task"));

        mockMvc.perform(get("/api/tasks/{taskId}", 11L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.title").value("A task"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.userId").value(7));

        verify(taskService).getTaskById(11L);
    }

    @Test
    void getTaskByIdReturnsNotFoundErrorWhenTaskDoesNotExist() throws Exception {
        when(taskService.getTaskById(11L))
                .thenThrow(new TaskNotFoundException("Task not found with id: 11"));

        mockMvc.perform(get("/api/tasks/{taskId}", 11L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with id: 11"));

        verify(taskService).getTaskById(11L);
    }

    @Test
    void addTaskReturnsCreatedTaskAndPassesRequestToService() throws Exception {
        when(taskService.addTask(any(TaskRequestDTO.class)))
                .thenReturn(taskResponse(11L, "New task"));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "New task",
                                  "description": "Task description",
                                  "status": "PENDING",
                                  "userId": 7
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.title").value("New task"))
                .andExpect(jsonPath("$.userId").value(7));

        ArgumentCaptor<TaskRequestDTO> requestCaptor = ArgumentCaptor.forClass(TaskRequestDTO.class);
        verify(taskService).addTask(requestCaptor.capture());
        assertEquals("New task", requestCaptor.getValue().getTitle());
        assertEquals(7L, requestCaptor.getValue().getUserId());
    }

    @Test
    void addTaskRejectsBlankTitleAndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " ",
                                  "description": "Task description",
                                  "status": "PENDING",
                                  "userId": 7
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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "description": "Task description",
                                  "status": "PENDING",
                                  "userId": 7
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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "A task",
                                  "description": "%s",
                                  "status": "PENDING",
                                  "userId": 7
                                }
                                """.formatted(description)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.description").value("Description cannot be more than 1000 characters"));

        verifyNoInteractions(taskService);
    }

    @Test
    void addTaskWithMissingUserPropagatesUnmappedInvalidTaskInputException() throws Exception {
        when(taskService.addTask(any(TaskRequestDTO.class)))
                .thenThrow(new InvalidTaskInputException("User not found!"));

        ServletException exception = assertThrows(
                ServletException.class,
                () -> mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "A task",
                                  "description": "Task description",
                                  "status": "PENDING",
                                  "userId": 404
                                }
                                """)));

        assertInstanceOf(InvalidTaskInputException.class, exception.getCause());
        verify(taskService).addTask(any(TaskRequestDTO.class));
    }

    @Test
    void updateTaskReturnsUpdatedTask() throws Exception {
        when(taskService.updateTask(any(TaskRequestDTO.class), eq(11L)))
                .thenReturn(taskResponse(11L, "Updated task"));

        mockMvc.perform(put("/api/tasks/{taskId}", 11L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Updated task",
                                  "description": "Updated description",
                                  "status": "COMPLETED",
                                  "userId": 7
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.title").value("Updated task"))
                .andExpect(jsonPath("$.userId").value(7));

        verify(taskService).updateTask(any(TaskRequestDTO.class), eq(11L));
    }

    @Test
    void updateTaskReturnsNotFoundErrorWhenTaskDoesNotExist() throws Exception {
        when(taskService.updateTask(any(TaskRequestDTO.class), eq(11L)))
                .thenThrow(new TaskNotFoundException("No task with id: 11"));

        mockMvc.perform(put("/api/tasks/{taskId}", 11L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTaskRequest("Updated task", 7)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No task with id: 11"));

        verify(taskService).updateTask(any(TaskRequestDTO.class), eq(11L));
    }

    @Test
    void updateTaskWithOwnershipChangePropagatesUnmappedInvalidTaskInputException() throws Exception {
        when(taskService.updateTask(any(TaskRequestDTO.class), eq(11L)))
                .thenThrow(new InvalidTaskInputException("userId cannot be changed!"));

        ServletException exception = assertThrows(
                ServletException.class,
                () -> mockMvc.perform(put("/api/tasks/{taskId}", 11L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTaskRequest("Updated task", 8))));

        assertInstanceOf(InvalidTaskInputException.class, exception.getCause());
        verify(taskService).updateTask(any(TaskRequestDTO.class), eq(11L));
    }

    @Test
    void deleteTaskReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/tasks/{taskId}", 11L))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(taskService).deleteTask(11L);
    }

    @Test
    void deleteTaskReturnsNotFoundErrorWhenTaskDoesNotExist() throws Exception {
        doThrow(new TaskNotFoundException("Task not found with id: 11"))
                .when(taskService).deleteTask(11L);

        mockMvc.perform(delete("/api/tasks/{taskId}", 11L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with id: 11"));

        verify(taskService).deleteTask(11L);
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

    private static String validTaskRequest(String title, long userId) {
        return """
                {
                  "title": "%s",
                  "description": "Task description",
                  "status": "PENDING",
                  "userId": %d
                }
                """.formatted(title, userId);
    }
}
