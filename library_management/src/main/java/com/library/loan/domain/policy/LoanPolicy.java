package com.library.loan.domain.policy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Pure domain policy encapsulating the business rules that govern
 * loan duration, renewal eligibility and overdue fine calculation.
 * It has no dependency on frameworks, persistence or the loan entity itself.
 */
public class LoanPolicy {

    private final int loanDurationDays;
    private final int maxRenewals;
    private final BigDecimal dailyFineAmount;

    public LoanPolicy(int loanDurationDays, int maxRenewals, BigDecimal dailyFineAmount) {
        if (loanDurationDays <= 0) {
            throw new IllegalArgumentException("Loan duration days must be greater than zero");
        }
        if (maxRenewals < 0) {
            throw new IllegalArgumentException("Max renewals must not be negative");
        }
        if (dailyFineAmount == null) {
            throw new IllegalArgumentException("Daily fine amount must not be null");
        }
        if (dailyFineAmount.signum() < 0) {
            throw new IllegalArgumentException("Daily fine amount must not be negative");
        }

        this.loanDurationDays = loanDurationDays;
        this.maxRenewals = maxRenewals;
        this.dailyFineAmount = dailyFineAmount;
    }

    /**
     * A loan is overdue when the current date is strictly after the due date.
     */
    public boolean isOverdue(LocalDate dueDate, LocalDate currentDate) {
        return currentDate.isAfter(dueDate);
    }

    /**
     * A loan can be renewed while its current renewal count has not
     * yet reached the maximum allowed by this policy.
     */
    public boolean canRenew(int currentRenewalCount) {
        return currentRenewalCount < maxRenewals;
    }

    /**
     * Calculates the fine owed for a return. Returns zero when the
     * book was returned on or before the due date.
     */
    public BigDecimal calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (!returnDate.isAfter(dueDate)) {
            return BigDecimal.ZERO;
        }
        long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
        return dailyFineAmount.multiply(BigDecimal.valueOf(overdueDays));
    }

    public int getLoanDurationDays() {
        return loanDurationDays;
    }

    public int getMaxRenewals() {
        return maxRenewals;
    }

    public BigDecimal getDailyFineAmount() {
        return dailyFineAmount;
    }
}
