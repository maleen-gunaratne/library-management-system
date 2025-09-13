package com.assigment.library_management_system.exception.customExceptions;


public class ValidationException extends LibraryException {
    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}

