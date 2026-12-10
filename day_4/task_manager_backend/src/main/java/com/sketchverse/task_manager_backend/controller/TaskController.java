package com.sketchverse.task_manager_backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

@RestController
@RequestMapping("/api")
public class TaskController {

    @Autowired
    TaskService service;

    @GetMapping("/tasks")
    public List<Task> getAllTasks()
    {
        return service.getAllTasks(); 
    }

    @GetMapping("/tasks/{taskId}")
    public Task getTaskById(@PathVariable Long taskId)
    {
        return service.getTaskById(taskId);
    }

    @PostMapping("/tasks")
    public void addTask(@RequestBody Task task)
    {
        service.addTask(task);
    }

    @PutMapping("/tasks/{taskId}")
    public void updateTask(@RequestBody Task task, @PathVariable Long taskId)
    {
        service.updateTask(task, taskId);
    }

    @DeleteMapping("/tasks/{taskId}")
    public void deleteTask(@PathVariable Long taskId)
    {
        service.deleteTask(taskId);
    }
    
}
