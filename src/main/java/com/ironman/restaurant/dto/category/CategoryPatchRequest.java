package com.ironman.restaurant.dto.category;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Partial update: only non-null fields are applied. */
public record CategoryPatchRequest(
    @Size(min = 1, max = 100) String name,
    @Size(max = 255) String description,
    @Pattern(regexp = "[AI]", message = "must be 'A' (active) or 'I' (inactive)") String status) {}
