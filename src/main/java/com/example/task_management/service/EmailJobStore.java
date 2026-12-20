package com.example.task_management.service;

import com.example.task_management.model.*;
import com.example.task_management.repository.EmailJobRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class EmailJobStore {
    private final EmailJobRepository repository; private final Clock clock;
    public EmailJobStore(EmailJobRepository repository, Clock clock) { this.repository=repository; this.clock=clock; }
    @Transactional public List<EmailJob> claim() {
        var now=clock.instant(); var jobs=repository.lockDue(EmailJobStatus.PENDING,EmailJobStatus.PROCESSING,now,PageRequest.of(0,10));
        List<EmailJob> claimed=new ArrayList<>();
        for (EmailJob job:jobs) { job.setStatus(EmailJobStatus.PROCESSING); job.setClaimToken(UUID.randomUUID().toString()); job.setLockUntil(now.plus(Duration.ofMinutes(1))); claimed.add(copy(job)); }
        return claimed;
    }
    private EmailJob copy(EmailJob source) { EmailJob j=new EmailJob(); j.setId(source.getId());j.setTaskId(source.getTaskId());j.setRecipient(source.getRecipient());j.setSubject(source.getSubject());j.setBody(source.getBody());j.setAttempts(source.getAttempts());j.setClaimToken(source.getClaimToken());return j; }
    @Transactional public void succeed(Long id,String token) { repository.findById(id).filter(j->matches(j,token)).ifPresent(j->{j.setStatus(EmailJobStatus.DONE);j.setLockUntil(null);j.setLastError(null);}); }
    @Transactional public void fail(Long id,String token) { repository.findById(id).filter(j->matches(j,token)).ifPresent(j->{int attempts=j.getAttempts()+1;j.setAttempts(attempts);j.setLockUntil(null);j.setClaimToken(null);j.setLastError("Mock email delivery failed.");if(attempts>=5)j.setStatus(EmailJobStatus.DEAD);else{j.setStatus(EmailJobStatus.PENDING);j.setNextAttemptAt(clock.instant().plusSeconds(1L<<attempts));}}); }
    private boolean matches(EmailJob j,String token) { return j.getStatus()==EmailJobStatus.PROCESSING && token.equals(j.getClaimToken()); }
    @Transactional(readOnly=true) public List<EmailJob> list(EmailJobStatus status) { return repository.findByStatusOrderByIdAsc(status); }
    @Transactional public EmailJob retry(Long id) { var j=repository.findById(id).orElseThrow(()->new com.example.task_management.exception.ResourceNotFoundException("Email job not found."));if(j.getStatus()!=EmailJobStatus.DEAD)throw new com.example.task_management.exception.ResourceConflictException("Only DEAD email jobs can be retried.");j.setStatus(EmailJobStatus.PENDING);j.setAttempts(0);j.setNextAttemptAt(clock.instant());j.setLastError(null);j.setLockUntil(null);j.setClaimToken(null);return j; }
}
