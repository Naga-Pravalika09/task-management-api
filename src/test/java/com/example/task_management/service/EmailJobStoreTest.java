package com.example.task_management.service;

import com.example.task_management.exception.ResourceConflictException;
import com.example.task_management.exception.ResourceNotFoundException;
import com.example.task_management.model.*;
import com.example.task_management.repository.EmailJobRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EmailJobStoreTest {
 private final Clock clock=Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
 private EmailJob job(EmailJobStatus status,int attempts){var j=new EmailJob();j.setId(9L);j.setStatus(status);j.setAttempts(attempts);j.setNextAttemptAt(clock.instant());j.setClaimToken("claim");j.setLockUntil(clock.instant().plusSeconds(20));return j;}
 @Test void claimsDueRowsInBoundedBatchAndReturnsSnapshots(){var repo=mock(EmailJobRepository.class);var j=job(EmailJobStatus.PENDING,0);when(repo.lockDue(eq(EmailJobStatus.PENDING),eq(EmailJobStatus.PROCESSING),eq(clock.instant()),any(Pageable.class))).thenReturn(List.of(j));var result=new EmailJobStore(repo,clock).claim();assertEquals(1,result.size());assertEquals(EmailJobStatus.PROCESSING,j.getStatus());assertNotNull(result.getFirst().getClaimToken());verify(repo).lockDue(any(),any(),any(),any(Pageable.class));}
 @Test void emptyClaimBatchReturnsNoWork(){var repo=mock(EmailJobRepository.class);when(repo.lockDue(any(),any(),any(),any(Pageable.class))).thenReturn(List.of());assertTrue(new EmailJobStore(repo,clock).claim().isEmpty());}
 @Test void successOnlyCompletesMatchingClaim(){var repo=mock(EmailJobRepository.class);var j=job(EmailJobStatus.PROCESSING,0);when(repo.findById(9L)).thenReturn(Optional.of(j));new EmailJobStore(repo,clock).succeed(9L,"claim");assertEquals(EmailJobStatus.DONE,j.getStatus());assertNull(j.getLockUntil());}
 @Test void staleClaimCannotCompleteJob(){var repo=mock(EmailJobRepository.class);var j=job(EmailJobStatus.PROCESSING,0);when(repo.findById(9L)).thenReturn(Optional.of(j));new EmailJobStore(repo,clock).succeed(9L,"stale");assertEquals(EmailJobStatus.PROCESSING,j.getStatus());}
 @Test void completedJobCannotBeUpdatedByLateWorker(){var repo=mock(EmailJobRepository.class);var j=job(EmailJobStatus.DONE,0);when(repo.findById(9L)).thenReturn(Optional.of(j));var store=new EmailJobStore(repo,clock);store.succeed(9L,"claim");store.fail(9L,"claim");assertEquals(EmailJobStatus.DONE,j.getStatus());assertEquals(0,j.getAttempts());}
 @Test void missingJobIsIgnoredForCompletionAndFailureUpdates(){var repo=mock(EmailJobRepository.class);when(repo.findById(404L)).thenReturn(Optional.empty());var store=new EmailJobStore(repo,clock);store.succeed(404L,"c");store.fail(404L,"c");verify(repo,times(2)).findById(404L);}
 @Test void retriesUseExponentialDelayAndFifthFailureDeadLetters(){var repo=mock(EmailJobRepository.class);var j=job(EmailJobStatus.PROCESSING,1);when(repo.findById(9L)).thenReturn(Optional.of(j));var store=new EmailJobStore(repo,clock);store.fail(9L,"claim");assertEquals(2,j.getAttempts());assertEquals(clock.instant().plusSeconds(4),j.getNextAttemptAt());assertEquals(EmailJobStatus.PENDING,j.getStatus());j.setStatus(EmailJobStatus.PROCESSING);j.setClaimToken("claim");j.setAttempts(4);store.fail(9L,"claim");assertEquals(EmailJobStatus.DEAD,j.getStatus());assertEquals(5,j.getAttempts());}
 @Test void wrongClaimDoesNotIncrementAttempts(){var repo=mock(EmailJobRepository.class);var j=job(EmailJobStatus.PROCESSING,1);when(repo.findById(9L)).thenReturn(Optional.of(j));new EmailJobStore(repo,clock).fail(9L,"stale");assertEquals(1,j.getAttempts());}
 @Test void listsAndRetriesOnlyDeadJobs(){var repo=mock(EmailJobRepository.class);var dead=job(EmailJobStatus.DEAD,5);when(repo.findByStatusOrderByIdAsc(EmailJobStatus.DEAD)).thenReturn(List.of(dead));when(repo.findById(9L)).thenReturn(Optional.of(dead));var store=new EmailJobStore(repo,clock);assertEquals(1,store.list(EmailJobStatus.DEAD).size());assertEquals(EmailJobStatus.PENDING,store.retry(9L).getStatus());assertEquals(0,dead.getAttempts());assertEquals(clock.instant(),dead.getNextAttemptAt());dead.setStatus(EmailJobStatus.DONE);assertThrows(ResourceConflictException.class,()->store.retry(9L));when(repo.findById(404L)).thenReturn(Optional.empty());assertThrows(ResourceNotFoundException.class,()->store.retry(404L));}
}
