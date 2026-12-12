
package com.example.task_management.mapper;

import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.model.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    // Converts a Task entity into a TaskResponseDTO.
    public TaskResponseDTO toResponseDTO(Task task) {

        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUser().getId(),
                task.getUser().getName(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
