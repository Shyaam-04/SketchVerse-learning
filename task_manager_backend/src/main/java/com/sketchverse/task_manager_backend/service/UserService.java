package com.sketchverse.task_manager_backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sketchverse.task_manager_backend.dto.UserRequestDTO;
import com.sketchverse.task_manager_backend.dto.UserResponseDTO;
import com.sketchverse.task_manager_backend.exception.UserAlreadyExistsException;
import com.sketchverse.task_manager_backend.mapper.UserMapper;
import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.repository.UserRepo;


import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepo userRepo;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;

    public UserService(UserRepo userRepo, UserMapper userMapper, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JWTService jwtService)
    {
        this.userRepo = userRepo;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponseDTO createUser(UserRequestDTO userRequest)
    {
        if(userRepo.findByEmail(userRequest.getEmail()).isPresent()){
            throw new UserAlreadyExistsException("User already exists!");
        }
        userRequest.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        User saveUser = userMapper.mapUserRequestToUser(userRequest);
        User savedUser = userRepo.save(saveUser);
        UserResponseDTO userResponse = userMapper.mapUserToUserResponseDTO(savedUser);
        return userResponse;
    }

    public List<UserResponseDTO> getAllUsers()
    {
        List<User> users = userRepo.findAll();
        List<UserResponseDTO> finalUsers = new ArrayList<>();
        for(User user: users)
        {
            UserResponseDTO mappingUser = userMapper.mapUserToUserResponseDTO(user);
            finalUsers.add(mappingUser);
        }
        return finalUsers;
    }

    public String verify(UserRequestDTO userRequest) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userRequest.getUsername(), userRequest.getPassword()));
        if(auth.isAuthenticated())
        {
            return jwtService.generateToken(userRequest.getUsername());
        }
        return "Failed login";
    }
}
