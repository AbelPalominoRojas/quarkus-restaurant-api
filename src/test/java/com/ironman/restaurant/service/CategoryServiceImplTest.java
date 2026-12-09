package com.ironman.restaurant.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ironman.restaurant.dto.category.CategoryPatchRequest;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.exception.DuplicateResourceException;
import com.ironman.restaurant.exception.ResourceNotFoundException;
import com.ironman.restaurant.mapper.CategoryMapper;
import com.ironman.restaurant.model.Category;
import com.ironman.restaurant.repository.CategoryRepository;
import com.ironman.restaurant.service.impl.CategoryServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

  @Mock CategoryRepository repository;

  CategoryServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new CategoryServiceImpl(repository, Mappers.getMapper(CategoryMapper.class));
  }

  private Category active(int id, String name) {
    return Category.builder().id(id).name(name).status(Category.ACTIVE).build();
  }

  @Test
  void createGeneratesSlugAndPersists() {
    when(repository.existsActiveByName("Bebidas Frías", null)).thenReturn(false);

    var response = service.create(new CategoryRequest("Bebidas Frías", "cold"));

    assertEquals("bebidas-frias", response.urlKey());
    verify(repository).persist(any(Category.class));
  }

  @Test
  void createRejectsDuplicateName() {
    when(repository.existsActiveByName("Postres", null)).thenReturn(true);

    assertThrows(
        DuplicateResourceException.class,
        () -> service.create(new CategoryRequest("Postres", null)));
    verify(repository, never()).persist(any(Category.class));
  }

  @Test
  void findByIdThrowsWhenMissingOrInactive() {
    when(repository.findByIdOptional(1)).thenReturn(Optional.empty());
    when(repository.findByIdOptional(2))
        .thenReturn(Optional.of(Category.builder().id(2).status(Category.INACTIVE).build()));

    assertThrows(ResourceNotFoundException.class, () -> service.findById(1));
    assertThrows(ResourceNotFoundException.class, () -> service.findById(2));
  }

  @Test
  void patchOnlyChangesProvidedFields() {
    var category = active(5, "Sopas");
    category.setDescription("hot");
    when(repository.findByIdOptional(5)).thenReturn(Optional.of(category));

    var response = service.patch(5, new CategoryPatchRequest(null, "very hot", null));

    assertEquals("Sopas", response.name());
    assertEquals("very hot", response.description());
    verify(repository, never()).existsActiveByName(any(), any());
  }

  @Test
  void patchRenameChecksDuplicatesExcludingSelf() {
    var category = active(5, "Sopas");
    when(repository.findByIdOptional(5)).thenReturn(Optional.of(category));
    when(repository.existsActiveByName(eq("Cremas"), eq(5))).thenReturn(false);

    var response = service.patch(5, new CategoryPatchRequest("Cremas", null, null));

    assertEquals("cremas", response.urlKey());
  }

  @Test
  void deleteIsLogical() {
    var category = active(7, "Entradas");
    when(repository.findByIdOptional(7)).thenReturn(Optional.of(category));

    service.delete(7);

    assertEquals(Category.INACTIVE, category.getStatus());
  }
}
