package com.ironman.restaurant.repository;

import com.ironman.restaurant.model.Category;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CategoryRepository implements PanacheRepositoryBase<Category, Integer> {

  public boolean existsActiveByName(String name, Integer excludeId) {
    return count(
            "lower(name) = lower(?1) and status = 'A' and (?2 is null or id <> ?2)",
            name,
            excludeId)
        > 0;
  }
}
