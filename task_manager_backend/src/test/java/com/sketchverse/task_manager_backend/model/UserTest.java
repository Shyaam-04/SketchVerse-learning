package com.sketchverse.task_manager_backend.model;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void noArgumentConstructorInitializesEmptyTasksList() {
        User user = new User();

        assertNotNull(user.getTasks());
        assertTrue(user.getTasks().isEmpty());
    }
}
