package com.assigment.library_management_system.exception.customExceptions;

public class DuplicateEmailException extends BusinessRuleViolationException {
    public DuplicateEmailException(String message) {
        super(message);
    }
}
