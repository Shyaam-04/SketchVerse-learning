package com.sketchverse.task_manager_backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.sketchverse.task_manager_backend.dto.TaskRequestDTO;
import com.sketchverse.task_manager_backend.dto.TaskResponseDTO;
import com.sketchverse.task_manager_backend.model.Task;

@Mapper(componentModel = "spring")
public interface TaskMapper {
    Task mapTaskRequestToTask(TaskRequestDTO requestDTO);
    @Mapping(source = "user.userId", target = "userId")
    TaskResponseDTO mapTaskToTaskResponse(Task task);
    @Mapping(target = "user", ignore = true)
    void updateTaskFromTaskRequestDTO(TaskRequestDTO requestDTO, @MappingTarget Task existingTask);

}
