package com.ironman.restaurant.controller;

import com.ironman.restaurant.dto.category.CategoryDetailResponse;
import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import com.ironman.restaurant.service.CategoryService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

@RequiredArgsConstructor
@ApplicationScoped
@Path("/categories")
public class CategoryController {

  private final CategoryService categoryService;

  @APIResponse(
      responseCode = "200",
      description = "List of all categories",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema =
                  @Schema(
                      type = SchemaType.ARRAY,
                      implementation = CategoryOverviewResponse.class)))
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  public Response findAll() {
    return Response.ok(categoryService.findAll()).build();
  }

  @APIResponse(
      responseCode = "200",
      description = "Get category by id",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = CategoryDetailResponse.class)))
  @APIResponse(responseCode = "204", description = "No content")
  @GET
  @Path("/{id}")
  @Produces({MediaType.APPLICATION_JSON})
  public Response findById(@PathParam("id") Integer id) {
    var response = categoryService.findById(id);

    if (response.isEmpty()) {
      return Response.noContent().build();
    }

    return Response.ok(response.get()).build();
  }

  @APIResponse(
      responseCode = "200",
      description = "Category created successfully",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = CategoryResponse.class)))
  @POST
  @Produces({MediaType.APPLICATION_JSON})
  @Consumes({MediaType.APPLICATION_JSON})
  public Response create(@Valid CategoryRequest categoryRequest) {
    var response = categoryService.create(categoryRequest);
    return Response.status(Response.Status.CREATED).entity(response).build();
  }

  @APIResponse(
      responseCode = "200",
      description = "Category updated successfully",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = CategoryResponse.class)))
  @PUT
  @Path("/{id}")
  @Produces({MediaType.APPLICATION_JSON})
  @Consumes({MediaType.APPLICATION_JSON})
  public Response update(@PathParam("id") Integer id, @Valid CategoryRequest categoryRequest) {
    var response = categoryService.update(id, categoryRequest);
    return Response.ok(response).build();
  }

  @APIResponse(responseCode = "204", description = "Category deleted successfully")
  @DELETE
  @Path("/{id}")
  @Produces({MediaType.APPLICATION_JSON})
  public Response deleteById(@PathParam("id") Integer id) {
    categoryService.deleteById(id);
    return Response.noContent().build();
  }
}
