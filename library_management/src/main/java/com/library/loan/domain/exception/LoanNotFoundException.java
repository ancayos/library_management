package com.library.loan.domain.exception;

/**
 * Thrown when a loan identifier does not correspond to any
 * existing loan in the repository.
 */
public class LoanNotFoundException extends RuntimeException {

    public LoanNotFoundException(String message) {
        super(message);
    }
}
