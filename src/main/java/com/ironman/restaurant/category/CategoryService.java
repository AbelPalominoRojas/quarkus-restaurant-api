package com.ironman.restaurant.category;

import com.ironman.restaurant.shared.pagination.PageResponse;
import java.util.List;

public interface CategoryService {
  List<CategoryOverviewResponse> findAll();

  PageResponse<CategoryOverviewResponse> findPage(int page, int size);

  CategoryDetailResponse findById(Integer id);

  CategoryResponse create(CategoryRequest categoryRequest);

  CategoryResponse update(Integer id, CategoryRequest categoryRequest);

  void deleteById(Integer id);
}
