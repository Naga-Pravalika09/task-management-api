
package com.example.task_management.repository;

import com.example.task_management.model.Task;
import com.example.task_management.model.TaskStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Spring Data JPA provides database operations for Task.
public interface TaskRepository extends JpaRepository<Task, Integer> {

    // Fetches tasks along with their associated users.
    @Override
    @EntityGraph(attributePaths = "user")
    List<Task> findAll();

    // Finds tasks having a particular status.
    @EntityGraph(attributePaths = "user")
    List<Task> findByStatus(TaskStatus status);

    // Finds all tasks assigned to a particular user.
    @EntityGraph(attributePaths = "user")
    List<Task> findByUserId(Integer userId);

    // Checks whether a user has any assigned tasks.
    boolean existsByUserId(Integer userId);
}
