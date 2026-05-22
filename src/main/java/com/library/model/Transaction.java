package com.library.model;

import com.library.exception.InvalidFineException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

/**
 * Records a single borrow/return cycle for one book copy and one member.
 * Contains an INNER CLASS {@link FineCalculator} for overdue fine logic (encapsulation).
 */
public class Transaction {

    // Fine per overdue day (currency units — e.g. rupees/dollars)
    public static final double FINE_PER_DAY = 5.0;

    // Standard loan period in days
    public static final int LOAN_PERIOD_DAYS = 14;

    private final String transactionId;
    private final String isbn;
    private final String bookTitle;
    private final String memberId;
    private final String memberName;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;

    private LocalDate returnDate;
    private double fineAmount;
    private boolean returned;
    private String processedByLibrarianId;

    public Transaction(Book book, Member member, LocalDate borrowDate) {
        this.transactionId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.isbn = book.getIsbn();
        this.bookTitle = book.getTitle();
        this.memberId = member.getId();
        this.memberName = member.getName();
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(LOAN_PERIOD_DAYS);
        this.fineAmount = 0.0;
        this.returned = false;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public boolean isReturned() {
        return returned;
    }

    public String getProcessedByLibrarianId() {
        return processedByLibrarianId;
    }

    // Closes the transaction, computes fine via inner class, and marks as returned
    public void completeReturn(LocalDate actualReturnDate, String librarianId) throws InvalidFineException {
        if (returned) {
            throw new IllegalStateException("Transaction already returned: " + transactionId);
        }
        if (actualReturnDate == null) {
            throw new IllegalArgumentException("Return date cannot be null");
        }
        if (actualReturnDate.isBefore(borrowDate)) {
            throw new IllegalArgumentException("Return date cannot be before borrow date");
        }
        if (librarianId == null || librarianId.trim().isEmpty()) {
            throw new IllegalArgumentException("Librarian ID is required to process return");
        }

        FineCalculator calculator = new FineCalculator(dueDate, FINE_PER_DAY);
        this.fineAmount = calculator.calculate(actualReturnDate);
        this.returnDate = actualReturnDate;
        this.processedByLibrarianId = librarianId;
        this.returned = true;
    }

    public long getOverdueDays() {
        if (returnDate == null) {
            return 0;
        }
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, returnDate));
    }

    @Override
    public String toString() {
        if (!returned) {
            return String.format("Transaction[%s] %s → %s | borrowed %s, due %s (ACTIVE)",
                    transactionId, bookTitle, memberName, borrowDate, dueDate);
        }
        return String.format("Transaction[%s] %s → %s | returned %s, fine=%.2f",
                transactionId, bookTitle, memberName, returnDate, fineAmount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Transaction)) {
            return false;
        }
        Transaction that = (Transaction) o;
        return Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }

    // -------------------------------------------------------------------------
    // INNER CLASS: FineCalculator
    // Encapsulates fine rules inside Transaction — only Transaction needs this logic.
    // -------------------------------------------------------------------------

    /**
     * Non-static inner class tied to a specific loan's due date and rate.
     * Demonstrates INNER CLASS usage for cohesive, transaction-scoped behavior.
     */
    public class FineCalculator {

        private final LocalDate dueDate;
        private final double ratePerDay;

        public FineCalculator(LocalDate dueDate, double ratePerDay) {
            this.dueDate = dueDate;
            this.ratePerDay = ratePerDay;
        }

        /**
         * Calculates overdue fine with validation.
         *
         * @param returnDate actual return date (must not be null, not before borrow)
         * @return fine amount (0 if returned on or before due date)
         */
        public double calculate(LocalDate returnDate) throws InvalidFineException {
            validate(returnDate);

            long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
            if (overdueDays <= 0) {
                return 0.0;
            }

            double fine = overdueDays * ratePerDay;
            if (fine < 0) {
                throw new InvalidFineException("Computed fine cannot be negative");
            }
            return fine;
        }

        private void validate(LocalDate returnDate) throws InvalidFineException {
            if (returnDate == null) {
                throw new InvalidFineException("Return date is required for fine calculation");
            }
            if (returnDate.isBefore(Transaction.this.borrowDate)) {
                throw new InvalidFineException(
                        "Return date " + returnDate + " cannot be before borrow date " + borrowDate);
            }
            if (ratePerDay < 0) {
                throw new InvalidFineException("Fine rate per day cannot be negative");
            }
        }

        public String getSummary(LocalDate returnDate) throws InvalidFineException {
            double fine = calculate(returnDate);
            long days = Math.max(0, ChronoUnit.DAYS.between(dueDate, returnDate));
            return String.format("Overdue days: %d, rate: %.2f/day, fine: %.2f", days, ratePerDay, fine);
        }
    }
}
