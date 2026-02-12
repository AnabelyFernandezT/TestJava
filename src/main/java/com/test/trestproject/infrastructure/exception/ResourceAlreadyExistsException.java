package com.test.trestproject.infrastructure.exception;

/**
 * Custom exception for resource already exists scenarios
 * Single Responsibility: Represent duplicate resource errors
 */
public class ResourceAlreadyExistsException extends RuntimeException {
    
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }
    
    public ResourceAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
