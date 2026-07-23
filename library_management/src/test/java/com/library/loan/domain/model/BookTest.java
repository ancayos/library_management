package com.library.loan.domain.model;

import com.library.loan.domain.exception.BookNotAvailableException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookTest {

    @Test
    @DisplayName("Creates a book with available copies equal to total copies")
    void constructor_validData_createsBookWithFullAvailability() {
        // Arrange
        String isbn = "978-3-16-148410-0";

        // Act
        Book book = new Book(isbn, "Clean Architecture", "Robert C. Martin", 5);

        // Assert
        assertEquals(isbn, book.getIsbn());
        assertEquals("Clean Architecture", book.getTitle());
        assertEquals("Robert C. Martin", book.getAuthor());
        assertEquals(5, book.getTotalCopies());
        assertEquals(5, book.getAvailableCopies());
    }

    @Test
    @DisplayName("Rejects a null ISBN")
    void constructor_nullIsbn_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> new Book(null, "Clean Architecture", "Robert C. Martin", 5));
    }

    @Test
    @DisplayName("Rejects a blank ISBN")
    void constructor_blankIsbn_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> new Book("   ", "Clean Architecture", "Robert C. Martin", 5));
    }

    @Test
    @DisplayName("Rejects a null title")
    void constructor_nullTitle_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> new Book("978-3-16-148410-0", null, "Robert C. Martin", 5));
    }

    @Test
    @DisplayName("Rejects a blank title")
    void constructor_blankTitle_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> new Book("978-3-16-148410-0", "   ", "Robert C. Martin", 5));
    }

    @Test
    @DisplayName("Rejects zero or negative total copies")
    void constructor_nonPositiveTotalCopies_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> new Book("978-3-16-148410-0", "Clean Architecture", "Robert C. Martin", 0));
    }

    @Test
    @DisplayName("Checking out a copy decreases available copies by one")
    void checkOutCopy_availableCopies_decreasesCount() {
        // Arrange
        Book book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 2);

        // Act
        book.checkOutCopy();

        // Assert
        assertEquals(1, book.getAvailableCopies());
    }

    @Test
    @DisplayName("Checking out a copy with none available throws BookNotAvailableException")
    void checkOutCopy_noAvailableCopies_throwsBookNotAvailableException() {
        // Arrange
        Book book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 1);
        book.checkOutCopy();

        // Act / Assert
        assertThrows(BookNotAvailableException.class, book::checkOutCopy);
    }

    @Test
    @DisplayName("Returning a copy increases available copies when below total")
    void returnCopy_belowTotal_increasesAvailableCopies() {
        // Arrange
        Book book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 2);
        book.checkOutCopy();

        // Act
        book.returnCopy();

        // Assert
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    @DisplayName("Returning a copy never exceeds total copies")
    void returnCopy_atTotal_doesNotExceedTotalCopies() {
        // Arrange
        Book book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 2);

        // Act
        book.returnCopy();

        // Assert
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    @DisplayName("hasAvailableCopies returns true when copies remain")
    void hasAvailableCopies_withCopies_returnsTrue() {
        // Arrange
        Book book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 1);

        // Act
        boolean result = book.hasAvailableCopies();

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("hasAvailableCopies returns false when no copies remain")
    void hasAvailableCopies_withoutCopies_returnsFalse() {
        // Arrange
        Book book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 1);
        book.checkOutCopy();

        // Act
        boolean result = book.hasAvailableCopies();

        // Assert
        assertFalse(result);
    }
}
