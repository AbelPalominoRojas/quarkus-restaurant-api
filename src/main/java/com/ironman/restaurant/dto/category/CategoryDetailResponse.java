package com.ironman.restaurant.dto.category;

import java.time.LocalDateTime;

public record CategoryDetailResponse(
    Integer id, String name, String description, String urlKey, LocalDateTime createdAt) {}
