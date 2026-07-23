package com.library.loan.domain.model;

import com.library.loan.domain.exception.OverdueLoanException;
import com.library.loan.domain.exception.RenewalLimitExceededException;
import com.library.loan.domain.policy.LoanPolicy;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Pure domain entity representing a single book loan and its
 * lifecycle: creation, renewal and return. All business rules are
 * delegated to the injected {@link LoanPolicy}, keeping this class
 * free of external configuration concerns.
 */
public class Loan {

    private final String loanId;
    private final Book book;
    private final Member member;
    private final LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status;
    private int renewalCount;

    public Loan(String loanId, Book book, Member member, LocalDate loanDate, LoanPolicy policy) {
        if (loanId == null) {
            throw new IllegalArgumentException("Loan id must not be null");
        }
        if (loanId.isBlank()) {
            throw new IllegalArgumentException("Loan id must not be blank");
        }
        if (book == null) {
            throw new IllegalArgumentException("Book must not be null");
        }
        if (member == null) {
            throw new IllegalArgumentException("Member must not be null");
        }
        if (loanDate == null) {
            throw new IllegalArgumentException("Loan date must not be null");
        }
        if (policy == null) {
            throw new IllegalArgumentException("Loan policy must not be null");
        }

        this.loanId = loanId;
        this.book = book;
        this.member = member;
        this.loanDate = loanDate;
        this.dueDate = loanDate.plusDays(policy.getLoanDurationDays());
        this.status = LoanStatus.ACTIVE;
        this.renewalCount = 0;
    }

    /**
     * Extends the due date of this loan according to the policy.
     *
     * @throws IllegalStateException        if the loan is not active.
     * @throws OverdueLoanException         if the loan is currently overdue.
     * @throws RenewalLimitExceededException if the renewal limit has been reached.
     */
    public void renew(LocalDate currentDate, LoanPolicy policy) {
        if (status != LoanStatus.ACTIVE) {
            throw new IllegalStateException("Only active loans can be renewed: " + loanId);
        }
        if (policy.isOverdue(dueDate, currentDate)) {
            throw new OverdueLoanException("Cannot renew an overdue loan: " + loanId);
        }
        if (!policy.canRenew(renewalCount)) {
            throw new RenewalLimitExceededException("Renewal limit reached for loan: " + loanId);
        }

        this.dueDate = dueDate.plusDays(policy.getLoanDurationDays());
        this.renewalCount++;
    }

    /**
     * Marks this loan as returned, releases the book copy and
     * calculates the fine owed, if any.
     *
     * @return the fine amount, or {@link BigDecimal#ZERO} if returned on time.
     * @throws IllegalStateException   if the loan was already returned.
     * @throws IllegalArgumentException if the return date is null.
     */
    public BigDecimal returnBook(LocalDate returnDate, LoanPolicy policy) {
        if (status == LoanStatus.RETURNED) {
            throw new IllegalStateException("Loan already returned: " + loanId);
        }
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date must not be null");
        }

        this.returnDate = returnDate;
        this.status = LoanStatus.RETURNED;

        BigDecimal fine = policy.calculateFine(dueDate, returnDate);
        book.returnCopy();
        return fine;
    }

    /**
     * A loan is considered overdue only while it is still active and
     * the current date is past its due date.
     */
    public boolean isOverdue(LocalDate currentDate, LoanPolicy policy) {
        if (status != LoanStatus.ACTIVE) {
            return false;
        }
        return policy.isOverdue(dueDate, currentDate);
    }

    public String getLoanId() {
        return loanId;
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public int getRenewalCount() {
        return renewalCount;
    }
}
