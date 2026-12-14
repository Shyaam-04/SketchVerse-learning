package com.sketchverse.task_manager_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.sketchverse.task_manager_backend.mapper.TaskMapper;

@SpringBootApplication
public class TaskManagerBackendApplication {

	public static void main(String[] args) {
		var context = SpringApplication.run(TaskManagerBackendApplication.class, args);
		System.out.println(context.getBean(TaskMapper.class));
	}

}
