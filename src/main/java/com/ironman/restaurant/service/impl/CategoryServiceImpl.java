package com.ironman.restaurant.service.impl;

import com.ironman.restaurant.dto.category.CategoryDetailResponse;
import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import com.ironman.restaurant.mapper.CategoryMapper;
import com.ironman.restaurant.repository.CategoryRepository;
import com.ironman.restaurant.service.CategoryService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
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

  @Override
  public Optional<CategoryDetailResponse> findById(Integer id) {
    return categoryRepository.findByIdOptional(id).map(categoryMapper::toDetailResponse);
  }

  @Transactional
  @Override
  public CategoryResponse create(CategoryRequest categoryRequest) {
    var category = categoryMapper.toEntity(categoryRequest);
    categoryRepository.persist(category);

    return categoryMapper.toResponse(category);
  }

  @Transactional
  @Override
  public CategoryResponse update(Integer id, CategoryRequest categoryRequest) {
    var category =
        categoryRepository
            .findByIdOptional(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));

    categoryMapper.updateEntity(category, categoryRequest);

    // categoryRepository.persist(category);

    return categoryMapper.toResponse(category);
  }

  @Transactional
  @Override
  public void deleteById(Integer id) {
    var category =
        categoryRepository
            .findByIdOptional(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));

    category.setStatus("E");
  }
}
