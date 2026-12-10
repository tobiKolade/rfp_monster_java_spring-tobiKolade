package com.wovenreviews.preflight.common.exception;

/**
 * Thrown when a state-machine transition is attempted from the wrong current state.
 * Maps to HTTP 409 Conflict.
 */
public class InvalidStateException extends RuntimeException {

    public InvalidStateException(String message) {
        super(message);
    }
}
