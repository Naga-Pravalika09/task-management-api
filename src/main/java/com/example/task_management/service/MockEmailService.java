package com.example.task_management.service;

import com.example.task_management.dto.MockEmailRequestDTO;
import com.example.task_management.dto.MockEmailResponseDTO;
import com.example.task_management.repository.MockEmailReceiptRepository;
import com.example.task_management.exception.InvalidIdempotencyKeyException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

@Service
public class MockEmailService {
    private static final Logger LOGGER = Logger.getLogger(MockEmailService.class.getName());
    private final MockEmailSendService sendService;
    private final MockEmailReceiptRepository receiptRepository;

    public MockEmailService(MockEmailSendService sendService,
                            MockEmailReceiptRepository receiptRepository) {
        this.sendService = sendService;
        this.receiptRepository = receiptRepository;
    }

    public MockEmailResponseDTO send(String idempotencyKey, MockEmailRequestDTO request) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 128) {
            throw new InvalidIdempotencyKeyException("Idempotency-Key must contain 1 to 128 characters");
        }
        boolean sent;
        try {
            sent = sendService.sendOnce(idempotencyKey, request);
        } catch (DataIntegrityViolationException duplicateInsert) {
            if (receiptRepository.findByIdempotencyKey(idempotencyKey).isEmpty()) {
                throw duplicateInsert;
            }
            sent = false;
        }
        if (sent) {
            LOGGER.info(() -> "Mock email sent; Idempotency-Key=" + idempotencyKey);
        }
        return new MockEmailResponseDTO(true, !sent);
    }
}
