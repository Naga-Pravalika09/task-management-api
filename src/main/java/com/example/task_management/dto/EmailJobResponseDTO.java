package com.example.task_management.dto;
import com.example.task_management.model.EmailJob;
import com.example.task_management.model.EmailJobStatus;
import java.time.Instant;
public record EmailJobResponseDTO(Long id,Integer taskId,String recipient,String subject,EmailJobStatus status,int attempts,Instant nextAttemptAt,String lastError) {
 public static EmailJobResponseDTO from(EmailJob j){return new EmailJobResponseDTO(j.getId(),j.getTaskId(),j.getRecipient(),j.getSubject(),j.getStatus(),j.getAttempts(),j.getNextAttemptAt(),j.getLastError());}
}
