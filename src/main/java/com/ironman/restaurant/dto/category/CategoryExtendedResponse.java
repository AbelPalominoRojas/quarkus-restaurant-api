package com.ironman.restaurant.dto.category;

import java.time.LocalDateTime;

public record CategoryExtendedResponse(
    Integer id, String name, String description, LocalDateTime createdAt) {}
