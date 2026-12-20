package com.sketchverse.task_manager_backend.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

import com.sketchverse.task_manager_backend.event.TaskCreatedEvent;

@Service
public class AsyncNotificationService {

    /*
     * WHY DOES THIS METHOD RETURN void AND NOT A CompletableFuture?
     *
     * WHAT IS A CompletableFuture?
     *   Think of it like a receipt at a coffee shop.
     *   You order, get the receipt immediately, and the coffee is made in the background.
     *   Later you either wait for it, or ask to be told when it's ready.
     *
     *   In code, an @Async method can return a CompletableFuture<T> instead of void:
     *
     *       @Async
     *       public CompletableFuture<String> fetchReport() {
     *           // slow work...
     *           return CompletableFuture.completedFuture("report data");
     *       }
     *
     *   The caller gets the "receipt" (the future) right away, and the real work runs on another thread.
     *   Later the caller can:
     *       future.join()                      -> wait for the result
     *       future.thenAccept(result -> ...)   -> do something when it's done
     *       future.exceptionally(ex -> ...)    -> handle an error
     *
     * WHEN IS IT USEFUL?
     *   - When we NEED the result back (e.g. fetching data from another service)
     *   - When we want to run several slow tasks in parallel and combine their results
     *
     * WHY WE DON'T USE IT HERE:
     *   This notification is "fire and forget": we don't need any result back.
     *   Also, this listener is called by Spring (through @TransactionalEventListener), not by our code,
     *   so nobody would ever read a returned future, and its errors would be lost silently.
     *   With void, any error goes to the global handler in AsyncConfig instead.
     *
     * RULE OF THUMB:
     *   Fire and forget (notifications, emails, logs) -> void + AsyncUncaughtExceptionHandler
     *   Need the result back / run things in parallel -> CompletableFuture
     */
    @Async("notificationExecutor")
    //converting this to an event listener especially a @TransactionalEventListener as we want this to happen after the commit
    @TransactionalEventListener
    public void sendTaskCreatedNotification(TaskCreatedEvent taskCreatedEvent) throws InterruptedException
    {
        String thread = Thread.currentThread().getName();
        System.out.println(thread + ": sending notification for task '" + taskCreatedEvent.taskTitle() + "' (user " + taskCreatedEvent.userId() + ")");

        //pretending to send notification after 3 seconds
        Thread.sleep(3000);

        System.out.println(thread + ": notification sent for task '" + taskCreatedEvent.taskTitle() + "'");
    }

}
