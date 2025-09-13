package com.assigment.library_management_system.exception.customExceptions;

public class InvalidBookDataException extends BusinessRuleViolationException {
  public InvalidBookDataException(String message) {
    super(message);
  }
}
