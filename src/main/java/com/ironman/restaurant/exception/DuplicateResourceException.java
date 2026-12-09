package com.ironman.restaurant.exception;

public final class DuplicateResourceException extends DomainException {

  public DuplicateResourceException(String resource, String field, Object value) {
    super("%s with %s '%s' already exists".formatted(resource, field, value));
  }
}
