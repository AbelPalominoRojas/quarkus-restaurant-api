package com.ironman.restaurant.common;

import com.ironman.restaurant.dto.common.PaginatedResult;
import com.ironman.restaurant.dto.common.Pagination;
import com.ironman.restaurant.dto.common.SortDirection;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PaginationHelper {

  public static <T, U> PaginatedResult<U> toPaginatedResult(
      PanacheQuery<T> query, Function<T, U> converter) {
    List<U> content = query.stream().map(converter).toList();

    var pagination = toPagination(query, content.size());

    return new PaginatedResult<>(content, pagination);
  }

  public static Page toPage(Integer pageNumber, Integer pageSize) {
    if (pageNumber == null || pageNumber < 1) {
      pageNumber = 1;
    }
    if (pageSize == null || pageSize < 1) {
      pageSize = 10;
    }

    return Page.of(pageNumber - 1, pageSize);
  }

  public static Sort.Direction resolveDirection(SortDirection sortDirection) {
    return Optional.ofNullable(sortDirection)
        .map(SortDirection::name)
        .map(Sort.Direction::valueOf)
        .orElse(Sort.Direction.Descending);
  }

  private static <T> Pagination toPagination(PanacheQuery<T> query, Integer numberOfElements) {
    return new Pagination(
        query.page().index + 1,
        query.page().size,
        numberOfElements,
        query.count(),
        query.pageCount());
  }
}
