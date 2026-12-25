package com.example.task_management.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record TaskPageResponseDTO(List<TaskResponseDTO> items, Integer nextCursor) { }
