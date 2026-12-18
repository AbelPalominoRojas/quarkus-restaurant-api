package com.ironman.restaurant.dto.common;

public record Pagination(
    Integer pageNumber,
    Integer pageSize,
    Integer numberOfElements,
    Long totalElements,
    Integer totalPages) {}
