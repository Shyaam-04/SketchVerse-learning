package com.sketchverse.task_manager_backend.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sketchverse.task_manager_backend.exception.InvalidTaskInputException;
import com.sketchverse.task_manager_backend.exception.TaskNotFoundException;
import com.sketchverse.task_manager_backend.model.Task;
import com.sketchverse.task_manager_backend.model.TaskStatus;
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
        return repo.findById(id).orElseThrow(()->
            new TaskNotFoundException("Task not found with id: "+id)
        );
    }

    public Task addTask(Task task)
    {
        if(task.getTitle() == null || task.getTitle().isBlank())
        {
            throw new InvalidTaskInputException("Title should contain a value");
        }
        if(task.getTitle().length()>150)
        {
            throw new InvalidTaskInputException("Title should be less than 150 characters");
        }
        if(task.getStatus() == null)
        {
            task.setStatus(TaskStatus.PENDING);
        }
        return repo.save(task);
    }

    public Task updateTask(Task task, Long taskId)
    {
        Task existingTask = repo.findById(taskId).orElseThrow(()->
            new TaskNotFoundException("Task not found with id: "+taskId)
        );
        existingTask.setTitle(task.getTitle());
        existingTask.setDescription(task.getDescription());
        existingTask.setStatus(task.getStatus());
        return repo.save(existingTask);
    }

    public void deleteTask(Long id)
    {
        repo.findById(id).orElseThrow(()->
            new TaskNotFoundException("Task not found with id: "+id)
        );
        repo.deleteById(id);
    }

}
