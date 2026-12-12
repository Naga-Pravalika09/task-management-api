
package com.example.task_management.service;

import com.example.task_management.exception.ResourceConflictException;
import com.example.task_management.model.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class TaskStatusTransitionValidator {

    // Checks whether a task can move from its current status to a new status.
    public void validate(TaskStatus current, TaskStatus next) {

        boolean allowed = switch (current) {

            case TODO -> next == TaskStatus.IN_PROGRESS
                    || next == TaskStatus.CANCELLED;

            case IN_PROGRESS -> next == TaskStatus.IN_REVIEW
                    || next == TaskStatus.DONE
                    || next == TaskStatus.CANCELLED;

            case IN_REVIEW -> next == TaskStatus.IN_PROGRESS
                    || next == TaskStatus.DONE
                    || next == TaskStatus.CANCELLED;

            case DONE, CANCELLED -> false;
        };

        if (!allowed) {
            throw new ResourceConflictException(
                    "Status cannot be changed from " + current + " to " + next
            );
        }
    }
}
