package com.ironman.restaurant.service;

import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryPatchRequest;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import com.ironman.restaurant.dto.common.PageResponse;

public interface CategoryService {

  PageResponse<CategoryOverviewResponse> findAll(int page, int size);

  CategoryResponse findById(Integer id);

  CategoryResponse create(CategoryRequest request);

  CategoryResponse update(Integer id, CategoryRequest request);

  CategoryResponse patch(Integer id, CategoryPatchRequest request);

  void delete(Integer id);
}
