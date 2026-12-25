package com.example.task_management.exception;
public class IdempotencyMismatchException extends RuntimeException { public IdempotencyMismatchException() { super("Idempotency key was already used with a different request."); } }
