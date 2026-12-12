package com.sketchverse.task_manager_backend.exception;

//used to check if duplicate user is present with the help of matching email id
public class UserAlreadyExistsException extends RuntimeException{
    public UserAlreadyExistsException(String message)
    {
        super(message);
    }
    
}
