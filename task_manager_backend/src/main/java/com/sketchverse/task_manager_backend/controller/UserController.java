package com.sketchverse.task_manager_backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.service.TaskService;
import com.sketchverse.task_manager_backend.service.UserService;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService service;
    private final TaskService taskService;

    public UserController(UserService service, TaskService taskService)
    {
        this.service = service;
        this.taskService = taskService;
    }
    
    @PostMapping("/users")
    public ResponseEntity<User> addUser(@RequestBody User user)
    {
        User createdUser = service.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    //to get tasks that the current user has
    @GetMapping("/users/{userId}/tasks")
    public ResponseEntity<List<TaskResponseDTO>> getUserTasksById(@PathVariable Long userId)
    {
        List<TaskResponseDTO> taskList = taskService.getTasksByUserId(userId);
        return ResponseEntity.status(HttpStatus.OK).body(taskList);
        
    }
}
