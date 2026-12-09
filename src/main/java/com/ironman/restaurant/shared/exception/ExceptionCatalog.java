package com.ironman.restaurant.shared.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ExceptionCatalog {
  UNEXPECTED_ERROR(
      "We could not process your request. Please try again later.",
      ExceptionType.INTERNAL_SERVER_ERROR),
  DATA_RETRIEVAL_ERROR(
      "We could not retrieve the requested information. Please try again later.",
      ExceptionType.INTERNAL_SERVER_ERROR),
  DATA_PERSISTENCE_ERROR(
      "We could not save the information. Please try again later.",
      ExceptionType.INTERNAL_SERVER_ERROR),
  CATEGORY_NOT_FOUND("Category '%s' was not found.", ExceptionType.NOT_FOUND),
  CATEGORY_NAME_ALREADY_EXISTS("Category '%s' already exists.", ExceptionType.CONFLICT);

  private final String message;
  private final ExceptionType exceptionType;

  public ApplicationException buildException(Object... args) {
    String formattedMessage = formatMessage(args);

    return ApplicationException.builder()
        .exceptionType(exceptionType)
        .message(formattedMessage)
        .build();
  }

  public String formatMessage(Object... args) {
    if (args == null || args.length == 0) {
      return message;
    }

    return message.formatted(args);
  }
}
