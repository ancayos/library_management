package com.library.loan.domain.repository;

import com.library.loan.domain.model.Loan;

import java.util.Optional;

/**
 * Output port describing how the domain persists and retrieves loans,
 * without any commitment to a specific storage technology.
 */
public interface LoanRepository {

    Optional<Loan> findById(String loanId);

    void save(Loan loan);

    long countActiveLoansByMember(String memberId);
}
