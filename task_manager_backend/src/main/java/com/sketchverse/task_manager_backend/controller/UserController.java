package com.sketchverse.task_manager_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.service.UserService;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    UserService service;
    
    @PostMapping("/users")
    public ResponseEntity<User> addUser(@RequestBody User user)
    {
        User createdUser = service.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }
}
