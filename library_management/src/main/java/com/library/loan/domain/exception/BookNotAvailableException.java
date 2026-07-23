package com.library.loan.domain.exception;

/**
 * Thrown when a book has no available copies to be checked out,
 * or when the requested book does not exist in the catalog.
 */
public class BookNotAvailableException extends RuntimeException {

    public BookNotAvailableException(String message) {
        super(message);
    }
}
