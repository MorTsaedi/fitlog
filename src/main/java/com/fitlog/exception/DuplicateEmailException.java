package com.fitlog.exception;

/**
 * Thrown during registration when the chosen email is already in use.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }
}
