package com.ironman.restaurant.mapper;

import com.ironman.restaurant.dto.category.CategoryDetailResponse;
import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import com.ironman.restaurant.model.Category;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface CategoryMapper {

  @Mapping(target = "id", source = "id")
  @Mapping(target = "name", source = "name")
  @Mapping(target = "description", source = "description")
  CategoryOverviewResponse toOverviewResponse(Category category);

  @Mapping(target = "id", source = "id")
  @Mapping(target = "name", source = "name")
  @Mapping(target = "description", source = "description")
  @Mapping(target = "urlKey", source = "urlKey")
  @Mapping(target = "createdAt", source = "createdAt")
  CategoryDetailResponse toDetailResponse(Category category);

  @Mapping(target = "id", source = "id")
  @Mapping(target = "name", source = "name")
  CategoryResponse toResponse(Category category);

  @Mapping(target = "name", source = "name")
  @Mapping(target = "description", source = "description")
  @Mapping(target = "status", constant = "A")
  Category toEntity(CategoryRequest categoryRequest);

  @Mapping(target = "name", source = "name")
  @Mapping(target = "description", source = "description")
  void updateEntity(@MappingTarget Category category, CategoryRequest categoryRequest);
}
