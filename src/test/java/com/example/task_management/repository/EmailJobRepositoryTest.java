package com.example.task_management.repository;
import com.example.task_management.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
class EmailJobRepositoryTest {
 @Autowired EmailJobRepository repository;
 @Test void dueAndExpiredProcessingJobsAreClaimableButFuturePendingIsNot(){Instant now=Instant.parse("2026-01-01T00:00:00Z");var due=job(EmailJobStatus.PENDING,now,null);var future=job(EmailJobStatus.PENDING,now.plusSeconds(10),null);var expired=job(EmailJobStatus.PROCESSING,now,now.minusSeconds(1));repository.saveAll(List.of(due,future,expired));repository.flush();var result=repository.lockDue(EmailJobStatus.PENDING,EmailJobStatus.PROCESSING,now,PageRequest.of(0,10));assertEquals(List.of(due.getId(),expired.getId()),result.stream().map(EmailJob::getId).toList());}
 private EmailJob job(EmailJobStatus status,Instant next,Instant lockUntil){var j=new EmailJob();j.setTaskId(1);j.setRecipient("r@example.test");j.setSubject("s");j.setBody("b");j.setStatus(status);j.setNextAttemptAt(next);j.setLockUntil(lockUntil);j.setCreatedAt(next);return j;}
}
