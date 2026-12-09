package com.ironman.restaurant.controller;

import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryPatchRequest;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import com.ironman.restaurant.dto.common.PageResponse;
import com.ironman.restaurant.service.CategoryService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@RequiredArgsConstructor
@ApplicationScoped
@Path("/categories")
@Tag(name = "Categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryController {

  private final CategoryService categoryService;

  @GET
  @Operation(summary = "List active categories (paged, ordered by name)")
  public PageResponse<CategoryOverviewResponse> findAll(
      @QueryParam("page") @DefaultValue("0") @Min(0) int page,
      @QueryParam("size") @DefaultValue("20") @Min(1) @Max(100) int size) {
    return categoryService.findAll(page, size);
  }

  @GET
  @Path("/{id}")
  @Operation(summary = "Get a category by id")
  public CategoryResponse findById(@PathParam("id") Integer id) {
    return categoryService.findById(id);
  }

  @POST
  @Operation(summary = "Create a category")
  public Response create(@Valid CategoryRequest request, @Context UriInfo uriInfo) {
    CategoryResponse created = categoryService.create(request);
    var location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.id())).build();
    return Response.created(location).entity(created).build();
  }

  @PUT
  @Path("/{id}")
  @Operation(summary = "Replace a category")
  public CategoryResponse update(@PathParam("id") Integer id, @Valid CategoryRequest request) {
    return categoryService.update(id, request);
  }

  @PATCH
  @Path("/{id}")
  @Operation(summary = "Partially update a category (only non-null fields)")
  public CategoryResponse patch(@PathParam("id") Integer id, @Valid CategoryPatchRequest request) {
    return categoryService.patch(id, request);
  }

  @DELETE
  @Path("/{id}")
  @Operation(summary = "Logical delete (status = 'I')")
  public Response delete(@PathParam("id") Integer id) {
    categoryService.delete(id);
    return Response.noContent().build();
  }
}
