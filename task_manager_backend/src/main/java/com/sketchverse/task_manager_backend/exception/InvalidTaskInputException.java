package com.sketchverse.task_manager_backend.exception;

public class InvalidTaskInputException extends RuntimeException {

    public InvalidTaskInputException(String message)
    {
        super(message);
    }
    
}
