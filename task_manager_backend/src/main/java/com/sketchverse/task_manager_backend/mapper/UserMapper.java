package com.sketchverse.task_manager_backend.mapper;

import org.mapstruct.Mapper;

import com.sketchverse.task_manager_backend.dto.UserRequestDTO;
import com.sketchverse.task_manager_backend.dto.UserResponseDTO;
import com.sketchverse.task_manager_backend.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    //for post, put, delete
    User mapUserRequestToUser(UserRequestDTO userRequest);
    //for get
    UserResponseDTO mapUserToUserResponseDTO(User user);
    
}
