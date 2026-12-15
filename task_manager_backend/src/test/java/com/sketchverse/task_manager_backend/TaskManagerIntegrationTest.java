package com.sketchverse.task_manager_backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.sketchverse.task_manager_backend.model.Task;
import com.sketchverse.task_manager_backend.model.TaskStatus;
import com.sketchverse.task_manager_backend.repository.TaskRepo;
import com.sketchverse.task_manager_backend.repository.UserRepo;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:taskmanager-integration;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class TaskManagerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepo taskRepo;

    @Autowired
    private UserRepo userRepo;

    @BeforeEach
    void clearDatabase() {
        taskRepo.deleteAll();
        userRepo.deleteAll();
    }

    @Test
    void userTaskWorkflowPersistsChangesAcrossHttpRequests() throws Exception {
        MvcResult userCreation = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "Ada",
                                  "email": "ada@gmail.com",
                                  "password": "test-password"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Ada"))
                .andReturn();

        JsonNode userResponse = objectMapper.readTree(userCreation.getResponse().getContentAsString());
        long userId = userResponse.get("userId").asLong();
        assertNotNull(userRepo.findById(userId).orElse(null));

        MvcResult taskCreation = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Plan launch",
                                  "description": "Prepare the release",
                                  "status": "IN_PROGRESS",
                                  "userId": %d
                                }
                                """.formatted(userId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Plan launch"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.userId").value(userId))
                .andReturn();

        JsonNode taskResponse = objectMapper.readTree(taskCreation.getResponse().getContentAsString());
        long taskId = taskResponse.get("id").asLong();
        Task createdTask = taskRepo.findById(taskId).orElseThrow();
        assertEquals(userId, createdTask.getUser().getUserId());

        mockMvc.perform(get("/api/users/{userId}/tasks", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(taskId))
                .andExpect(jsonPath("$[0].title").value("Plan launch"));

        mockMvc.perform(put("/api/tasks/{taskId}", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Launch complete",
                                  "description": "Release is ready",
                                  "status": "COMPLETED",
                                  "userId": %d
                                }
                                """.formatted(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Launch complete"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        Task updatedTask = taskRepo.findById(taskId).orElseThrow();
        assertEquals("Launch complete", updatedTask.getTitle());
        assertEquals(TaskStatus.COMPLETED, updatedTask.getStatus());
        assertEquals(userId, updatedTask.getUser().getUserId());

        mockMvc.perform(delete("/api/tasks/{taskId}", taskId))
                .andExpect(status().isNoContent());

        assertFalse(taskRepo.findById(taskId).isPresent());
        mockMvc.perform(get("/api/users/{userId}/tasks", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void retrievingTasksForUnknownUserReturnsNotFoundErrorResponse() throws Exception {
        mockMvc.perform(get("/api/users/{userId}/tasks", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("User not found!"));
    }
}
