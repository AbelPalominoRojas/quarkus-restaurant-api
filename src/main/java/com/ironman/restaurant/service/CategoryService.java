package com.ironman.restaurant.service;

import com.ironman.restaurant.dto.category.CategoryDetailResponse;
import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import java.util.List;
import java.util.Optional;

public interface CategoryService {
  List<CategoryOverviewResponse> findAll();

  Optional<CategoryDetailResponse> findById(Integer id);

  CategoryResponse create(CategoryRequest categoryRequest);

  CategoryResponse update(Integer id, CategoryRequest categoryRequest);

  void deleteById(Integer id);
}
