package com.sketchverse.task_manager_backend.controller;

import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.dto.UserRequestDTO;
import com.sketchverse.task_manager_backend.dto.UserResponseDTO;
import com.sketchverse.task_manager_backend.model.UserPrincipal;
import com.sketchverse.task_manager_backend.service.TaskService;
import com.sketchverse.task_manager_backend.service.UserService;

import jakarta.validation.Valid;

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
    
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> addUser(@RequestBody @Valid UserRequestDTO userRequest)
    {
        UserResponseDTO createdUser = service.createUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PostMapping("/login")
    public String login(@RequestBody UserRequestDTO userRequest)
    {
        return service.verify(userRequest);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDTO>> getAllUsers()
    {
        List<UserResponseDTO> users = service.getAllUsers();
        return ResponseEntity.ok(users);
    }

    //to get tasks that the current user has
    @GetMapping("/users/me/tasks")
    public ResponseEntity<List<TaskResponseDTO>> getMyTasks(@AuthenticationPrincipal UserPrincipal userPrincipal)
    {
        List<TaskResponseDTO> taskList = taskService.getTasksByUserId(userPrincipal.getUserId());
        return ResponseEntity.status(HttpStatus.OK).body(taskList);
        
    }
}
