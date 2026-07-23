package com.library.loan.domain.exception;

/**
 * Thrown when a loan has already reached the maximum number of
 * allowed renewals defined by the loan policy.
 */
public class RenewalLimitExceededException extends RuntimeException {

    public RenewalLimitExceededException(String message) {
        super(message);
    }
}
