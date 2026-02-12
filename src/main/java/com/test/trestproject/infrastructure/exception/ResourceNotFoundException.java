package com.test.trestproject.infrastructure.exception;

/**
 * Custom exception for resource not found scenarios
 * Single Responsibility: Represent resource not found errors
 */
public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
