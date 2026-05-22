package com.library.model;

/**
 * Library member who can borrow books.
 * Extends {@link Person} — demonstrates inheritance from the abstract base class.
 */
public class Member extends Person {

    // Maximum active loans allowed per member (business rule)
    public static final int DEFAULT_BORROW_LIMIT = 3;

    private final int borrowLimit;
    private int activeLoanCount;

    public Member(String id, String name, String email) {
        this(id, name, email, DEFAULT_BORROW_LIMIT);
    }

    public Member(String id, String name, String email, int borrowLimit) {
        super(id, name, email);
        if (borrowLimit < 1) {
            throw new IllegalArgumentException("borrowLimit must be at least 1");
        }
        this.borrowLimit = borrowLimit;
        this.activeLoanCount = 0;
    }

    @Override
    public String getRole() {
        return "Member";
    }

    public int getBorrowLimit() {
        return borrowLimit;
    }

    public int getActiveLoanCount() {
        return activeLoanCount;
    }

    /** @return true if member can borrow another book */
    public boolean canBorrow() {
        return activeLoanCount < borrowLimit;
    }

    public void incrementLoans() {
        activeLoanCount++;
    }

    public void decrementLoans() {
        if (activeLoanCount > 0) {
            activeLoanCount--;
        }
    }

    @Override
    public String toString() {
        return String.format("Member{id='%s', name='%s', loans=%d/%d}",
                id, name, activeLoanCount, borrowLimit);
    }
}
