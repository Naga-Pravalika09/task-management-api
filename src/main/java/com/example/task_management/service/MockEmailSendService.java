package com.example.task_management.service;

import com.example.task_management.dto.MockEmailRequestDTO;
import com.example.task_management.model.MockEmailReceipt;
import com.example.task_management.repository.MockEmailReceiptRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MockEmailSendService {
    private final MockEmailReceiptRepository receiptRepository;
    private final double failureRate;
    private final long delayMillis;

    public MockEmailSendService(MockEmailReceiptRepository receiptRepository,
                                @Value("${mock.failure-rate:0.3}") double failureRate,
                                @Value("${mock.delay-ms:3000}") long delayMillis) {
        if (failureRate < 0.0 || failureRate > 1.0 || delayMillis < 0) {
            throw new IllegalArgumentException("Mock email settings are outside their valid range");
        }
        this.receiptRepository = receiptRepository;
        this.failureRate = failureRate;
        this.delayMillis = delayMillis;
    }

    @Transactional
    public boolean sendOnce(String idempotencyKey, MockEmailRequestDTO request) {
        if (receiptRepository.findByIdempotencyKey(idempotencyKey).isPresent()) {
            return false;
        }
        delay();
        if (Math.random() < failureRate) {
            throw new MockProviderFailureException();
        }
        receiptRepository.saveAndFlush(new MockEmailReceipt(idempotencyKey));
        return true;
    }

    private void delay() {
        if (delayMillis == 0) {
            return;
        }
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new MockProviderFailureException();
        }
    }

    public static class MockProviderFailureException extends RuntimeException {
        public MockProviderFailureException() {
            super("Mock email provider failed");
        }
    }
}
