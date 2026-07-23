package com.library.loan.domain.service;

import com.library.loan.domain.exception.BookNotAvailableException;
import com.library.loan.domain.exception.InactiveMemberException;
import com.library.loan.domain.exception.LoanLimitExceededException;
import com.library.loan.domain.exception.LoanNotFoundException;
import com.library.loan.domain.model.Book;
import com.library.loan.domain.model.Loan;
import com.library.loan.domain.model.Member;
import com.library.loan.domain.policy.LoanPolicy;
import com.library.loan.domain.repository.BookRepository;
import com.library.loan.domain.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private LoanRepository loanRepository;

    private LoanPolicy loanPolicy;
    private LoanService loanService;
    private Member member;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        // Arrange (shared fixtures, real pure objects; only ports are mocked)
        loanPolicy = new LoanPolicy(14, 2, new BigDecimal("1.00"));
        loanService = new LoanService(bookRepository, loanRepository, loanPolicy);
        member = new Member("M-001", "Ada Lovelace");
        today = LocalDate.of(2026, 1, 1);
    }

    @Test
    @DisplayName("createLoan with an available book and eligible member returns an active loan")
    void createLoan_happyPath_returnsActiveLoanAndPersistsChanges() {
        // Arrange
        Book book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 1);
        when(loanRepository.countActiveLoansByMember(member.getMemberId())).thenReturn(0L);
        when(bookRepository.findByIsbn("978-1")).thenReturn(Optional.of(book));

        // Act
        Loan loan = loanService.createLoan("L-001", member, "978-1", today);

        // Assert
        assertEquals("L-001", loan.getLoanId());
        assertEquals(0, book.getAvailableCopies());
        verify(bookRepository).save(book);
        verify(loanRepository).save(loan);
    }

    @Test
    @DisplayName("createLoan for an inactive member throws InactiveMemberException")
    void createLoan_inactiveMember_throwsInactiveMemberException() {
        // Arrange
        member.deactivate();

        // Act / Assert
        assertThrows(InactiveMemberException.class,
                () -> loanService.createLoan("L-001", member, "978-1", today));
        verify(loanRepository, never()).save(any());
    }

    @Test
    @DisplayName("createLoan when the member reached the active loan limit throws LoanLimitExceededException")
    void createLoan_memberAtLoanLimit_throwsLoanLimitExceededException() {
        // Arrange
        when(loanRepository.countActiveLoansByMember(member.getMemberId())).thenReturn(3L);

        // Act / Assert
        assertThrows(LoanLimitExceededException.class,
                () -> loanService.createLoan("L-001", member, "978-1", today));
        verify(bookRepository, never()).findByIsbn(any());
    }

    @Test
    @DisplayName("createLoan for an unknown ISBN throws BookNotAvailableException")
    void createLoan_bookNotFound_throwsBookNotAvailableException() {
        // Arrange
        when(loanRepository.countActiveLoansByMember(member.getMemberId())).thenReturn(0L);
        when(bookRepository.findByIsbn("000-0")).thenReturn(Optional.empty());

        // Act / Assert
        assertThrows(BookNotAvailableException.class,
                () -> loanService.createLoan("L-001", member, "000-0", today));
    }

    @Test
    @DisplayName("createLoan for a book with no available copies throws BookNotAvailableException")
    void createLoan_bookWithoutCopies_throwsBookNotAvailableException() {
        // Arrange
        Book book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 1);
        book.checkOutCopy();
        when(loanRepository.countActiveLoansByMember(member.getMemberId())).thenReturn(0L);
        when(bookRepository.findByIsbn("978-1")).thenReturn(Optional.of(book));

        // Act / Assert
        assertThrows(BookNotAvailableException.class,
                () -> loanService.createLoan("L-001", member, "978-1", today));
        verify(loanRepository, never()).save(any());
    }

    @Test
    @DisplayName("renewLoan delegates to the found loan and persists the new state")
    void renewLoan_existingLoan_delegatesRenewalAndPersists() {
        // Arrange
        Book book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 1);
        Loan loan = new Loan("L-001", book, member, today, loanPolicy);
        when(loanRepository.findById("L-001")).thenReturn(Optional.of(loan));

        // Act
        loanService.renewLoan("L-001", today.plusDays(1));

        // Assert
        assertEquals(1, loan.getRenewalCount());
        verify(loanRepository, times(1)).save(loan);
    }

    @Test
    @DisplayName("renewLoan for an unknown id throws LoanNotFoundException")
    void renewLoan_unknownId_throwsLoanNotFoundException() {
        // Arrange
        when(loanRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        // Act / Assert
        assertThrows(LoanNotFoundException.class,
                () -> loanService.renewLoan("UNKNOWN", today));
    }

    @Test
    @DisplayName("returnLoan delegates to the found loan and returns the calculated fine")
    void returnLoan_existingLoan_returnsFineAndPersistsChanges() {
        // Arrange
        Book book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 1);
        Loan loan = new Loan("L-001", book, member, today, loanPolicy);
        book.checkOutCopy();
        when(loanRepository.findById("L-001")).thenReturn(Optional.of(loan));
        LocalDate lateReturnDate = loan.getDueDate().plusDays(2);

        // Act
        BigDecimal fine = loanService.returnLoan("L-001", lateReturnDate);

        // Assert
        assertEquals(0, new BigDecimal("2.00").compareTo(fine));
        verify(bookRepository).save(book);
        verify(loanRepository).save(loan);
    }

    @Test
    @DisplayName("returnLoan for an unknown id throws LoanNotFoundException")
    void returnLoan_unknownId_throwsLoanNotFoundException() {
        // Arrange
        when(loanRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        // Act / Assert
        assertThrows(LoanNotFoundException.class,
                () -> loanService.returnLoan("UNKNOWN", today));
    }
}
