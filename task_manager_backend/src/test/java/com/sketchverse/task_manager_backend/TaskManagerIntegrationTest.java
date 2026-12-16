package com.sketchverse.task_manager_backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

import com.sketchverse.task_manager_backend.model.Role;
import com.sketchverse.task_manager_backend.model.Task;
import com.sketchverse.task_manager_backend.model.TaskStatus;
import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.repository.TaskRepo;
import com.sketchverse.task_manager_backend.repository.UserRepo;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

//runs the whole application (real security, JWT, services and an in-memory H2 database)
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:taskmanager-integration;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class TaskManagerIntegrationTest {

    private static final String PASSWORD = "test-password";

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
    void ownerCanCreateReadUpdateAndDeleteOwnTask() throws Exception {
        long adaId = register("Ada", "ada@gmail.com");
        long graceId = register("Grace", "grace@gmail.com");
        String adaToken = login("Ada");

        //owner comes from the token: the "userId" of Grace in the body is ignored
        MvcResult taskCreation = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + adaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Plan launch",
                                  "description": "Prepare the release",
                                  "status": "IN_PROGRESS",
                                  "userId": %d
                                }
                                """.formatted(graceId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Plan launch"))
                .andExpect(jsonPath("$.userId").value(adaId))
                .andReturn();

        long taskId = readJson(taskCreation).get("id").asLong();
        assertEquals(adaId, taskRepo.findById(taskId).orElseThrow().getUser().getUserId());

        mockMvc.perform(get("/api/users/me/tasks").header("Authorization", "Bearer " + adaToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(taskId));

        mockMvc.perform(get("/api/tasks/{taskId}", taskId).header("Authorization", "Bearer " + adaToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Plan launch"));

        mockMvc.perform(put("/api/tasks/{taskId}", taskId)
                        .header("Authorization", "Bearer " + adaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskBody("Launch complete", "COMPLETED")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Launch complete"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        Task updatedTask = taskRepo.findById(taskId).orElseThrow();
        assertEquals("Launch complete", updatedTask.getTitle());
        assertEquals(TaskStatus.COMPLETED, updatedTask.getStatus());

        mockMvc.perform(delete("/api/tasks/{taskId}", taskId).header("Authorization", "Bearer " + adaToken))
                .andExpect(status().isNoContent());

        assertFalse(taskRepo.findById(taskId).isPresent());
        mockMvc.perform(get("/api/users/me/tasks").header("Authorization", "Bearer " + adaToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void otherUserCannotReadUpdateOrDeleteSomeoneElsesTask() throws Exception {
        register("Ada", "ada@gmail.com");
        register("Grace", "grace@gmail.com");
        String adaToken = login("Ada");
        String graceToken = login("Grace");

        MvcResult taskCreation = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + adaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskBody("Ada's task", "PENDING")))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = readJson(taskCreation).get("id").asLong();

        mockMvc.perform(get("/api/tasks/{taskId}", taskId).header("Authorization", "Bearer " + graceToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found with id: " + taskId));

        mockMvc.perform(put("/api/tasks/{taskId}", taskId)
                        .header("Authorization", "Bearer " + graceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskBody("Hacked", "COMPLETED")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/tasks/{taskId}", taskId).header("Authorization", "Bearer " + graceToken))
                .andExpect(status().isNotFound());

        //Ada's task must be untouched
        Task task = taskRepo.findById(taskId).orElseThrow();
        assertEquals("Ada's task", task.getTitle());

        mockMvc.perform(get("/api/users/me/tasks").header("Authorization", "Bearer " + graceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void adminOnlyEndpointsAreForbiddenForUsersAndAllowedForAdmins() throws Exception {
        register("Ada", "ada@gmail.com");
        register("Boss", "boss@gmail.com");
        User boss = userRepo.findByUsername("Boss");
        boss.setRole(Role.ADMIN);
        userRepo.save(boss);

        String userToken = login("Ada");
        String adminToken = login("Boss");

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void requestsWithoutTokenAreUnauthorized() throws Exception {
        mockMvc.perform(get("/api/users/me/tasks"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/tasks/{taskId}", 1L))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void newUsersAreRegisteredWithUserRoleAndHashedPassword() throws Exception {
        register("Ada", "ada@gmail.com");

        User ada = userRepo.findByUsername("Ada");
        assertEquals(Role.USER, ada.getRole());
        assertTrue(ada.getPassword().startsWith("$2"), "password should be stored as a BCrypt hash");
    }

    private long register(String username, String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "email": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, email, PASSWORD)))
                .andExpect(status().isCreated())
                .andReturn();
        return readJson(result).get("userId").asLong();
    }

    private String login(String username) throws Exception {
        return mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private JsonNode readJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private static String taskBody(String title, String status) {
        return """
                {
                  "title": "%s",
                  "description": "Task description",
                  "status": "%s"
                }
                """.formatted(title, status);
    }
}
