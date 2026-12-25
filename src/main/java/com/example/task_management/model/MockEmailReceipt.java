package com.example.task_management.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(name = "mock_email_receipts",
        uniqueConstraints = @UniqueConstraint(name = "uk_mock_email_idempotency_key", columnNames = "idempotency_key"))
public class MockEmailReceipt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    protected MockEmailReceipt() {
    }

    public MockEmailReceipt(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    @PrePersist
    void setSentAt() {
        sentAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
