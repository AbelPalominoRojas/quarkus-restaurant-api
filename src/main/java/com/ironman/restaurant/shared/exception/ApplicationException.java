package com.ironman.restaurant.shared.exception;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApplicationException extends RuntimeException {
  private String message;
  private ExceptionType exceptionType;
}
