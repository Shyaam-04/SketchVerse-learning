package com.sketchverse.task_manager_backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sketchverse.task_manager_backend.model.Task;
import com.sketchverse.task_manager_backend.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class TaskController {

    @Autowired
    TaskService service;

    @GetMapping("/tasks")
    public ResponseEntity<List<Task>> getAllTasks()
    {
        List<Task> tasks = service.getAllTasks();
        return ResponseEntity.ok(tasks); 
    }

    @GetMapping("/tasks/{taskId}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long taskId)
    {
        Task selectedTask = service.getTaskById(taskId);
        return ResponseEntity.ok(selectedTask);
    }

    @PostMapping("/tasks")
    public ResponseEntity<Task> addTask(@RequestBody @Valid Task task)
    {
        Task savedTask = service.addTask(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTask);
    }

    @PutMapping("/tasks/{taskId}")
    public ResponseEntity<Task> updateTask(@RequestBody @Valid Task task, @PathVariable Long taskId)
    {
        Task taskToUpdate = service.updateTask(task, taskId);
        return ResponseEntity.ok(taskToUpdate);
    }

    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId)
    {
        service.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }
    
}
