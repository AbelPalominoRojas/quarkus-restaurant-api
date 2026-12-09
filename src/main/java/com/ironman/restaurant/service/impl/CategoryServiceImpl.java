package com.ironman.restaurant.service.impl;

import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.mapper.CategoryMapper;
import com.ironman.restaurant.repository.CategoryRepository;
import com.ironman.restaurant.service.CategoryService;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ApplicationScoped
public class CategoryServiceImpl implements CategoryService {

  private final CategoryRepository categoryRepository;
  private final CategoryMapper categoryMapper;

  @Override
  public List<CategoryOverviewResponse> findAll() {
    return categoryRepository.findAllEnabled().stream()
        .map(categoryMapper::toOverviewResponse)
        .toList();
  }
}
