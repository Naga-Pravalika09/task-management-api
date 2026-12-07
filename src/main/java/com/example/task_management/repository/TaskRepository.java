package com.example.task_management.repository;

import com.example.task_management.model.Task;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class TaskRepository {

    private final Map<Integer, Task> tasks = new HashMap<>();

    private Integer nextId = 1;

    // Save task
    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(nextId++);
        }
        tasks.put(task.getId(), task);
        return task;
    }

    // Find task by ID
    public Task findById(Integer id) {
        return tasks.get(id);
    }

    // Get all tasks
    public Collection<Task> findAll() {
        return tasks.values();
    }

    // Delete task
    public boolean deleteById(Integer id) {
        return tasks.remove(id) != null;
    }

    // Find tasks by status
    public List<Task> findByStatus(String status) {
        return tasks.values().stream()
                .filter(task -> task.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    // Find tasks by user ID
    public List<Task> findByUserId(Integer userId) {
        return tasks.values().stream()
                .filter(task -> task.getUser().getId().equals(userId))
                .collect(Collectors.toList());
    }

    // Check whether a user has any tasks
    public boolean existsByUserId(Integer userId) {

        return tasks.values().stream()
                .anyMatch(task ->
                        task.getUser() != null &&
                                task.getUser().getId().equals(userId)
                );
    }
}