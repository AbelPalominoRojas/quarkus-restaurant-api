package com.ironman.restaurant.category;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

@QuarkusTest
class CategoryControllerTest {

  private static final String PATH = "/categories";

  private static String uniqueName() {
    return "Cat " + UUID.randomUUID().toString().substring(0, 8);
  }

  private Integer createCategory(String name) {
    return given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", name, "description", "Test category"))
        .when()
        .post(PATH)
        .then()
        .statusCode(201)
        .extract()
        .path("id");
  }

  // ---- create ----

  @Test
  void shouldReturn201WithLocation_whenRequestIsValid() {
    var name = uniqueName();

    given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", name))
        .when()
        .post(PATH)
        .then()
        .statusCode(201)
        .header("Location", containsString(PATH + "/"))
        .body("id", notNullValue())
        .body("name", equalTo(name));
  }

  @Test
  void shouldAcceptAccentedLetters_whenNameHasSpanishCharacters() {
    given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", "Café ñandú " + UUID.randomUUID().toString().substring(0, 4)))
        .when()
        .post(PATH)
        .then()
        .statusCode(201);
  }

  @Test
  void shouldReturn400_whenNameIsBlank() {
    given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", " "))
        .when()
        .post(PATH)
        .then()
        .statusCode(400)
        .body("details.component", hasItem("name"));
  }

  @Test
  void shouldReturn400_whenNameContainsHtml() {
    given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", "<script>alert(1)</script>"))
        .when()
        .post(PATH)
        .then()
        .statusCode(400)
        .body("details.component", hasItem("name"));
  }

  @Test
  void shouldReturn400_whenNameIsTooLong() {
    given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", "a".repeat(101)))
        .when()
        .post(PATH)
        .then()
        .statusCode(400)
        .body("details.component", hasItem("name"));
  }

  @Test
  void shouldReturn400_whenJsonIsMalformed() {
    given()
        .contentType(ContentType.JSON)
        .body("{ \"name\": ")
        .when()
        .post(PATH)
        .then()
        .statusCode(400)
        .body("message", notNullValue());
  }

  @Test
  void shouldReturn409_whenNameAlreadyExists() {
    var name = uniqueName();
    createCategory(name);

    given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", name))
        .when()
        .post(PATH)
        .then()
        .statusCode(409);
  }

  // ---- read ----

  @Test
  void shouldReturn200_whenCategoryExists() {
    var name = uniqueName();
    var id = createCategory(name);

    given()
        .when()
        .get(PATH + "/{id}", id)
        .then()
        .statusCode(200)
        .body("id", equalTo(id))
        .body("name", equalTo(name));
  }

  @Test
  void shouldReturn404_whenCategoryDoesNotExist() {
    given().when().get(PATH + "/{id}", 999_999).then().statusCode(404);
  }

  @Test
  void shouldListCreatedCategory() {
    var id = createCategory(uniqueName());

    given().when().get(PATH).then().statusCode(200).body("id", hasItem(id));
  }

  @Test
  void shouldGenerateUrlKey_whenCategoryIsCreated() {
    var id = createCategory("Postres Fríos " + UUID.randomUUID().toString().substring(0, 4));

    given()
        .when()
        .get(PATH + "/{id}", id)
        .then()
        .statusCode(200)
        .body("urlKey", startsWith("postres-frios-"));
  }

  // ---- pagination ----

  @Test
  void shouldReturnRequestedPageSize_whenPaginating() {
    createCategory(uniqueName());
    createCategory(uniqueName());

    given()
        .queryParam("page", 0)
        .queryParam("size", 1)
        .when()
        .get(PATH + "/page")
        .then()
        .statusCode(200)
        .body("content.size()", equalTo(1))
        .body("page", equalTo(0))
        .body("size", equalTo(1))
        .body("totalElements", greaterThanOrEqualTo(2))
        .body("totalPages", greaterThanOrEqualTo(2));
  }

  @Test
  void shouldUseDefaults_whenPaginationParamsAreMissing() {
    createCategory(uniqueName());

    given()
        .when()
        .get(PATH + "/page")
        .then()
        .statusCode(200)
        .body("page", equalTo(0))
        .body("size", equalTo(20))
        .body("content", not(empty()));
  }

  @Test
  void shouldReturnEmptyContent_whenPageIsBeyondTheLastOne() {
    given()
        .queryParam("page", 100_000)
        .queryParam("size", 10)
        .when()
        .get(PATH + "/page")
        .then()
        .statusCode(200)
        .body("content", empty());
  }

  @Test
  void shouldReturn400_whenSizeIsOutOfRange() {
    given()
        .queryParam("size", 0)
        .when()
        .get(PATH + "/page")
        .then()
        .statusCode(400)
        .body("details.component", hasItem("size"));

    given().queryParam("size", 101).when().get(PATH + "/page").then().statusCode(400);
  }

  @Test
  void shouldReturn400_whenPageIsNegative() {
    given()
        .queryParam("page", -1)
        .when()
        .get(PATH + "/page")
        .then()
        .statusCode(400)
        .body("details.component", hasItem("page"));
  }

  // ---- update ----

  @Test
  void shouldReturn200_whenUpdateIsValid() {
    var id = createCategory(uniqueName());
    var newName = uniqueName();

    given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", newName))
        .when()
        .put(PATH + "/{id}", id)
        .then()
        .statusCode(200)
        .body("name", equalTo(newName));
  }

  @Test
  void shouldReturn404_whenUpdatingMissingCategory() {
    given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", uniqueName()))
        .when()
        .put(PATH + "/{id}", 999_999)
        .then()
        .statusCode(404);
  }

  // ---- delete (soft) ----

  @Test
  void shouldReturn404_whenCategoryIsDeleted() {
    var id = createCategory(uniqueName());

    given().when().delete(PATH + "/{id}", id).then().statusCode(204);

    given().when().get(PATH + "/{id}", id).then().statusCode(404);
  }

  @Test
  void shouldNotListDeletedCategory() {
    var id = createCategory(uniqueName());
    given().when().delete(PATH + "/{id}", id).then().statusCode(204);

    given().when().get(PATH).then().statusCode(200).body("id", not(hasItem(id)));
  }

  @Test
  void shouldReturn404_whenDeletingMissingCategory() {
    given().when().delete(PATH + "/{id}", 999_999).then().statusCode(404);
  }
}
