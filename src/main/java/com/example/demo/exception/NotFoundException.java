package com.example.demo.exception;

/**
 * Thrown when an entity with the requested id does not exist.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String entity, int id) {
        super(entity + " with id " + id + " not found");
    }
}
