package com.ironman.restaurant.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
    @NotBlank @Size(max = 100) @Pattern(regexp = "^[A-Za-z0-9 .,'-ñÑ´]+$") String name,
    @Size(max = 255) @Pattern(regexp = "^[A-Za-z0-9 .,'-ñÑ´]+$") String description) {}
