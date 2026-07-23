package com.library.loan.domain.exception;

/**
 * Thrown when an operation that requires an up-to-date loan
 * (such as a renewal) is attempted on a loan that is overdue.
 */
public class OverdueLoanException extends RuntimeException {

    public OverdueLoanException(String message) {
        super(message);
    }
}
