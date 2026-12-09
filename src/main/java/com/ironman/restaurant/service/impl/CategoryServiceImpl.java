package com.ironman.restaurant.service.impl;

import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryPatchRequest;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import com.ironman.restaurant.dto.common.PageResponse;
import com.ironman.restaurant.exception.DuplicateResourceException;
import com.ironman.restaurant.exception.ResourceNotFoundException;
import com.ironman.restaurant.mapper.CategoryMapper;
import com.ironman.restaurant.model.Category;
import com.ironman.restaurant.repository.CategoryRepository;
import com.ironman.restaurant.service.CategoryService;
import com.ironman.restaurant.util.Slugs;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ApplicationScoped
public class CategoryServiceImpl implements CategoryService {

  private static final String RESOURCE = "Category";

  private final CategoryRepository categoryRepository;
  private final CategoryMapper categoryMapper;

  @Override
  public PageResponse<CategoryOverviewResponse> findAll(int page, int size) {
    var query = categoryRepository.find("status", Sort.by("name"), Category.ACTIVE);
    var content =
        query.page(Page.of(page, size)).list().stream()
            .map(categoryMapper::toOverviewResponse)
            .toList();
    return new PageResponse<>(content, page, size, query.count(), query.pageCount());
  }

  @Override
  public CategoryResponse findById(Integer id) {
    return categoryMapper.toResponse(getActive(id));
  }

  @Override
  @Transactional
  public CategoryResponse create(CategoryRequest request) {
    assertNameAvailable(request.name(), null);
    Category category = categoryMapper.toEntity(request);
    category.setUrlKey(Slugs.of(request.name()));
    categoryRepository.persist(category);
    return categoryMapper.toResponse(category);
  }

  @Override
  @Transactional
  public CategoryResponse update(Integer id, CategoryRequest request) {
    Category category = getActive(id);
    assertNameAvailable(request.name(), id);
    categoryMapper.update(request, category);
    category.setUrlKey(Slugs.of(request.name()));
    return categoryMapper.toResponse(category);
  }

  @Override
  @Transactional
  public CategoryResponse patch(Integer id, CategoryPatchRequest request) {
    Category category = getActive(id);
    if (request.name() != null) {
      assertNameAvailable(request.name(), id);
    }
    categoryMapper.patch(request, category);
    if (request.name() != null) {
      category.setUrlKey(Slugs.of(request.name()));
    }
    return categoryMapper.toResponse(category);
  }

  @Override
  @Transactional
  public void delete(Integer id) {
    getActive(id).setStatus(Category.INACTIVE);
  }

  private Category getActive(Integer id) {
    return categoryRepository
        .findByIdOptional(id)
        .filter(c -> Category.ACTIVE.equals(c.getStatus()))
        .orElseThrow(() -> new ResourceNotFoundException(RESOURCE, id));
  }

  private void assertNameAvailable(String name, Integer excludeId) {
    if (categoryRepository.existsActiveByName(name, excludeId)) {
      throw new DuplicateResourceException(RESOURCE, "name", name);
    }
  }
}
