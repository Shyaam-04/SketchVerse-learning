package com.sketchverse.task_manager_backend.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

import com.sketchverse.task_manager_backend.event.TaskCreatedEvent;

@Service
public class AsyncNotificationService {
    @Async("notificationExecutor")
    //converting this to an event listener especially a @TransactionalEventListener as we want this to happen after the commit
    @TransactionalEventListener
    public void sendTaskCreatedNotification(TaskCreatedEvent taskCreatedEvent)
    {
        String thread = Thread.currentThread().getName();
        System.out.println(thread + ": sending notification for task '" + taskCreatedEvent.taskTitle() + "' (user " + taskCreatedEvent.userId() + ")");

        try{
            //pretending to send notification after 3 seconds
            Thread.sleep(3000);
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println(thread + ": notification sent for task '" + taskCreatedEvent.taskTitle() + "'");
    }

}
