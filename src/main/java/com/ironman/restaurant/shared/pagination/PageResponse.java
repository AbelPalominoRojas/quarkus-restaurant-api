package com.ironman.restaurant.shared.pagination;

import java.util.List;

/** Generic page of results. {@code page} is zero-based. */
public record PageResponse<T>(
    List<T> content, int page, int size, long totalElements, int totalPages) {}
