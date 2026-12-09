package com.ironman.restaurant.category;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Stores the status as the legacy one-letter code ('A'/'E') already used by the table. */
@Converter
public class CategoryStatusConverter implements AttributeConverter<CategoryStatus, String> {

  @Override
  public String convertToDatabaseColumn(CategoryStatus status) {
    return status == null ? null : status.getCode();
  }

  @Override
  public CategoryStatus convertToEntityAttribute(String code) {
    return code == null ? null : CategoryStatus.fromCode(code);
  }
}
