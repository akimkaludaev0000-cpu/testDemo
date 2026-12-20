package com.example.demo.exception;

/**
 * Thrown when a business rule is violated (e.g. car is not available, duplicate booking).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
