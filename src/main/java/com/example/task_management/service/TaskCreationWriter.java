package com.example.task_management.service;

import com.example.task_management.dto.TaskRequestDTO;
import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.model.EmailJob;
import com.example.task_management.model.TaskIdempotencyRecord;
import com.example.task_management.repository.EmailJobRepository;
import com.example.task_management.repository.TaskIdempotencyRepository;
import com.example.task_management.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class TaskCreationWriter {
    private final TaskService tasks; private final TaskIdempotencyRepository keys; private final EmailJobRepository jobs;
    private final UserRepository users; private final ObjectMapper mapper; private final Clock clock;
    public TaskCreationWriter(TaskService tasks, TaskIdempotencyRepository keys, EmailJobRepository jobs, UserRepository users, ObjectMapper mapper, Clock clock) {
        this.tasks=tasks; this.keys=keys; this.jobs=jobs; this.users=users; this.mapper=mapper; this.clock=clock;
    }
    @Transactional
    public TaskResponseDTO create(Integer ownerId, String key, TaskRequestDTO request, String hash) {
        var prior=keys.findByOwnerIdAndKey(ownerId,key);
        if (prior.isPresent() && prior.get().getExpiresAt().isAfter(clock.instant())) {
            if (!prior.get().getRequestHash().equals(hash)) throw new com.example.task_management.exception.IdempotencyMismatchException();
            return mapper.readValue(prior.get().getResponseJson(), TaskResponseDTO.class);
        }
        prior.ifPresent(keys::delete);
        keys.flush();
        TaskResponseDTO response=tasks.addTask(request);
        var user=users.findById(request.getUserId()).orElseThrow();
        EmailJob job=new EmailJob(); job.setTaskId(response.getId()); job.setRecipient(user.getEmail()); job.setSubject("Task created: "+response.getTitle());
        job.setBody("Task "+response.getId()+" was created."); job.setNextAttemptAt(clock.instant()); job.setCreatedAt(clock.instant()); jobs.save(job);
        TaskIdempotencyRecord record=new TaskIdempotencyRecord(); record.setOwnerId(ownerId); record.setKey(key); record.setRequestHash(hash);
        record.setResponseJson(mapper.writeValueAsString(response)); record.setExpiresAt(clock.instant().plus(Duration.ofHours(24))); keys.saveAndFlush(record);
        return response;
    }
    public static String fingerprint(TaskRequestDTO r) {
        StringBuilder canonical = new StringBuilder();
        append(canonical, r.getTitle().trim());
        append(canonical, r.getDescription().trim());
        append(canonical, String.valueOf(r.getStatus()));
        append(canonical, String.valueOf(r.getUserId()));
        append(canonical, r.getDueDate() == null ? null : r.getDueDate().toString());
        return HexFormat.of().formatHex(digest("SHA-256", canonical.toString().getBytes(StandardCharsets.UTF_8)));
    }
    static byte[] digest(String algorithm, byte[] value) {
        try { return MessageDigest.getInstance(algorithm).digest(value); }
        catch (NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
    }
    private static void append(StringBuilder target, String value) {
        if (value == null) target.append("-1:");
        else target.append(value.length()).append(':').append(value);
    }
}
