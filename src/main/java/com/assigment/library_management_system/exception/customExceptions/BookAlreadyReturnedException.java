package com.assigment.library_management_system.exception.customExceptions;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class BookAlreadyReturnedException extends RuntimeException {
    public BookAlreadyReturnedException(@NotNull(message = "Book ID is required") @Positive(message = "Book ID must be positive") Long message) {
        super(String.valueOf(message));
    }
}
