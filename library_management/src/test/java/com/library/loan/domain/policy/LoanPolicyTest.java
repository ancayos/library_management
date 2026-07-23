package com.library.loan.domain.policy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanPolicyTest {

    @Test
    @DisplayName("Creates a policy with valid data")
    void constructor_validData_createsPolicy() {
        // Arrange
        BigDecimal dailyFine = new BigDecimal("0.50");

        // Act
        LoanPolicy policy = new LoanPolicy(14, 2, dailyFine);

        // Assert
        assertEquals(14, policy.getLoanDurationDays());
        assertEquals(2, policy.getMaxRenewals());
        assertEquals(dailyFine, policy.getDailyFineAmount());
    }

    @Test
    @DisplayName("Rejects zero or negative loan duration")
    void constructor_nonPositiveLoanDuration_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class, () -> new LoanPolicy(0, 2, BigDecimal.ONE));
    }

    @Test
    @DisplayName("Rejects a negative max renewals value")
    void constructor_negativeMaxRenewals_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class, () -> new LoanPolicy(14, -1, BigDecimal.ONE));
    }

    @Test
    @DisplayName("Rejects a null daily fine amount")
    void constructor_nullDailyFineAmount_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class, () -> new LoanPolicy(14, 2, null));
    }

    @Test
    @DisplayName("Rejects a negative daily fine amount")
    void constructor_negativeDailyFineAmount_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class,
                () -> new LoanPolicy(14, 2, new BigDecimal("-0.50")));
    }

    @Test
    @DisplayName("isOverdue returns true when current date is after due date")
    void isOverdue_currentDateAfterDueDate_returnsTrue() {
        // Arrange
        LoanPolicy policy = new LoanPolicy(14, 2, BigDecimal.ONE);
        LocalDate dueDate = LocalDate.of(2026, 1, 10);
        LocalDate currentDate = LocalDate.of(2026, 1, 11);

        // Act
        boolean result = policy.isOverdue(dueDate, currentDate);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("isOverdue returns false when current date is on or before due date")
    void isOverdue_currentDateOnOrBeforeDueDate_returnsFalse() {
        // Arrange
        LoanPolicy policy = new LoanPolicy(14, 2, BigDecimal.ONE);
        LocalDate dueDate = LocalDate.of(2026, 1, 10);
        LocalDate currentDate = LocalDate.of(2026, 1, 10);

        // Act
        boolean result = policy.isOverdue(dueDate, currentDate);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("canRenew returns true when renewal count is below the maximum")
    void canRenew_belowMaximum_returnsTrue() {
        // Arrange
        LoanPolicy policy = new LoanPolicy(14, 2, BigDecimal.ONE);

        // Act
        boolean result = policy.canRenew(1);

        // Assert
        assertTrue(result);
    }

    @Test
    @DisplayName("canRenew returns false when renewal count reached the maximum")
    void canRenew_atMaximum_returnsFalse() {
        // Arrange
        LoanPolicy policy = new LoanPolicy(14, 2, BigDecimal.ONE);

        // Act
        boolean result = policy.canRenew(2);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("calculateFine returns zero when the book is returned on or before the due date")
    void calculateFine_returnedOnTime_returnsZero() {
        // Arrange
        LoanPolicy policy = new LoanPolicy(14, 2, new BigDecimal("1.00"));
        LocalDate dueDate = LocalDate.of(2026, 1, 10);
        LocalDate returnDate = LocalDate.of(2026, 1, 10);

        // Act
        BigDecimal fine = policy.calculateFine(dueDate, returnDate);

        // Assert
        assertEquals(0, BigDecimal.ZERO.compareTo(fine));
    }

    @Test
    @DisplayName("calculateFine returns the accumulated amount when the book is returned late")
    void calculateFine_returnedLate_returnsAccumulatedFine() {
        // Arrange
        LoanPolicy policy = new LoanPolicy(14, 2, new BigDecimal("1.00"));
        LocalDate dueDate = LocalDate.of(2026, 1, 10);
        LocalDate returnDate = LocalDate.of(2026, 1, 13);

        // Act
        BigDecimal fine = policy.calculateFine(dueDate, returnDate);

        // Assert
        assertEquals(0, new BigDecimal("3.00").compareTo(fine));
    }
}
