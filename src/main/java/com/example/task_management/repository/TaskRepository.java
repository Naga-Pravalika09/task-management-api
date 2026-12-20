
package com.example.task_management.repository;

import com.example.task_management.model.Task;
import com.example.task_management.model.TaskStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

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

    @EntityGraph(attributePaths = "user")
    List<Task> findAllByOrderByIdDesc(Pageable pageable);

    @EntityGraph(attributePaths = "user")
    List<Task> findByIdLessThanOrderByIdDesc(Integer id, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    List<Task> findByStatusOrderByIdDesc(TaskStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    List<Task> findByStatusAndIdLessThanOrderByIdDesc(TaskStatus status, Integer id, Pageable pageable);
}
