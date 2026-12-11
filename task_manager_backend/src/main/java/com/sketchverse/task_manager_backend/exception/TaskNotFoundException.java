package com.sketchverse.task_manager_backend.exception;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(String message){
        //invokes parent class constructor. RunTimeException contains a getMessage()
        super(message);
    }
    
}
