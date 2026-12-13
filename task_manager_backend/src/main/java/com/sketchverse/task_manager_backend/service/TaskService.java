package com.sketchverse.task_manager_backend.service;

import java.util.ArrayList;
import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sketchverse.task_manager_backend.dto.TaskRequestDTO;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.exception.InvalidTaskInputException;
import com.sketchverse.task_manager_backend.exception.TaskNotFoundException;
import com.sketchverse.task_manager_backend.exception.UserNotFoundException;
import com.sketchverse.task_manager_backend.mapper.TaskMapper;
import com.sketchverse.task_manager_backend.model.Task;
import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.model.TaskStatus;
import com.sketchverse.task_manager_backend.repository.TaskRepo;
import com.sketchverse.task_manager_backend.repository.UserRepo;


@Service
public class TaskService {

    private final TaskRepo repo;
    private final UserRepo userRepo;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepo repo, UserRepo userRepo, TaskMapper taskMapper)
    {
        this.repo = repo;
        this.userRepo = userRepo;
        this.taskMapper = taskMapper;
    }

    public List<TaskResponseDTO> getAllTasks()
    {
        List<Task> tasks = repo.findAll();
        List<TaskResponseDTO> taskList = new ArrayList<>();
        for(Task task: tasks)
        {
            TaskResponseDTO taskReponse = taskMapper.mapTaskToTaskResponse(task);
            taskList.add(taskReponse);
        }
        return taskList;
    }

    public TaskResponseDTO getTaskById(Long id)
    {
        Task task = repo.findById(id).orElseThrow(()->
            new TaskNotFoundException("Task not found with id: "+id)
        );

        TaskResponseDTO taskResponse = taskMapper.mapTaskToTaskResponse(task);
        return taskResponse;

    }

    public List<TaskResponseDTO> getTasksByUserId(Long userId)
    {
        User user = userRepo.findById(userId).orElseThrow(()->
            new UserNotFoundException("User not found")
        );
        List<TaskResponseDTO> tasks = new ArrayList<>();
        for(Task task: user.getTasks())
        {
            TaskResponseDTO responseTask = taskMapper.mapTaskToTaskResponse(task);
            tasks.add(responseTask);
        }
        return tasks;
    }

    //we use @Transactional when we want to make changes to the database and we do 
    //multiple read write operations inside the service method.
    //NOTE: for single write, update, delete dont need to use transaction as .save() or .delete()
    //already have their own transaction proxy with them
    @Transactional
    public TaskResponseDTO addTask(TaskRequestDTO task)
    {
        User user = userRepo.findById(task.getUserId()).orElseThrow(()->
            new InvalidTaskInputException("User not found!")
        );
        Task requestTask = taskMapper.mapTaskRequestToTask(task);
        requestTask.setUser(user);
        Task savedTask = repo.save(requestTask);
        TaskResponseDTO taskReponse = taskMapper.mapTaskToTaskResponse(savedTask);
        return taskReponse;
    }

    @Transactional
    public TaskResponseDTO updateTask(TaskRequestDTO requestTask, Long taskId)
    {
        Task existingTask = repo.findById(taskId).orElseThrow(()->
            new TaskNotFoundException("No task with id: "+taskId)
        );
        if(!requestTask.getUserId().equals(existingTask.getUser().getUserId()))
        {
            throw new InvalidTaskInputException("userId cannot be changed!");
        }

        taskMapper.updateTaskFromTaskRequestDTO(requestTask, existingTask);
        
        if(existingTask.getStatus() == null)
        {
            existingTask.setStatus(TaskStatus.PENDING);
        }
        Task savedTask = repo.save(existingTask);
        TaskResponseDTO taskResponse = taskMapper.mapTaskToTaskResponse(savedTask);
        return taskResponse;

    }

    @Transactional //we read for id and then delete. READ+WRITE
    public void deleteTask(Long id)
    {
        repo.findById(id).orElseThrow(()->
            new TaskNotFoundException("Task not found with id: "+id)
        );
        repo.deleteById(id);
    }

}
