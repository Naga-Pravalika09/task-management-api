package com.example.task_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class TaskRequestDTO {
    @NotBlank(message="Title is required")
    private String title;
    @NotBlank(message="Description is required")
    private String description;
    @NotBlank(message="status is required")
    @Pattern(
            regexp = "pending|in_progress|completed",
            message="status must be pending,in_progress or completed"
    )
    private String status;
    @NotNull(message = "User id is required")
    private Integer userId;

    public TaskRequestDTO(){

    }
    public TaskRequestDTO(String title, String description,
                          String status, Integer userId){
        this.title = title;
        this.description = description;
        this.status = status;
        this.userId = userId;
    }

    //getters and setters
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getUserId() {
        return userId;
    }
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}
