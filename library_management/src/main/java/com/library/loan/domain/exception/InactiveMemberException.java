package com.library.loan.domain.exception;

/**
 * Thrown when an inactive (suspended) member attempts to request a new loan.
 */
public class InactiveMemberException extends RuntimeException {

    public InactiveMemberException(String message) {
        super(message);
    }
}
