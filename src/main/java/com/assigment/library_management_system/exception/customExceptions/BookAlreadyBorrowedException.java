package com.assigment.library_management_system.exception.customExceptions;

public  class BookAlreadyBorrowedException extends BusinessRuleViolationException {
  public BookAlreadyBorrowedException(Long bookId) {
    super("Book with ID " + bookId + " is already borrowed by another member");
  }
}
