package com.ironman.restaurant.controller;

import com.ironman.restaurant.controller.exception.ExceptionResponse;
import com.ironman.restaurant.dto.category.CategoryDetailResponse;
import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import com.ironman.restaurant.service.CategoryService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@RequiredArgsConstructor
@ApplicationScoped
@Path("/categories")
@Tag(name = "Categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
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
  @APIResponse(
      responseCode = "500",
      description = "Unexpected error",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @GET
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
  @APIResponse(
      responseCode = "404",
      description = "Category not found",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @APIResponse(
      responseCode = "500",
      description = "Unexpected error",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @GET
  @Path("/{id}")
  public Response findById(@PathParam("id") Integer id) {
    return Response.ok(categoryService.findById(id)).build();
  }

  @APIResponse(
      responseCode = "201",
      description = "Category created successfully",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = CategoryResponse.class)))
  @APIResponse(
      responseCode = "400",
      description = "Invalid input data",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @APIResponse(
      responseCode = "409",
      description = "A category with the same name already exists",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @APIResponse(
      responseCode = "500",
      description = "Unexpected error",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @POST
  public Response create(@Valid CategoryRequest categoryRequest, @Context UriInfo uriInfo) {
    var response = categoryService.create(categoryRequest);
    var location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(response.id())).build();

    return Response.created(location).entity(response).build();
  }

  @APIResponse(
      responseCode = "200",
      description = "Category updated successfully",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = CategoryResponse.class)))
  @APIResponse(
      responseCode = "400",
      description = "Invalid input data",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @APIResponse(
      responseCode = "404",
      description = "Category not found",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @APIResponse(
      responseCode = "409",
      description = "A category with the same name already exists",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @APIResponse(
      responseCode = "500",
      description = "Unexpected error",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @PUT
  @Path("/{id}")
  public Response update(@PathParam("id") Integer id, @Valid CategoryRequest categoryRequest) {
    var response = categoryService.update(id, categoryRequest);
    return Response.ok(response).build();
  }

  @APIResponse(responseCode = "204", description = "Category deleted successfully")
  @APIResponse(
      responseCode = "404",
      description = "Category not found",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @APIResponse(
      responseCode = "500",
      description = "Unexpected error",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ExceptionResponse.class)))
  @DELETE
  @Path("/{id}")
  public Response deleteById(@PathParam("id") Integer id) {
    categoryService.deleteById(id);
    return Response.noContent().build();
  }
}
