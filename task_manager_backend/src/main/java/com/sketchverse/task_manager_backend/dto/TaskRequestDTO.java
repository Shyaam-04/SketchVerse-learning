package com.sketchverse.task_manager_backend.dto;

import com.sketchverse.task_manager_backend.model.TaskStatus;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequestDTO {
    //we only specify the constraints given by the java bean validation
    @NotBlank(message = "Title cannot be empty")
    @Size(max = 150, message = "Title should be less than 150 characters")
    private String title;
    @Size(max=1000, message = "Description cannot be more than 1000 characters")
    private String description;
    private TaskStatus status;
    private Long userId;
}
