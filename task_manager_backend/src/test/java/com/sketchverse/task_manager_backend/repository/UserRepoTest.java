package com.sketchverse.task_manager_backend.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import com.sketchverse.task_manager_backend.model.User;

@DataJpaTest
class UserRepoTest {

    @Autowired
    private UserRepo userRepo;

    @Test
    void findByEmailReturnsMatchingUser() {
        User user = userRepo.saveAndFlush(user("Ada", "ada@gmail.com"));

        User foundUser = userRepo.findByEmail("ada@gmail.com").orElseThrow();

        assertEquals(user.getUserId(), foundUser.getUserId());
        assertEquals("Ada", foundUser.getUsername());
        assertEquals("ada@gmail.com", foundUser.getEmail());
    }

    @Test
    void findByEmailReturnsEmptyWhenEmailDoesNotExist() {
        assertTrue(userRepo.findByEmail("missing@gmail.com").isEmpty());
    }

    @Test
    void savePersistsUserFieldsAndGeneratesId() {
        User savedUser = userRepo.saveAndFlush(user("Ada", "ada@gmail.com"));

        assertNotNull(savedUser.getUserId());

        User persistedUser = userRepo.findById(savedUser.getUserId()).orElseThrow();
        assertEquals("Ada", persistedUser.getUsername());
        assertEquals("ada@gmail.com", persistedUser.getEmail());
    }

    @Test
    void duplicateEmailViolatesUniqueConstraint() {
        userRepo.saveAndFlush(user("Ada", "ada@gmail.com"));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepo.saveAndFlush(user("Grace", "ada@gmail.com")));
    }

    private static User user(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword("hashed-password");
        return user;
    }
}
