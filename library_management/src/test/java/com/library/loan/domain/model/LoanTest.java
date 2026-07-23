package com.library.loan.domain.model;

import com.library.loan.domain.exception.OverdueLoanException;
import com.library.loan.domain.exception.RenewalLimitExceededException;
import com.library.loan.domain.policy.LoanPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanTest {

    private Book book;
    private Member member;
    private LoanPolicy policy;
    private LocalDate loanDate;

    @BeforeEach
    void setUp() {
        // Arrange (shared fixtures)
        book = new Book("978-1", "Domain-Driven Design", "Eric Evans", 2);
        member = new Member("M-001", "Ada Lovelace");
        policy = new LoanPolicy(10, 1, new BigDecimal("1.00"));
        loanDate = LocalDate.of(2026, 1, 1);
    }

    @Test
    @DisplayName("Creates an active loan with due date based on the policy duration")
    void constructor_validData_createsActiveLoanWithComputedDueDate() {
        // Act
        Loan loan = new Loan("L-001", book, member, loanDate, policy);

        // Assert
        assertEquals("L-001", loan.getLoanId());
        assertEquals(book, loan.getBook());
        assertEquals(member, loan.getMember());
        assertEquals(loanDate, loan.getLoanDate());
        assertEquals(loanDate.plusDays(10), loan.getDueDate());
        assertEquals(LoanStatus.ACTIVE, loan.getStatus());
        assertEquals(0, loan.getRenewalCount());
    }

    @Test
    @DisplayName("Rejects a null loan id")
    void constructor_nullLoanId_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Loan(null, book, member, loanDate, policy));
    }

    @Test
    @DisplayName("Rejects a blank loan id")
    void constructor_blankLoanId_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Loan("   ", book, member, loanDate, policy));
    }

    @Test
    @DisplayName("Rejects a null book")
    void constructor_nullBook_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Loan("L-001", null, member, loanDate, policy));
    }

    @Test
    @DisplayName("Rejects a null member")
    void constructor_nullMember_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Loan("L-001", book, null, loanDate, policy));
    }

    @Test
    @DisplayName("Rejects a null loan date")
    void constructor_nullLoanDate_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Loan("L-001", book, member, null, policy));
    }

    @Test
    @DisplayName("Rejects a null loan policy")
    void constructor_nullPolicy_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Loan("L-001", book, member, loanDate, null));
    }

    @Test
    @DisplayName("Renewing an active, non-overdue loan within limits extends the due date")
    void renew_activeNonOverdueLoan_extendsDueDateAndIncrementsCount() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);
        LocalDate currentDate = loanDate.plusDays(2);
        LocalDate expectedDueDate = loan.getDueDate().plusDays(10);

        // Act
        loan.renew(currentDate, policy);

        // Assert
        assertEquals(expectedDueDate, loan.getDueDate());
        assertEquals(1, loan.getRenewalCount());
    }

    @Test
    @DisplayName("Renewing a returned loan throws IllegalStateException")
    void renew_returnedLoan_throwsIllegalStateException() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);
        loan.returnBook(loanDate.plusDays(1), policy);

        // Act / Assert
        assertThrows(IllegalStateException.class, () -> loan.renew(loanDate.plusDays(2), policy));
    }

    @Test
    @DisplayName("Renewing an overdue loan throws OverdueLoanException")
    void renew_overdueLoan_throwsOverdueLoanException() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);
        LocalDate afterDueDate = loan.getDueDate().plusDays(1);

        // Act / Assert
        assertThrows(OverdueLoanException.class, () -> loan.renew(afterDueDate, policy));
    }

    @Test
    @DisplayName("Renewing beyond the policy limit throws RenewalLimitExceededException")
    void renew_beyondRenewalLimit_throwsRenewalLimitExceededException() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);
        loan.renew(loanDate.plusDays(1), policy); // consumes the only allowed renewal

        // Act / Assert
        assertThrows(RenewalLimitExceededException.class,
                () -> loan.renew(loanDate.plusDays(2), policy));
    }

    @Test
    @DisplayName("Returning a loan on time yields no fine and releases the book copy")
    void returnBook_onTime_returnsZeroFineAndReleasesCopy() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);
        book.checkOutCopy();
        LocalDate returnDate = loan.getDueDate();

        // Act
        BigDecimal fine = loan.returnBook(returnDate, policy);

        // Assert
        assertEquals(0, BigDecimal.ZERO.compareTo(fine));
        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        assertEquals(returnDate, loan.getReturnDate());
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    @DisplayName("Returning a loan late yields a fine greater than zero")
    void returnBook_late_returnsPositiveFine() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);
        LocalDate returnDate = loan.getDueDate().plusDays(3);

        // Act
        BigDecimal fine = loan.returnBook(returnDate, policy);

        // Assert
        assertEquals(0, new BigDecimal("3.00").compareTo(fine));
    }

    @Test
    @DisplayName("Returning an already returned loan throws IllegalStateException")
    void returnBook_alreadyReturned_throwsIllegalStateException() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);
        loan.returnBook(loanDate.plusDays(1), policy);

        // Act / Assert
        assertThrows(IllegalStateException.class, () -> loan.returnBook(loanDate.plusDays(2), policy));
    }

    @Test
    @DisplayName("Returning a loan with a null return date throws IllegalArgumentException")
    void returnBook_nullReturnDate_throwsIllegalArgumentException() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);

        // Act / Assert
        assertThrows(IllegalArgumentException.class, () -> loan.returnBook(null, policy));
    }

    @Test
    @DisplayName("isOverdue returns false for a returned loan")
    void isOverdue_returnedLoan_returnsFalse() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);
        loan.returnBook(loanDate.plusDays(1), policy);

        // Act
        boolean result = loan.isOverdue(loanDate.plusDays(30), policy);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("isOverdue returns true for an active loan past its due date")
    void isOverdue_activeLoanPastDueDate_returnsTrue() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);
        LocalDate afterDueDate = loan.getDueDate().plusDays(1);

        // Act
        boolean result = loan.isOverdue(afterDueDate, policy);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("isOverdue returns false for an active loan within its due date")
    void isOverdue_activeLoanWithinDueDate_returnsFalse() {
        // Arrange
        Loan loan = new Loan("L-001", book, member, loanDate, policy);

        // Act
        boolean result = loan.isOverdue(loanDate.plusDays(1), policy);

        // Assert
        assertFalse(result);
    }
}
