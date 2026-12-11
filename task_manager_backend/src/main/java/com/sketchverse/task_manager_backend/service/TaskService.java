package com.sketchverse.task_manager_backend.service;

import java.util.ArrayList;
import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sketchverse.task_manager_backend.dto.TaskRequestDTO;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.exception.TaskNotFoundException;
import com.sketchverse.task_manager_backend.mapper.TaskMapper;
import com.sketchverse.task_manager_backend.model.Task;
import com.sketchverse.task_manager_backend.model.TaskStatus;
import com.sketchverse.task_manager_backend.repository.TaskRepo;

@Service
public class TaskService {

    @Autowired
    TaskRepo repo;

    @Autowired
    TaskMapper taskMapper;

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

    public TaskResponseDTO addTask(TaskRequestDTO task)
    {
        Task requestTask = taskMapper.mapTaskRequestToTask(task);
        Task savedTask = repo.save(requestTask);
        TaskResponseDTO taskReponse = taskMapper.mapTaskToTaskResponse(savedTask);
        return taskReponse;
    }

    public TaskResponseDTO updateTask(TaskRequestDTO requestTask, Long taskId)
    {
        Task existingTask = repo.findById(taskId).orElseThrow(()->
            new TaskNotFoundException("No task with id: "+taskId)
        );
        taskMapper.updateTaskFromTaskRequestDTO(requestTask, existingTask);
        if(existingTask.getStatus() == null)
        {
            existingTask.setStatus(TaskStatus.PENDING);
        }
        Task savedTask = repo.save(existingTask);
        TaskResponseDTO taskResponse = taskMapper.mapTaskToTaskResponse(savedTask);
        return taskResponse;

    }

    public void deleteTask(Long id)
    {
        repo.findById(id).orElseThrow(()->
            new TaskNotFoundException("Task not found with id: "+id)
        );
        repo.deleteById(id);
    }

}
