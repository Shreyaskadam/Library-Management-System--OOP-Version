package com.library.exception;

/**
 * Thrown when a book has no available copies or is not registered in the catalog.
 */
public class BookNotAvailableException extends LibraryException {

    public BookNotAvailableException(String message) {
        super(message);
    }
}
