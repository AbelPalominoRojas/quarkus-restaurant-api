package com.ironman.restaurant.model.enums;

import java.util.Arrays;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum CategorySortAttribute {
  ID("Id", "id", "id"),
  NAME("Name", "name", "name"),
  DESCRIPTION("Description", "description", "description"),
  CREATED_AT("CreatedAt", "createdAt", "created_at");

  private final String propertyName;
  private final String fieldName;
  private final String columnName;

  public static String getColumnName(String value) {
    return Arrays.stream(values())
        .filter(e -> e.getPropertyName().equals(value))
        .findFirst()
        .map(CategorySortAttribute::getColumnName)
        .orElse(ID.getColumnName());
  }

  public static String getFieldName(String value) {
    return Arrays.stream(values())
        .filter(e -> e.getPropertyName().equals(value))
        .findFirst()
        .map(CategorySortAttribute::getFieldName)
        .orElse(ID.getFieldName());
  }

  public static String[] getFieldNames(List<String> values) {
    var fields =
        Arrays.stream(CategorySortAttribute.values())
            .filter(attr -> values.contains(attr.getPropertyName()))
            .map(CategorySortAttribute::getFieldName)
            .toArray(String[]::new);

    if (fields.length == 0) {
      return new String[] {ID.getFieldName()};
    }

    return fields;
  }
}
