# quarkus-test examples

## Configuration (`application.yml`)

```yaml
"%dev":
  quarkus:
    datasource:
      devservices:
        enabled: false
      username: ${DB_USERNAME}
      password: ${DB_PASSWORD}
      jdbc:
        url: jdbc:sqlserver://${DB_HOST:localhost}:${DB_PORT:1433};databaseName=${DB_NAME:restaurant};encrypt=true;trustServerCertificate=true

"%test":
  quarkus:
    datasource:
      devservices:
        image-name: mcr.microsoft.com/mssql/server:2025-latest
    hibernate-orm:
      schema-management:
        strategy: drop-and-create   # replace with Flyway once phase 1 adds it
```

`src/test/resources/container-license-acceptance.txt`:

```
mcr.microsoft.com/mssql/server:2025-latest
```

## pom.xml

```xml
<dependency>
  <groupId>io.rest-assured</groupId>
  <artifactId>rest-assured</artifactId>
  <scope>test</scope>
</dependency>
```

## Integration test

```java
package com.ironman.restaurant.controller;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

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

  @Test
  void shouldReturn201WithLocation_whenRequestIsValid() {
    given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", uniqueName()))
        .when()
        .post(PATH)
        .then()
        .statusCode(201)
        .header("Location", containsString(PATH + "/"))
        .body("id", notNullValue());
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
  void shouldReturn404_whenCategoryIsDeleted() {
    var id = createCategory(uniqueName());

    given().when().delete(PATH + "/{id}", id).then().statusCode(204);

    given().when().get(PATH + "/{id}", id).then().statusCode(404);
  }

  @Test
  void shouldNotListDeletedCategory() {
    var name = uniqueName();
    var id = createCategory(name);
    given().when().delete(PATH + "/{id}", id).then().statusCode(204);

    given().when().get(PATH).then().statusCode(200).body("id", not(hasItem(id)));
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
}
```

## Unit test (no Quarkus boot)

```java
class CategoryMapperTest {

  private final CategoryMapper mapper = Mappers.getMapper(CategoryMapper.class);

  @Test
  void shouldSetStatusEnabled_whenMappingRequestToEntity() {
    var entity = mapper.toEntity(new CategoryRequest("Drinks", null));

    assertEquals("A", entity.getStatus());
    assertNull(entity.getId());
  }
}
```

`Mappers.getMapper` works with `componentModel = JAKARTA_CDI` only if the generated class has a no-arg constructor (true when the mapper has no `uses = ...`). Otherwise test the mapper inside a `@QuarkusTest` with `@Inject`.

## Mocking a dependency inside @QuarkusTest

Use `@InjectMock` from the Quarkus JUnit Mockito extension (check the exact artifact in the BOM with `mvn quarkus:list-extensions | grep -i mockito`). Prefer real integration tests; mock only external systems.
