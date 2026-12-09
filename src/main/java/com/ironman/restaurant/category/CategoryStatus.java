package com.ironman.restaurant.category;

import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CategoryStatus {
  ENABLED("A"),
  DISABLED("E");

  private final String code;

  public static CategoryStatus fromCode(String code) {
    return Arrays.stream(values())
        .filter(status -> status.code.equals(code))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown category status: " + code));
  }
}
