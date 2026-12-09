package com.ironman.restaurant.shared.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class SlugGeneratorTest {

  @Test
  void shouldRemoveAccentsAndLowercase() {
    assertEquals("cafe-nandu", SlugGenerator.toSlug("Café Ñandú"));
  }

  @Test
  void shouldCollapseSeparatorsAndTrimDashes() {
    assertEquals("a-b-c", SlugGenerator.toSlug("  A,, b . c- "));
  }

  @Test
  void shouldReturnNull_whenNothingUsableRemains() {
    assertNull(SlugGenerator.toSlug("..."));
    assertNull(SlugGenerator.toSlug(null));
  }
}
