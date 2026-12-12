
package com.example.task_management.exception;

// Used when an operation conflicts with the current application state.
public class ResourceConflictException extends RuntimeException {

    public ResourceConflictException(String message) {
        super(message);
    }
}
