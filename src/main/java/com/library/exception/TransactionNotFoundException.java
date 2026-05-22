package com.library.exception;

/**
 * Thrown when a transaction ID is invalid or the loan was already closed.
 */
public class TransactionNotFoundException extends LibraryException {

    public TransactionNotFoundException(String message) {
        super(message);
    }
}
