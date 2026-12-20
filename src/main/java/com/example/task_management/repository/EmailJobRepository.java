package com.example.task_management.repository;

import com.example.task_management.model.EmailJob;
import com.example.task_management.model.EmailJobStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;

public interface EmailJobRepository extends JpaRepository<EmailJob, Long> {
    List<EmailJob> findByStatusOrderByIdAsc(EmailJobStatus status);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select j from EmailJob j where (j.status = :pending and j.nextAttemptAt <= :now) or (j.status = :processing and j.lockUntil <= :now) order by j.id")
    List<EmailJob> lockDue(@Param("pending") EmailJobStatus pending, @Param("processing") EmailJobStatus processing, @Param("now") Instant now, Pageable pageable);
}
