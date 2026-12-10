package com.sketchverse.task_manager_backend.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sketchverse.task_manager_backend.model.Task;
import com.sketchverse.task_manager_backend.repository.TaskRepo;

@Service
public class TaskService {

    @Autowired
    TaskRepo repo;

    public List<Task> getAllTasks()
    {
        return repo.findAll();
    }

    public Task getTaskById(Long id)
    {
        return repo.findById(id).orElse(null);
    }

    public void addTask(Task task)
    {
        repo.save(task);
    }

    public void updateTask(Task task, Long taskId)
    {
        Task existingTask = repo.findById(taskId).orElse(null);
        if(existingTask != null)
        {
            repo.save(task);
        }
    }

    public void deleteTask(Long id)
    {
        repo.deleteById(id);
    }

}
