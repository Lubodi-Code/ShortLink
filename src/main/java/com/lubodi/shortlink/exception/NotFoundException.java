package com.lubodi.shortlink.exception;

/**
 * Thrown when a short link cannot be found for a given code.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
