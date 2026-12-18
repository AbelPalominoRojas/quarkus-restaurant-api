package com.ironman.restaurant.repository;

import static com.ironman.restaurant.util.ApplicationUtil.isNotBlank;

import com.ironman.restaurant.model.Category;
import com.ironman.restaurant.model.criteria.CategorySearchCriteria;
import com.ironman.restaurant.model.projection.CategoryExtendedProjection;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class CategoryRepository implements PanacheRepositoryBase<Category, Integer> {

  public List<Category> findAllEnabled() {
    String whereClause = "status = :status";
    Map<String, Object> params = Map.of("status", "A");

    return find(whereClause, params).list();
  }

  public PanacheQuery<CategoryExtendedProjection> search(CategorySearchCriteria categorySearch) {
    Map<String, Object> params = new HashMap<>();
    List<String> predicates = new ArrayList<>();

    if (isNotBlank(categorySearch.name())) {
      predicates.add("name like :name");
      params.put("name", "%" + categorySearch.name() + "%");
    }

    if (isNotBlank(categorySearch.description())) {
      predicates.add("description like :description");
      params.put("description", "%" + categorySearch.description() + "%");
    }

    String whereClause = String.join(" and ", predicates);

    return find(whereClause, categorySearch.sort(), params)
        .page(categorySearch.page())
        .project(CategoryExtendedProjection.class);
  }
}
