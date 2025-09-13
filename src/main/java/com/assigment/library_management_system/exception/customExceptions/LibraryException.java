package com.assigment.library_management_system.exception.customExceptions;

/**
 * Base exception class for all library-related exceptions.
 */
public abstract class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}

