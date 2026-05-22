package com.library.exception;

/**
 * Thrown when a member tries to borrow more books than their allowed limit.
 */
public class MemberLimitExceededException extends LibraryException {

    public MemberLimitExceededException(String message) {
        super(message);
    }
}
