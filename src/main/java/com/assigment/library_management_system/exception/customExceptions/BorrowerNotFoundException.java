package com.assigment.library_management_system.exception.customExceptions;

/**
 * Exception thrown when a borrower is not found.
 */
public  class BorrowerNotFoundException extends ResourceNotFoundException {
    public BorrowerNotFoundException(Long borrowerId) {
        super("Borrower not found with ID: " + borrowerId);
    }

    public BorrowerNotFoundException(String email) {
        super("Borrower not found with email: " + email);
    }
}
