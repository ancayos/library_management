package com.library.loan.domain.exception;

/**
 * Thrown when a member attempts to request a new loan after having
 * already reached the maximum number of simultaneous active loans.
 */
public class LoanLimitExceededException extends RuntimeException {

    public LoanLimitExceededException(String message) {
        super(message);
    }
}
