package com.ironman.restaurant.controller;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ironman.restaurant.dto.category.CategoryOverviewResponse;
import com.ironman.restaurant.dto.category.CategoryRequest;
import com.ironman.restaurant.dto.category.CategoryResponse;
import com.ironman.restaurant.dto.common.PageResponse;
import com.ironman.restaurant.exception.DuplicateResourceException;
import com.ironman.restaurant.exception.ResourceNotFoundException;
import com.ironman.restaurant.service.CategoryService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.List;
import org.junit.jupiter.api.Test;

@QuarkusTest
class CategoryControllerTest {

  @InjectMock CategoryService service;

  @Test
  void listReturnsPage() {
    when(service.findAll(0, 20))
        .thenReturn(
            new PageResponse<>(List.of(new CategoryOverviewResponse(1, "A", "d")), 0, 20, 1, 1));

    given()
        .when()
        .get("/categories")
        .then()
        .statusCode(200)
        .body("content", hasSize(1))
        .body("totalElements", equalTo(1));
  }

  @Test
  void listRejectsOversizedPage() {
    given().queryParam("size", 1000).when().get("/categories").then().statusCode(400);
  }

  @Test
  void getUnknownIdReturnsProblemDetails() {
    when(service.findById(99)).thenThrow(new ResourceNotFoundException("Category", 99));

    given()
        .when()
        .get("/categories/99")
        .then()
        .statusCode(404)
        .contentType("application/problem+json")
        .body("status", equalTo(404));
  }

  @Test
  void createReturns201WithLocation() {
    var created = new CategoryResponse(3, "Postres", null, "postres", "A", null, null);
    when(service.create(any(CategoryRequest.class))).thenReturn(created);

    given()
        .contentType(ContentType.JSON)
        .body(new CategoryRequest("Postres", null))
        .when()
        .post("/categories")
        .then()
        .statusCode(201)
        .header("Location", endsWith("/categories/3"))
        .body("id", equalTo(3));
  }

  @Test
  void createWithBlankNameReturns400() {
    given()
        .contentType(ContentType.JSON)
        .body(new CategoryRequest(" ", null))
        .when()
        .post("/categories")
        .then()
        .statusCode(400);
  }

  @Test
  void createDuplicateReturns409() {
    when(service.create(any(CategoryRequest.class)))
        .thenThrow(new DuplicateResourceException("Category", "name", "Postres"));

    given()
        .contentType(ContentType.JSON)
        .body(new CategoryRequest("Postres", null))
        .when()
        .post("/categories")
        .then()
        .statusCode(409);
  }
}
