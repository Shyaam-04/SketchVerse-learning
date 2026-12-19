package com.sketchverse.task_manager_backend.event;



//a record that contains the data for @EventTransactionListener
public record TaskCreatedEvent(String taskTitle, Long userId) {
    
}
