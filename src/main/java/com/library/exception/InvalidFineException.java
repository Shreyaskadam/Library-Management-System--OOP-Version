package com.library.exception;

/**
 * Thrown when fine calculation receives invalid dates or negative amounts.
 */
public class InvalidFineException extends LibraryException {

    public InvalidFineException(String message) {
        super(message);
    }
}
