package com.ironman.restaurant.exception;

public abstract sealed class DomainException extends RuntimeException
    permits ResourceNotFoundException, DuplicateResourceException {

  protected DomainException(String message) {
    super(message);
  }
}
