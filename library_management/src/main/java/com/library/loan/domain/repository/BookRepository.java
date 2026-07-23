package com.library.loan.domain.repository;

import com.library.loan.domain.model.Book;

import java.util.Optional;

/**
 * Output port describing how the domain persists and retrieves books,
 * without any commitment to a specific storage technology.
 * Infrastructure adapters (JPA, JDBC, in-memory, etc.) implement this
 * interface in later milestones.
 */
public interface BookRepository {

    Optional<Book> findByIsbn(String isbn);

    void save(Book book);
}
