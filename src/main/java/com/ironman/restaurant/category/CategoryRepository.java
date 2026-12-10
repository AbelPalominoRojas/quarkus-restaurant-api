package com.ironman.restaurant.category;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CategoryRepository implements PanacheRepositoryBase<Category, Integer> {

  private static final CategoryStatus ENABLED = CategoryStatus.ENABLED;

  public List<Category> findAllEnabled() {
    return find("status = :status", Parameters.with("status", ENABLED)).list();
  }

  /** Stable order by id so pages do not overlap between requests. */
  public PanacheQuery<Category> findEnabledPage(int page, int size) {
    return find("status = :status", Sort.by("id"), Parameters.with("status", ENABLED))
        .page(Page.of(page, size));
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
