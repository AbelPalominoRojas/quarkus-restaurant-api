package com.ironman.restaurant.dto.common;

import java.util.List;

public record PaginatedResult<T>(List<T> content, Pagination pagination) {}
