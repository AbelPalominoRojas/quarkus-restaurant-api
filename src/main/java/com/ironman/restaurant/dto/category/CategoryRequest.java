package com.ironman.restaurant.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
    @NotBlank @Size(max = 100) @Pattern(regexp = CategoryRequest.TEXT_PATTERN) String name,
    @Size(max = 255) @Pattern(regexp = CategoryRequest.TEXT_PATTERN) String description) {

  /** Letters (any language), digits, space and . , ' ´ - (hyphen last so it is not a range). */
  static final String TEXT_PATTERN = "^[\\p{L}0-9 .,'´-]+$";
}
