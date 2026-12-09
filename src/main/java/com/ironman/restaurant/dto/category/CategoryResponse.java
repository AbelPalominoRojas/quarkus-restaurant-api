package com.ironman.restaurant.dto.category;

import java.time.LocalDateTime;

public record CategoryResponse(
    Integer id,
    String name,
    String description,
    String urlKey,
    String status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {}
