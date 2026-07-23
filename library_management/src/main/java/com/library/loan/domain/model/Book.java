package com.library.loan.domain.model;

import com.library.loan.domain.exception.BookNotAvailableException;

/**
 * Pure domain entity representing a catalog book and the copies
 * available for loan. Contains no framework or persistence concerns.
 */
public class Book {

    private final String isbn;
    private final String title;
    private final String author;
    private final int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author, int totalCopies) {
        if (isbn == null) {
            throw new IllegalArgumentException("ISBN must not be null");
        }
        if (isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN must not be blank");
        }
        if (title == null) {
            throw new IllegalArgumentException("Title must not be null");
        }
        if (title.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        if (totalCopies <= 0) {
            throw new IllegalArgumentException("Total copies must be greater than zero");
        }

        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    /**
     * Reserves one copy of the book for a new loan.
     *
     * @throws BookNotAvailableException if there are no available copies left.
     */
    public void checkOutCopy() {
        if (availableCopies <= 0) {
            throw new BookNotAvailableException("No available copies for book: " + title);
        }
        availableCopies--;
    }

    /**
     * Releases one copy of the book back into the catalog after a return.
     * The available count never exceeds the total number of copies owned.
     */
    public void returnCopy() {
        if (availableCopies < totalCopies) {
            availableCopies++;
        }
    }

    public boolean hasAvailableCopies() {
        return availableCopies > 0;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }
}
