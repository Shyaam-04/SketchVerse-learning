package com.sketchverse.task_manager_backend.config;

import java.io.IOException;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.sketchverse.task_manager_backend.model.User;
import com.sketchverse.task_manager_backend.repository.UserRepo;
import com.sketchverse.task_manager_backend.service.JWTService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler{
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JWTService jwtService;
    public OAuth2LoginSuccessHandler(UserRepo userRepo, PasswordEncoder passwordEncoder, JWTService jwtService)
    {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    //Logging in via google
    @Override public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException
    {
        OAuth2User googleUser = (OAuth2User) authentication.getPrincipal();
        String email = googleUser.getAttribute("email");
        //find user by email or create user with the email where his username and email correpond to the email and the password is a random uuid
        User user = userRepo.findByEmail(email).orElseGet(()->{
            User newUser = new User();
            newUser.setUsername(email);
            newUser.setEmail(email);
            newUser.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            return userRepo.save(newUser);
        });

        String token = jwtService.generateToken(user.getUsername());
        //4. send the token back to the browser
        response.setContentType("text/plain");
        response.getWriter().write(token);
    }
}
