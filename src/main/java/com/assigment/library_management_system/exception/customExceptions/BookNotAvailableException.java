package com.assigment.library_management_system.exception.customExceptions;

public  class BookNotAvailableException extends BusinessRuleViolationException {
  public BookNotAvailableException(Long bookId) {
    super("Book with ID " + bookId + " is not available for borrowing");
  }
}