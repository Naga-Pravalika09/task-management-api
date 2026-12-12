
package com.example.task_management.exception;

// Used when creating or updating a resource with duplicate data.
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
