package com.sketchverse.task_manager_backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BasicController {
    @RequestMapping("/")
    public String greet()
    {
        return "Hello!";
    }
    
}
