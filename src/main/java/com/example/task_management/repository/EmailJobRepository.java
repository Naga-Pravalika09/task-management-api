
package com.example.task_management.repository;

import com.example.task_management.model.EmailJob;
import com.example.task_management.model.EmailJobStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface EmailJobRepository extends JpaRepository<EmailJob, Long> {

    List<EmailJob> findByStatusOrderByIdAsc(EmailJobStatus status);

    @Query(value = """
            SELECT * FROM email_jobs
            WHERE (status = :#{#pending.name()} AND next_attempt_at <= :now)
               OR (status = :#{#processing.name()} AND lock_until <= :now)
            ORDER BY id
            FOR UPDATE
            """, nativeQuery = true)
    List<EmailJob> lockDue(
            @Param("pending") EmailJobStatus pending,
            @Param("processing") EmailJobStatus processing,
            @Param("now") Instant now,
            Pageable pageable);
}
