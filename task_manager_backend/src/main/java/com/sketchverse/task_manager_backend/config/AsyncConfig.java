package com.sketchverse.task_manager_backend.config;

import java.util.concurrent.Executor;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
//AsyncConfigurer is an interface that we need to implement for exception handling in async processes
public class AsyncConfig implements AsyncConfigurer{
    @Bean("notificationExecutor")
    public Executor notificationExecutor()
    {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        //setting the viable no of threads in the pool
        executor.setCorePoolSize(5); 
        //seeting the maximum no of threads in the pool
        executor.setMaxPoolSize(10);
        //setting the maximum capacity of in-memory queue to which the tasks go once the thread pool is already full
        executor.setQueueCapacity(25);
        //giving our each thread a custom prefix
        executor.setThreadNamePrefix("AsyncThread-");
        //initializing our ThreadPool
        executor.initialize();
        return executor;
    }

    /*
     * GLOBAL HANDLER FOR ERRORS IN ASYNC METHODS
     *
     * Called automatically whenever a void @Async method throws an exception that nobody caught.
     * (If the method catches the exception itself with try/catch, this handler is NOT called.)
     *
     * WHERE DO ERRORS GO?
     *   - void @Async method              -> nobody receives the error, so Spring calls this handler
     *   - CompletableFuture @Async method -> the error is stored INSIDE the future,
     *                                        and the caller sees it when they call join() / exceptionally().
     *                                        This handler is NOT called.
     *
     * (See AsyncNotificationService for what CompletableFuture is and why we use void there.)
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler()
    {
        return (ex, method, params)-> {
            System.out.println("Async error in method: "+method.getName());
            System.out.println("Error message: "+ex.getMessage());
            System.out.println("Parameters: "+java.util.Arrays.toString(params));
        };
    }
}
