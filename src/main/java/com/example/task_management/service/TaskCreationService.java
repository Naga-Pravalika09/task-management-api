package com.example.task_management.service;

import com.example.task_management.dto.TaskRequestDTO;
import com.example.task_management.dto.TaskResponseDTO;
import com.example.task_management.exception.IdempotencyMismatchException;
import com.example.task_management.repository.TaskIdempotencyRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import java.util.UUID;
import tools.jackson.databind.ObjectMapper;

@Service
public class TaskCreationService {
    private final TaskCreationWriter writer; private final TaskIdempotencyRepository keys; private final ObjectMapper mapper;
    public TaskCreationService(TaskCreationWriter writer, TaskIdempotencyRepository keys, ObjectMapper mapper) { this.writer=writer; this.keys=keys; this.mapper=mapper; }
    public TaskResponseDTO create(Integer owner, String rawKey, TaskRequestDTO request) {
        UUID key;
        try { if (rawKey == null) throw new IllegalArgumentException(); key=UUID.fromString(rawKey); if (!key.toString().equalsIgnoreCase(rawKey)) throw new IllegalArgumentException(); }
        catch (IllegalArgumentException ex) { throw new com.example.task_management.exception.InvalidIdempotencyKeyException("A valid UUID Idempotency-Key is required."); }
        String normalized=key.toString(), hash=TaskCreationWriter.fingerprint(request);
        try { return writer.create(owner,normalized,request,hash); }
        catch (DataIntegrityViolationException ex) {
            var prior=keys.findByOwnerIdAndKey(owner,normalized).orElseThrow(() -> ex);
            if (!prior.getRequestHash().equals(hash)) throw new IdempotencyMismatchException();
            return mapper.readValue(prior.getResponseJson(), TaskResponseDTO.class);
        }
    }
}
