package com.library.model;

import com.library.exception.BookNotAvailableException;
import com.library.exception.MemberLimitExceededException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.TransactionNotFoundException;

/**
 * Contract for borrow/return operations.
 * {@link com.library.service.LibraryService} implements this interface
 * so callers depend on behavior, not a concrete service class.
 */
public interface Borrowable {

     // Issues a book to a member and records a {@link Transaction}  
    Transaction borrowBook(String isbn, String memberId)
            throws BookNotAvailableException, MemberLimitExceededException, MemberNotFoundException;

     // Returns a borrowed copy and applies fines when overdue
    Transaction returnBook(String transactionId, String librarianId)
            throws BookNotAvailableException, TransactionNotFoundException, MemberNotFoundException;
}
