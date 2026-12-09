package com.ironman.restaurant.service.impl;

import com.ironman.restaurant.dto.category.CategoryDetailResponse;
import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import com.ironman.restaurant.exception.ExceptionCatalog;
import com.ironman.restaurant.mapper.CategoryMapper;
import com.ironman.restaurant.model.Category;
import com.ironman.restaurant.repository.CategoryRepository;
import com.ironman.restaurant.service.CategoryService;
import com.ironman.restaurant.util.SlugGenerator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;

/**
 * Business rules live here. Technical failures are not caught on purpose: the global exception
 * mappers log them and answer with a safe 500.
 */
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
  public CategoryDetailResponse findById(Integer id) {
    return categoryMapper.toDetailResponse(getEnabledOrThrow(id));
  }

  @Transactional
  @Override
  public CategoryResponse create(CategoryRequest categoryRequest) {
    if (categoryRepository.existsEnabledByName(categoryRequest.name())) {
      throw ExceptionCatalog.CATEGORY_NAME_ALREADY_EXISTS.buildException(categoryRequest.name());
    }

    var category = categoryMapper.toEntity(categoryRequest);
    category.setUrlKey(SlugGenerator.toSlug(category.getName()));
    categoryRepository.persist(category);

    return categoryMapper.toResponse(category);
  }

  @Transactional
  @Override
  public CategoryResponse update(Integer id, CategoryRequest categoryRequest) {
    var category = getEnabledOrThrow(id);

    if (categoryRepository.existsEnabledByNameAndIdNot(categoryRequest.name(), id)) {
      throw ExceptionCatalog.CATEGORY_NAME_ALREADY_EXISTS.buildException(categoryRequest.name());
    }

    categoryMapper.updateEntity(category, categoryRequest);
    category.setUrlKey(SlugGenerator.toSlug(category.getName()));

    return categoryMapper.toResponse(category);
  }

  @Transactional
  @Override
  public void deleteById(Integer id) {
    getEnabledOrThrow(id).setStatus("E");
  }

  private Category getEnabledOrThrow(Integer id) {
    return categoryRepository
        .findEnabledById(id)
        .orElseThrow(() -> ExceptionCatalog.CATEGORY_NOT_FOUND.buildException(id));
  }
}
