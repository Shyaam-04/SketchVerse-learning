package com.sketchverse.task_manager_backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import com.sketchverse.task_manager_backend.dto.TaskRequestDTO;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.model.Task;

@Mapper(componentModel = "spring")
public interface TaskMapper {
    Task mapTaskRequestToTask(TaskRequestDTO requestDTO);
    TaskResponseDTO mapTaskToTaskResponse(Task task);
    void updateTaskFromTaskRequestDTO(TaskRequestDTO requestDTO, @MappingTarget Task existingTask);

}
