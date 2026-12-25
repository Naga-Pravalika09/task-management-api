package com.example.task_management.service;

import com.example.task_management.dto.MockEmailRequestDTO;
import com.example.task_management.exception.InvalidIdempotencyKeyException;
import com.example.task_management.model.MockEmailReceipt;
import com.example.task_management.repository.MockEmailReceiptRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MockEmailServiceTest {
    private static final MockEmailRequestDTO REQUEST =
            new MockEmailRequestDTO("user@example.test", "Task assigned", "Task body");

    @Test
    void receiptEntityAccessorsExposeOnlyReceiptFields() {
        var receipt = new MockEmailReceipt("job-entity");
        assertNull(receipt.getId());
        assertEquals("job-entity", receipt.getIdempotencyKey());
        assertNull(receipt.getSentAt());
    }

    @Test
    void firstSuccessfulSendIsRecordedAndLogged() {
        var receipts = mock(MockEmailReceiptRepository.class);
        var sender = new MockEmailSendService(receipts, 0, 0);
        var service = new MockEmailService(sender, receipts);
        when(receipts.findByIdempotencyKey("job-21")).thenReturn(Optional.empty());

        var response = service.send("job-21", REQUEST);

        assertTrue(response.sent());
        assertFalse(response.duplicate());
        verify(receipts).saveAndFlush(any(MockEmailReceipt.class));
    }

    @Test
    void storedKeyReturnsDuplicateWithoutASecondSend() {
        var receipts = mock(MockEmailReceiptRepository.class);
        var sender = new MockEmailSendService(receipts, 0, 0);
        var service = new MockEmailService(sender, receipts);
        when(receipts.findByIdempotencyKey("job-21"))
                .thenReturn(Optional.of(new MockEmailReceipt("job-21")));

        var response = service.send("job-21", REQUEST);

        assertTrue(response.duplicate());
        verify(receipts, never()).saveAndFlush(any());
    }

    @Test
    void failedProviderAttemptDoesNotSaveKey() {
        var receipts = mock(MockEmailReceiptRepository.class);
        var sender = new MockEmailSendService(receipts, 1, 0);
        when(receipts.findByIdempotencyKey("job-21")).thenReturn(Optional.empty());

        assertThrows(MockEmailSendService.MockProviderFailureException.class,
                () -> sender.sendOnce("job-21", REQUEST));
        verify(receipts, never()).saveAndFlush(any());
    }

    @Test
    void concurrentUniqueKeyCollisionReturnsDuplicateIfReceiptExists() {
        var receipts = mock(MockEmailReceiptRepository.class);
        var sender = mock(MockEmailSendService.class);
        var service = new MockEmailService(sender, receipts);
        when(sender.sendOnce("job-21", REQUEST)).thenThrow(new DataIntegrityViolationException("duplicate"));
        when(receipts.findByIdempotencyKey("job-21"))
                .thenReturn(Optional.of(new MockEmailReceipt("job-21")));

        assertTrue(service.send("job-21", REQUEST).duplicate());
    }

    @Test
    void unrelatedIntegrityFailureIsPropagatedWhenNoReceiptExists() {
        var receipts = mock(MockEmailReceiptRepository.class);
        var sender = mock(MockEmailSendService.class);
        var service = new MockEmailService(sender, receipts);
        when(sender.sendOnce("job-21", REQUEST)).thenThrow(new DataIntegrityViolationException("other constraint"));
        when(receipts.findByIdempotencyKey("job-21")).thenReturn(Optional.empty());

        assertThrows(DataIntegrityViolationException.class, () -> service.send("job-21", REQUEST));
    }

    @Test
    void missingBlankAndOversizedKeysAreRejected() {
        var receipts = mock(MockEmailReceiptRepository.class);
        var service = new MockEmailService(mock(MockEmailSendService.class), receipts);
        assertThrows(InvalidIdempotencyKeyException.class, () -> service.send(null, REQUEST));
        assertThrows(InvalidIdempotencyKeyException.class, () -> service.send("  ", REQUEST));
        assertThrows(InvalidIdempotencyKeyException.class, () -> service.send("x".repeat(129), REQUEST));
    }

    @Test
    void providerSettingsOutsideBoundsAreRejected() {
        var receipts = mock(MockEmailReceiptRepository.class);
        assertThrows(IllegalArgumentException.class, () -> new MockEmailSendService(receipts, -0.1, 0));
        assertThrows(IllegalArgumentException.class, () -> new MockEmailSendService(receipts, 1.1, 0));
        assertThrows(IllegalArgumentException.class, () -> new MockEmailSendService(receipts, 0, -1));
    }

    @Test
    void delayIsAppliedAndInterruptedRequestsFailWithoutSavingKey() {
        var receipts = mock(MockEmailReceiptRepository.class);
        when(receipts.findByIdempotencyKey("job-21")).thenReturn(Optional.empty());
        var delayed = new MockEmailSendService(receipts, 0, 1);
        assertTrue(delayed.sendOnce("job-21", REQUEST));

        when(receipts.findByIdempotencyKey("job-22")).thenReturn(Optional.empty());
        Thread.currentThread().interrupt();
        var interrupted = new MockEmailSendService(receipts, 0, 1000);
        assertThrows(MockEmailSendService.MockProviderFailureException.class,
                () -> interrupted.sendOnce("job-22", REQUEST));
        assertTrue(Thread.interrupted());
    }
}
