package com.example.task_management.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name="task_idempotency", uniqueConstraints=@UniqueConstraint(name="uk_task_idem_owner_key", columnNames={"owner_id","idempotency_key"}))
@Getter @Setter
public class TaskIdempotencyRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="owner_id", nullable=false) private Integer ownerId;
    @Column(name="idempotency_key", nullable=false, length=36) private String key;
    @Column(name="request_hash", nullable=false, length=64) private String requestHash;
    @Column(name="response_json", nullable=false, length=4000) private String responseJson;
    @Column(name="expires_at", nullable=false) private Instant expiresAt;
}
