package com.library.exception;

/**
 * Thrown when a member ID does not exist in the system.
 */
public class MemberNotFoundException extends LibraryException {

    public MemberNotFoundException(String message) {
        super(message);
    }
}
