package com.ironman.restaurant.category;

import java.util.List;

public interface CategoryService {
  List<CategoryOverviewResponse> findAll();

  CategoryDetailResponse findById(Integer id);

  CategoryResponse create(CategoryRequest categoryRequest);

  CategoryResponse update(Integer id, CategoryRequest categoryRequest);

  void deleteById(Integer id);
}
