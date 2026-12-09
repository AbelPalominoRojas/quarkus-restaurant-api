package com.ironman.restaurant.category;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

/** Unmapped target fields are compile errors, so new columns cannot be forgotten silently. */
@Mapper(
    componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
    unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CategoryMapper {

  CategoryOverviewResponse toOverviewResponse(Category category);

  CategoryDetailResponse toDetailResponse(Category category);

  CategoryResponse toResponse(Category category);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "urlKey", ignore = true)
  @Mapping(target = "status", constant = "ENABLED")
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  Category toEntity(CategoryRequest categoryRequest);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "urlKey", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  void updateEntity(@MappingTarget Category category, CategoryRequest categoryRequest);
}
