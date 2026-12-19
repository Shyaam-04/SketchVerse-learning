package com.sketchverse.task_manager_backend.service;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Cache;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sketchverse.task_manager_backend.dto.TaskRequestDTO;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.event.TaskCreatedEvent;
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

    //publisher is published notifying that the listener has to listen
    private final ApplicationEventPublisher publisher;

    public TaskService(TaskRepo repo, UserRepo userRepo, TaskMapper taskMapper, ApplicationEventPublisher publisher)
    {
        this.repo = repo;
        this.userRepo = userRepo;
        this.taskMapper = taskMapper;
        this.publisher = publisher;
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

    private Task getOwnedTask(Long taskId, Long userId)
    {
        Task task = repo.findById(taskId).orElseThrow(()->
            new TaskNotFoundException("Task not found with id: "+taskId)
        );
        if(!task.getUser().getUserId().equals(userId))
        {
            throw new TaskNotFoundException("Task not found with id: "+taskId);
        }
        return task;
    }
    //we cache the getTaskById using userId and taskId as we need both information to pass the ownership check
    @Cacheable(value = "tasks", key = "#userId + ':' + #id")
    public TaskResponseDTO getTaskById(Long id, Long userId)
    {
        Task task = getOwnedTask(id, userId);

        TaskResponseDTO taskResponse = taskMapper.mapTaskToTaskResponse(task);
        return taskResponse;

    }
    @Cacheable(value = "userTasks", key = "#userId")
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
    @Caching(evict = {@CacheEvict(value = "userTasks", key = "#userId")})

    public TaskResponseDTO addTask(TaskRequestDTO task, Long userId)
    {
        User user = userRepo.findById(userId).orElseThrow(()->
            new InvalidTaskInputException("User not found!")
        );
        Task requestTask = taskMapper.mapTaskRequestToTask(task);
        if(requestTask.getStatus() == null)
        {
            requestTask.setStatus(TaskStatus.PENDING);
        }
       
        requestTask.setUser(user);
        Task savedTask = repo.save(requestTask);
        publisher.publishEvent(new TaskCreatedEvent(savedTask.getTitle(), userId));
        TaskResponseDTO taskReponse = taskMapper.mapTaskToTaskResponse(savedTask);
        return taskReponse;
    }

    @Transactional
    @Caching(put = {@CachePut(value = "tasks", key = "#userId + ':' + #taskId")}, evict = {@CacheEvict(value = "userTasks", key = "#userId")})
    public TaskResponseDTO updateTask(TaskRequestDTO requestTask, Long taskId, Long userId)
    {
        Task existingTask = getOwnedTask(taskId, userId);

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
    @Caching(evict = {@CacheEvict(value = "tasks", key = "#userId + ':' + #id"), @CacheEvict(value = "userTasks", key = "#userId")})
    public void deleteTask(Long id, Long userId)
    {
        Task task = getOwnedTask(id, userId);
        repo.delete(task);
    }

}
