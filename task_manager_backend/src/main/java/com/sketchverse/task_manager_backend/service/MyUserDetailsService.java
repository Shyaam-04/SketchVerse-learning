package com.sketchverse.task_manager_backend.service;


import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.model.UserPrincipal;

import com.sketchverse.task_manager_backend.repository.UserRepo;

//a class to implement the object of UserDetailsService in our SecurityConfig.java file
@Service
public class MyUserDetailsService implements UserDetailsService{

    private final UserRepo userRepo;
    public MyUserDetailsService(UserRepo userRepo)
    {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        User user = userRepo.findByUsername(username);

        if(user == null)
        {
            throw new UsernameNotFoundException("User not found!");
        }
        return new UserPrincipal(user);
    }
    
}
