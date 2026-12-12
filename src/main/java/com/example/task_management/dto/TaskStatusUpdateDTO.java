
package com.example.task_management.dto;

import com.example.task_management.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

// Carries only the new status when updating a task's status.
public class TaskStatusUpdateDTO {

    @NotNull(message = "Status is required")
    private TaskStatus status;

    public TaskStatusUpdateDTO() {
    }

    public TaskStatusUpdateDTO(TaskStatus status) {
        this.status = status;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
