package com.sketchverse.task_manager_backend.service;

import org.springframework.stereotype.Service;

import com.sketchverse.task_manager_backend.exception.UserAlreadyExistsException;
import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.repository.UserRepo;


import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepo userRepo;
    public UserService(UserRepo userRepo)
    {
        this.userRepo = userRepo;
    }

    @Transactional
    public User createUser(User user)
    {
        if(userRepo.findByEmail(user.getEmail()).isPresent()){
            throw new UserAlreadyExistsException("User already exists!");
        }
        User savedUser = userRepo.save(user);
        return savedUser;
    }
}
