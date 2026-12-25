package com.example.task_management.repository;

import com.example.task_management.model.TaskIdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TaskIdempotencyRepository extends JpaRepository<TaskIdempotencyRecord, Long> {
    Optional<TaskIdempotencyRecord> findByOwnerIdAndKey(Integer ownerId, String key);
    void deleteByOwnerIdAndKey(Integer ownerId, String key);
}
