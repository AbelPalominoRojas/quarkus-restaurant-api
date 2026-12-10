package com.ironman.restaurant.category;

import com.ironman.restaurant.shared.exception.ExceptionResponse;
import com.ironman.restaurant.shared.pagination.PageResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriInfo;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.RestResponse;

/**
 * Success responses are inferred by OpenAPI from the {@code RestResponse<T>} return type; only the
 * error responses need to be documented.
 */
@RequiredArgsConstructor
@ApplicationScoped
@Path("/categories")
@Tag(name = "Categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@APIResponse(
    responseCode = "500",
    description = "Unexpected error",
    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
public class CategoryController {

  private final CategoryService categoryService;

  @GET
  public RestResponse<List<CategoryOverviewResponse>> findAll() {
    return RestResponse.ok(categoryService.findAll());
  }

  @GET
  @Path("/page")
  @APIResponse(
      responseCode = "400",
      description = "Invalid page or size",
      content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  public RestResponse<PageResponse<CategoryOverviewResponse>> findPage(
      @QueryParam("page") @DefaultValue("0") @Min(0) int page,
      @QueryParam("size") @DefaultValue("20") @Min(1) @Max(100) int size) {
    return RestResponse.ok(categoryService.findPage(page, size));
  }

  @GET
  @Path("/{id}")
  @APIResponse(
      responseCode = "404",
      description = "Category not found",
      content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  public RestResponse<CategoryDetailResponse> findById(@PathParam("id") Integer id) {
    return RestResponse.ok(categoryService.findById(id));
  }

  @POST
  @APIResponse(
      responseCode = "400",
      description = "Invalid input data",
      content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  @APIResponse(
      responseCode = "409",
      description = "A category with the same name already exists",
      content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  public RestResponse<CategoryResponse> create(
      @Valid CategoryRequest categoryRequest, @Context UriInfo uriInfo) {
    var response = categoryService.create(categoryRequest);
    var location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(response.id())).build();

    return RestResponse.ResponseBuilder.<CategoryResponse>created(location)
        .entity(response)
        .build();
  }

  @PUT
  @Path("/{id}")
  @APIResponse(
      responseCode = "400",
      description = "Invalid input data",
      content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  @APIResponse(
      responseCode = "404",
      description = "Category not found",
      content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  @APIResponse(
      responseCode = "409",
      description = "A category with the same name already exists",
      content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  public RestResponse<CategoryResponse> update(
      @PathParam("id") Integer id, @Valid CategoryRequest categoryRequest) {
    return RestResponse.ok(categoryService.update(id, categoryRequest));
  }

  @DELETE
  @Path("/{id}")
  @APIResponse(
      responseCode = "404",
      description = "Category not found",
      content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  public RestResponse<Void> deleteById(@PathParam("id") Integer id) {
    categoryService.deleteById(id);
    return RestResponse.noContent();
  }
}
