package com.example.task_management.repository;

import com.example.task_management.model.MockEmailReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MockEmailReceiptRepository extends JpaRepository<MockEmailReceipt, Long> {
    Optional<MockEmailReceipt> findByIdempotencyKey(String idempotencyKey);
}
