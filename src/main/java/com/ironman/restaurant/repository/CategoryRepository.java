package com.ironman.restaurant.repository;

import com.ironman.restaurant.model.Category;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CategoryRepository implements PanacheRepositoryBase<Category, Integer> {

  private static final String ENABLED = "A";

  public List<Category> findAllEnabled() {
    return find("status = :status", Parameters.with("status", ENABLED)).list();
  }

  public Optional<Category> findEnabledById(Integer id) {
    return find("id = :id and status = :status", Parameters.with("id", id).and("status", ENABLED))
        .firstResultOptional();
  }

  public boolean existsEnabledByName(String name) {
    return count(
            "lower(name) = lower(:name) and status = :status",
            Parameters.with("name", name).and("status", ENABLED))
        > 0;
  }

  public boolean existsEnabledByNameAndIdNot(String name, Integer id) {
    return count(
            "lower(name) = lower(:name) and status = :status and id <> :id",
            Parameters.with("name", name).and("status", ENABLED).and("id", id))
        > 0;
  }
}
