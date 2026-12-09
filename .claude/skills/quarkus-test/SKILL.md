---
name: quarkus-test
description: Write or fix tests for quarkus-restaurant-api — @QuarkusTest + RestAssured integration tests against a SQL Server Dev Services container, plus focused unit tests. Use when adding tests for a resource/service, when a feature is created, or when the user asks to cover a bug with a test.
argument-hint: [class or feature to test]
---

# Quarkus tests

Target: `$ARGUMENTS`.

## 1. Check the test infrastructure (once per project)

Verify each item; if one is missing, set it up and tell the user what you changed and why.

- [ ] `pom.xml` has `io.quarkus:quarkus-junit` and `io.rest-assured:rest-assured` (both `test` scope; versions come from the Quarkus BOM — do not pin them).
- [ ] Docker is running (`docker info`). Dev Services need it. If it is not running, stop and tell the user.
- [ ] SQL Server image license is accepted: `src/main/resources/container-license-acceptance.txt` contains the image name, e.g. `mcr.microsoft.com/mssql/server:2022-latest`.
- [ ] The `%test` profile does not point to the local database. Dev Services only start when **no** JDBC URL is configured for that profile, so the `jdbc.url`, `username`, `password` and `devservices.enabled: false` must live under `"%dev"` / `"%prod"`, not at the root of `application.yml`.
- [ ] Schema for tests: Flyway migrations if `quarkus-flyway` exists; otherwise `"%test".quarkus.hibernate-orm.schema-management.strategy: drop-and-create`.

Never put real credentials in test config.

## 2. Where and how to name

- Mirror the main package: `src/test/java/com/ironman/restaurant/...`.
- Integration: `<Entity>ControllerTest` (or `<Entity>ResourceTest`), annotated `@QuarkusTest`.
- Unit: `<Class>Test`, plain JUnit 5, no Quarkus boot (mapper, validators, pure logic).
- Method names: `should<Result>_when<Condition>` e.g. `shouldReturn404_whenCategoryIsDeleted`.
- Structure each test as given / when / then.

## 3. What every resource test class must cover

| Case | Expected |
|---|---|
| Create valid | 201, `Location` header, body `id` |
| Create invalid (blank, too long, bad characters such as `<script>`) | 400 + `details[].component` names the field |
| Create duplicate (if uniqueness exists) | 409 |
| Get by id existing | 200 + fields |
| Get by id missing | 404 |
| Get by id soft-deleted | 404 |
| List | only enabled rows |
| Update existing / missing | 200 / 404 |
| Delete existing / missing | 204 / 404 |
| Malformed JSON | 400 in the project's error format |

When the current code disagrees with this table (e.g. returns 204 or 409 for not-found), **write the test for the correct behaviour, let it fail, and report it** — do not weaken the assertion to match the bug. That failing test is the starting point of roadmap phase 2.

## 4. Data isolation

- Each test creates its own data through the API (or a `@Transactional` helper) with unique values (`"cat-" + UUID.randomUUID()` truncated to the column size).
- Never depend on test order or on rows created by another test.
- Do not assert exact list sizes on shared tables; assert the created item is present / absent.

## 5. Template

See [examples.md](examples.md) for a complete RestAssured class and a mapper unit test.

## 6. Run

Run only the class first: `mvn test -Dtest=<ClassName>`; then the `verify` skill. Report pass/fail counts and paste the failing assertion messages. Do not claim tests pass without running them.
