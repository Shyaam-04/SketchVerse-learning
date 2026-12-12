package com.sketchverse.task_manager_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sketchverse.task_manager_backend.model.Task;


@Repository
public interface TaskRepo extends JpaRepository<Task, Long>{
    public List<Task> findByUser_UserId(Long userId); //we need to follow camelCasing properly
    //task->user->userId => We use caps here but SpringData JPA converts it into small letters suitable for query!
    /*IMPORTANT */


    //we use @EntityGraph to tackle N+1 query problem.
    //we join Task request with user(which is the field specified in Task.java)
    //this lets us query the Task along with the user using one query.
    @EntityGraph(attributePaths = {"user"})
    List<Task> findAllWithUser();
}
