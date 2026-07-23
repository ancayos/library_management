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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Domain service orchestrating loan use cases. It depends exclusively
 * on domain ports ({@link BookRepository}, {@link LoanRepository}) and
 * a pure {@link LoanPolicy}, all injected through the constructor.
 * It has no knowledge of any framework or persistence technology.
 */
public class LoanService {

    private static final int MAX_ACTIVE_LOANS_PER_MEMBER = 3;

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final LoanPolicy loanPolicy;

    public LoanService(BookRepository bookRepository, LoanRepository loanRepository, LoanPolicy loanPolicy) {
        this.bookRepository = Objects.requireNonNull(bookRepository, "Book repository must not be null");
        this.loanRepository = Objects.requireNonNull(loanRepository, "Loan repository must not be null");
        this.loanPolicy = Objects.requireNonNull(loanPolicy, "Loan policy must not be null");
    }

    /**
     * Creates a new loan for the given member and book, enforcing the
     * active-member rule, the per-member active loan limit and book
     * availability.
     */
    public Loan createLoan(String loanId, Member member, String isbn, LocalDate loanDate) {
        if (!member.isActive()) {
            throw new InactiveMemberException("Member is not active: " + member.getMemberId());
        }

        long activeLoans = loanRepository.countActiveLoansByMember(member.getMemberId());
        if (activeLoans >= MAX_ACTIVE_LOANS_PER_MEMBER) {
            throw new LoanLimitExceededException(
                    "Member has reached the maximum number of active loans: " + member.getMemberId());
        }

        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotAvailableException("Book not found for ISBN: " + isbn));

        book.checkOutCopy();

        Loan loan = new Loan(loanId, book, member, loanDate, loanPolicy);

        bookRepository.save(book);
        loanRepository.save(loan);

        return loan;
    }

    /**
     * Renews an existing loan, delegating the business rules to the
     * {@link Loan} entity itself.
     */
    public void renewLoan(String loanId, LocalDate currentDate) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + loanId));

        loan.renew(currentDate, loanPolicy);

        loanRepository.save(loan);
    }

    /**
     * Registers the return of a loan, calculates any applicable fine
     * and persists the updated book and loan state.
     *
     * @return the fine amount owed for the return.
     */
    public BigDecimal returnLoan(String loanId, LocalDate returnDate) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + loanId));

        BigDecimal fine = loan.returnBook(returnDate, loanPolicy);

        bookRepository.save(loan.getBook());
        loanRepository.save(loan);

        return fine;
    }
}
