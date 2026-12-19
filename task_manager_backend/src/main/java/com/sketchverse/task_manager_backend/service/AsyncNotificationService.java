package com.sketchverse.task_manager_backend.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncNotificationService {
    @Async("notificationExecutor")
    public void sendTaskCreatedNotification(String taskTitle, Long userId)
    {
        String thread = Thread.currentThread().getName();
        System.out.println(thread + ": sending notification for task '" + taskTitle + "' (user " + userId + ")");

        try{
            //pretending to send notification after 3 seconds
            Thread.sleep(3000);
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println(thread + ": notification sent for task '" + taskTitle + "'");
    }

}
