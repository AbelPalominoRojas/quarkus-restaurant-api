package com.ironman.restaurant.repository;

import com.ironman.restaurant.model.Category;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class CategoryRepository implements PanacheRepositoryBase<Category, Integer> {

  public List<Category> findAllEnabled() {
    String whereClause = "status = :status";
    Map<String, Object> params = Map.of("status", "A");

    return find(whereClause, params).list();
  }
}
