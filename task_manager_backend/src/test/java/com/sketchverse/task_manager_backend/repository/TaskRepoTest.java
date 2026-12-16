package com.sketchverse.task_manager_backend.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.sketchverse.task_manager_backend.model.Task;
import com.sketchverse.task_manager_backend.model.TaskStatus;
import com.sketchverse.task_manager_backend.model.User;

@DataJpaTest
class TaskRepoTest {

    @Autowired
    private TaskRepo taskRepo;

    @Autowired
    private UserRepo userRepo;

    @Test
    void findByUser_UserIdReturnsOnlyTasksForRequestedUser() {
        User requestedUser = userRepo.saveAndFlush(user("Ada", "ada@gmail.com"));
        User otherUser = userRepo.saveAndFlush(user("Grace", "grace@gmail.com"));
        saveTask(requestedUser, "First task", TaskStatus.PENDING);
        saveTask(requestedUser, "Second task", TaskStatus.IN_PROGRESS);
        saveTask(otherUser, "Other user's task", TaskStatus.COMPLETED);

        var tasks = taskRepo.findByUser_UserId(requestedUser.getUserId());

        assertEquals(2, tasks.size());
        assertTrue(tasks.stream().allMatch(task ->
                task.getUser().getUserId().equals(requestedUser.getUserId())));
        assertEquals(
                Set.of("First task", "Second task"),
                tasks.stream().map(Task::getTitle).collect(Collectors.toSet()));
    }

    @Test
    void findByUser_UserIdReturnsEmptyWhenNoTasksMatch() {
        User userWithNoTasks = userRepo.saveAndFlush(user("Ada", "ada@gmail.com"));
        User otherUser = userRepo.saveAndFlush(user("Grace", "grace@gmail.com"));
        saveTask(otherUser, "Other user's task", TaskStatus.PENDING);

        assertTrue(taskRepo.findByUser_UserId(userWithNoTasks.getUserId()).isEmpty());
    }

    @Test
    void saveAndFindByIdPersistsTaskFieldsStatusAndUserAssociation() {
        User owner = userRepo.saveAndFlush(user("Ada", "ada@gmail.com"));
        Task task = saveTask(owner, "Persisted task", TaskStatus.IN_PROGRESS);

        Task persistedTask = taskRepo.findById(task.getId()).orElseThrow();

        assertNotNull(persistedTask.getId());
        assertEquals("Persisted task", persistedTask.getTitle());
        assertEquals("Description", persistedTask.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, persistedTask.getStatus());
        assertEquals(owner.getUserId(), persistedTask.getUser().getUserId());
        assertNotNull(persistedTask.getCreatedAt());
        assertNotNull(persistedTask.getUpdatedAt());
    }

    @Test
    void findAllReturnsMultiplePersistedTasks() {
        User owner = userRepo.saveAndFlush(user("Ada", "ada@gmail.com"));
        saveTask(owner, "First task", TaskStatus.PENDING);
        saveTask(owner, "Second task", TaskStatus.COMPLETED);

        var tasks = taskRepo.findAll();

        assertEquals(2, tasks.size());
        assertEquals(
                Set.of("First task", "Second task"),
                tasks.stream().map(Task::getTitle).collect(Collectors.toSet()));
    }

    @Test
    void deleteByIdRemovesTask() {
        User owner = userRepo.saveAndFlush(user("Ada", "ada@gmail.com"));
        Task task = saveTask(owner, "Task to delete", TaskStatus.PENDING);

        taskRepo.deleteById(task.getId());
        taskRepo.flush();

        assertFalse(taskRepo.findById(task.getId()).isPresent());
    }

    private Task saveTask(User owner, String title, TaskStatus status) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription("Description");
        task.setStatus(status);
        task.setUser(owner);
        return taskRepo.saveAndFlush(task);
    }

    private static User user(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword("hashed-password");
        return user;
    }
}
