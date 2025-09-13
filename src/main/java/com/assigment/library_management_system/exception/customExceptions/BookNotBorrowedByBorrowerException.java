package com.assigment.library_management_system.exception.customExceptions;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class BookNotBorrowedByBorrowerException extends RuntimeException {
    public BookNotBorrowedByBorrowerException(String message) {
        super(message);
    }

  public BookNotBorrowedByBorrowerException(@NotNull(message = "Borrower ID is required")
                                            @Positive(message = "Borrower ID must be positive") Long borrowerId,
                                            @NotNull(message = "Book ID is required")
                                            @Positive(message = "Book ID must be positive") Long bookId) {
  }
}
