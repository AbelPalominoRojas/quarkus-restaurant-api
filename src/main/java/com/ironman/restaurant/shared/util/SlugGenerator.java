package com.ironman.restaurant.shared.util;

import java.text.Normalizer;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SlugGenerator {

  /** Converts free text into a URL-friendly key, or {@code null} when nothing usable remains. */
  public static String toSlug(String value) {
    if (value == null) {
      return null;
    }

    var slug =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("(^-+|-+$)", "");

    return slug.isEmpty() ? null : slug;
  }
}
