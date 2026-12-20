package com.example.task_management.controller;

import com.example.task_management.dto.MockEmailRequestDTO;
import com.example.task_management.dto.MockEmailResponseDTO;
import com.example.task_management.service.MockEmailService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mock/email")
public class MockEmailController {
    private final MockEmailService mockEmailService;

    public MockEmailController(MockEmailService mockEmailService) {
        this.mockEmailService = mockEmailService;
    }

    @PostMapping
    public MockEmailResponseDTO send(@RequestHeader(value = "Idempotency-Key", required = false)
                                     String idempotencyKey,
                                     @Valid @RequestBody MockEmailRequestDTO request) {
        return mockEmailService.send(idempotencyKey, request);
    }
}
