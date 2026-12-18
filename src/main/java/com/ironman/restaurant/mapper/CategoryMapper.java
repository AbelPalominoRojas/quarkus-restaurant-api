package com.ironman.restaurant.mapper;

import com.ironman.restaurant.dto.category.*;
import com.ironman.restaurant.model.Category;
import com.ironman.restaurant.model.projection.CategoryExtendedProjection;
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
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "urlKey", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  Category toEntity(CategoryRequest categoryRequest);

  @Mapping(target = "name", source = "name")
  @Mapping(target = "description", source = "description")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "urlKey", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  void updateEntity(@MappingTarget Category category, CategoryRequest categoryRequest);

  @Mapping(target = "id", source = "id")
  @Mapping(target = "name", source = "name")
  @Mapping(target = "description", source = "description")
  @Mapping(target = "createdAt", source = "createdAt")
  CategoryExtendedResponse toExtendedResponse(CategoryExtendedProjection category);
}
