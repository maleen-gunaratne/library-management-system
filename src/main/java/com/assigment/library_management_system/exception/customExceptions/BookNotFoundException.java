package com.assigment.library_management_system.exception.customExceptions;

    public  class BookNotFoundException extends ResourceNotFoundException {
        public BookNotFoundException(Long bookId) {
            super("Book not found with ID: " + bookId);
        }
    }
