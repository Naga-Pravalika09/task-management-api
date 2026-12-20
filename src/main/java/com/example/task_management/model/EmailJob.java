package com.example.task_management.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity @Table(name="email_jobs", indexes=@Index(name="idx_email_jobs_due", columnList="status,next_attempt_at,id"))
@Getter @Setter
public class EmailJob {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="task_id", nullable=false) private Integer taskId;
    @Column(nullable=false, length=254) private String recipient;
    @Column(nullable=false, length=150) private String subject;
    @Column(nullable=false, length=1000) private String body;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=16) private EmailJobStatus status=EmailJobStatus.PENDING;
    @Column(nullable=false) private int attempts;
    @Column(name="next_attempt_at", nullable=false) private Instant nextAttemptAt;
    @Column(name="claim_token", length=36) private String claimToken;
    @Column(name="lock_until") private Instant lockUntil;
    @Column(name="last_error", length=200) private String lastError;
    @Column(name="created_at", nullable=false) private Instant createdAt;
}
