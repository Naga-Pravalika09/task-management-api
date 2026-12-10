package com.example.task_management.repository;

import com.example.task_management.model.Task;
import com.example.task_management.model.TaskStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Integer> {

    @Override
    @EntityGraph(attributePaths = "user")
    List<Task> findAll();

    @EntityGraph(attributePaths = "user")
    List<Task> findByStatus(TaskStatus status);

    @EntityGraph(attributePaths = "user")
    List<Task> findByUserId(Integer userId);

    boolean existsByUserId(Integer userId);
}