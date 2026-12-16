package com.sketchverse.task_manager_backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sketchverse.task_manager_backend.dto.TaskRequestDTO;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.model.UserPrincipal;
import com.sketchverse.task_manager_backend.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskService service;
    //adding constructor dependency
    public TaskController(TaskService service)
    {
        this.service = service;
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks()
    {
        List<TaskResponseDTO> tasks = service.getAllTasks();
        return ResponseEntity.ok(tasks); 
    }

    @GetMapping("/tasks/{taskId}")
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable Long taskId, @AuthenticationPrincipal UserPrincipal userPrincipal)
    {
        TaskResponseDTO selectedTask = service.getTaskById(taskId, userPrincipal.getUserId());
        return ResponseEntity.ok(selectedTask);
    }

    @PostMapping("/tasks")
    public ResponseEntity<TaskResponseDTO> addTask(@RequestBody @Valid TaskRequestDTO task, @AuthenticationPrincipal UserPrincipal userPrincipal)
    {
        TaskResponseDTO savedTask = service.addTask(task, userPrincipal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTask);
    }

    @PutMapping("/tasks/{taskId}")
    public ResponseEntity<TaskResponseDTO> updateTask(@RequestBody @Valid TaskRequestDTO requestTask, @PathVariable Long taskId, @AuthenticationPrincipal UserPrincipal userPrincipal)
    {
        TaskResponseDTO taskToUpdate = service.updateTask(requestTask, taskId, userPrincipal.getUserId());
        return ResponseEntity.ok(taskToUpdate);
    }

    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId, @AuthenticationPrincipal UserPrincipal userPrincipal)
    {
        service.deleteTask(taskId, userPrincipal.getUserId());
        return ResponseEntity.noContent().build();
    }
    
}
