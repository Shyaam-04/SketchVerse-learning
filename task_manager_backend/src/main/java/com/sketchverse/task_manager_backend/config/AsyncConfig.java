package com.sketchverse.task_manager_backend.config;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {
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
}
