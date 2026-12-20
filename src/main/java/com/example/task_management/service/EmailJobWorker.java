package com.example.task_management.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Component
@ConditionalOnProperty(name="app.email.worker.enabled", havingValue="true", matchIfMissing=true)
public class EmailJobWorker {
    private final EmailJobStore store; private final MockEmailHttpClient client;
    public EmailJobWorker(EmailJobStore store, MockEmailHttpClient client) { this.store=store;this.client=client; }
    @Scheduled(fixedDelay=1000)
    public void process() {
        for (var job:store.claim()) {
            try { client.send(job.getId().toString(),job.getRecipient(),job.getSubject(),job.getBody()); store.succeed(job.getId(),job.getClaimToken()); }
            catch (RuntimeException ex) { store.fail(job.getId(),job.getClaimToken()); }
        }
    }
}
