package com.sketchverse.task_manager_backend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TaskTest {

    @Test
    void noArgumentConstructorSetsPendingStatusByDefault() {
        Task task = new Task();

        assertEquals(TaskStatus.PENDING, task.getStatus());
    }
}
