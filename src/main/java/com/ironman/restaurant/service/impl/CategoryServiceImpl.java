package com.ironman.restaurant.service.impl;

import com.ironman.restaurant.dto.category.CategoryDetailResponse;
import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import com.ironman.restaurant.exception.ApplicationException;
import com.ironman.restaurant.exception.ExceptionCatalog;
import com.ironman.restaurant.mapper.CategoryMapper;
import com.ironman.restaurant.repository.CategoryRepository;
import com.ironman.restaurant.service.CategoryService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.hibernate.HibernateException;
import org.jboss.logging.Logger;

@RequiredArgsConstructor
@ApplicationScoped
public class CategoryServiceImpl implements CategoryService {

  private static final Logger LOG = Logger.getLogger(CategoryServiceImpl.class);

  private final CategoryRepository categoryRepository;
  private final CategoryMapper categoryMapper;

  @Override
  public List<CategoryOverviewResponse> findAll() {
    try {
      return categoryRepository.findAllEnabled().stream()
          .map(categoryMapper::toOverviewResponse)
          .toList();
    } catch (HibernateException e) {
      LOG.error("Error retrieving categories", e);
      throw ExceptionCatalog.DATA_RETRIEVAL_ERROR.buildException();
    } catch (Exception e) {
      LOG.error("Unexpected error retrieving categories", e);
      throw ExceptionCatalog.UNEXPECTED_ERROR.buildException();
    }
  }

  @Override
  public Optional<CategoryDetailResponse> findById(Integer id) {
    try {
      return categoryRepository.findByIdOptional(id).map(categoryMapper::toDetailResponse);
    } catch (HibernateException e) {
      LOG.error("Error retrieving category with id " + id, e);
      throw ExceptionCatalog.DATA_RETRIEVAL_ERROR.buildException();
    } catch (Exception e) {
      LOG.error("Unexpected error retrieving category with id " + id, e);
      throw ExceptionCatalog.UNEXPECTED_ERROR.buildException();
    }
  }

  @Transactional
  @Override
  public CategoryResponse create(CategoryRequest categoryRequest) {
    try {
      var category = categoryMapper.toEntity(categoryRequest);
      categoryRepository.persist(category);

      return categoryMapper.toResponse(category);
    } catch (HibernateException e) {
      LOG.error("Error creating category", e);
      throw ExceptionCatalog.DATA_PERSISTENCE_ERROR.buildException();
    } catch (Exception e) {
      LOG.error("Unexpected error creating category", e);
      throw ExceptionCatalog.UNEXPECTED_ERROR.buildException();
    }
  }

  @Transactional
  @Override
  public CategoryResponse update(Integer id, CategoryRequest categoryRequest) {
    try {
      var category =
          categoryRepository
              .findByIdOptional(id)
              .orElseThrow(() -> ExceptionCatalog.CATEGORY_NOT_FOUND.buildException(id));

      categoryMapper.updateEntity(category, categoryRequest);
      return categoryMapper.toResponse(category);
    } catch (ApplicationException e) {
      LOG.error("Application error updating category with id " + id, e);
      throw e;
    } catch (HibernateException e) {
      LOG.error("Error updating category with id " + id, e);
      throw ExceptionCatalog.DATA_PERSISTENCE_ERROR.buildException();
    } catch (Exception e) {
      LOG.error("Unexpected error updating category with id " + id, e);
      throw ExceptionCatalog.UNEXPECTED_ERROR.buildException();
    }
  }

  @Transactional
  @Override
  public void deleteById(Integer id) {
    try {
      var category =
          categoryRepository
              .findByIdOptional(id)
              .orElseThrow(() -> ExceptionCatalog.CATEGORY_NOT_FOUND.buildException(id));

      category.setStatus("E");
    } catch (ApplicationException e) {
      LOG.error("Application error deleting category with id " + id, e);
      throw e;
    } catch (HibernateException e) {
      LOG.error("Error deleting category with id " + id, e);
      throw ExceptionCatalog.DATA_PERSISTENCE_ERROR.buildException();
    } catch (Exception e) {
      LOG.error("Unexpected error deleting category with id " + id, e);
      throw ExceptionCatalog.UNEXPECTED_ERROR.buildException();
    }
  }
}
