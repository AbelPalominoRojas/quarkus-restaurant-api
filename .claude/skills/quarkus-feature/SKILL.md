---
name: quarkus-feature
description: Scaffold or extend a CRUD feature (entity, repository, DTOs, MapStruct mapper, service, REST resource, errors, tests) in quarkus-restaurant-api following the project conventions. Use when adding a new domain entity such as Product, or a new endpoint to an existing one.
argument-hint: [EntityName] [short description of fields]
---

# Quarkus feature scaffolding

Build the feature `$ARGUMENTS` the same way `Category` is built, applying the target conventions below.

## Before writing code

1. Read the reference implementation: every file under `src/main/java/com/ironman/restaurant/` that mentions `Category`, plus `exception/` and `controller/exception/`.
2. Detect the package layout:
   - `com.ironman.restaurant.category` exists → **by feature**: put everything in `com.ironman.restaurant.<feature>/`.
   - otherwise → **by layer** (`controller/`, `dto/<feature>/`, `mapper/`, `model/`, `repository/`, `service/`, `service/impl/`).
3. Ask the user for anything missing: fields, types, lengths, required/optional, uniqueness, relations to other entities. SQL Server is the database; do not suggest another.

## Files to create (one per layer)

| Layer | Name | Rules |
|---|---|---|
| Entity | `<Entity>` | Lombok `@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor`; `@Table(name = "<plural_snake>")`; `Integer` IDENTITY id; `status` soft-delete column; `@CreationTimestamp createdAt`, `@UpdateTimestamp updatedAt`; `@Version` if the project already uses it. No business logic. |
| Repository | `<Entity>Repository` | `@ApplicationScoped`, `PanacheRepositoryBase<Entity, Integer>`; queries always filter enabled rows (`findAllEnabled`, `findEnabledById`); named parameters only, never string concatenation. |
| DTOs | `<Entity>Request`, `<Entity>Response`, `<Entity>OverviewResponse`, `<Entity>DetailResponse` | Java `record`s. Validation on the request only. |
| Mapper | `<Entity>Mapper` | MapStruct, `componentModel = JAKARTA_CDI`, `unmappedTargetPolicy = ReportingPolicy.ERROR`; omit same-name `@Mapping`s; explicitly `ignore` id, status, timestamps on `toEntity`/`updateEntity`. |
| Service | `<Entity>Service` + `<Entity>ServiceImpl` | `@ApplicationScoped`, constructor injection (`@RequiredArgsConstructor`), `@Transactional` on writes only. Business errors via `ExceptionCatalog.<CODE>.buildException(args)`. |
| Resource | `<Entity>Controller` (or `<Entity>Resource` if the project renamed them) | `@Path("/<plural-kebab>")`, JSON in/out, `@Tag`, `@Valid` on bodies. |
| Errors | entries in `ExceptionCatalog` | `<ENTITY>_NOT_FOUND`, `<ENTITY>_<FIELD>_ALREADY_EXISTS`, etc. Messages in English with `'%s'` placeholders. |
| Tests | see the `quarkus-test` skill | Required, not optional. |

Full code templates: [reference.md](reference.md). Read it before writing the first file.

## HTTP semantics (target)

| Operation | Success | Errors |
|---|---|---|
| `GET /x` | 200 + list (paginated if the project has pagination) | 500 |
| `GET /x/{id}` | 200 | **404** if missing or soft-deleted |
| `POST /x` | **201** + `Location` header + body | 400 validation, 409 duplicate |
| `PUT /x/{id}` | 200 | 400, 404, 409 |
| `DELETE /x/{id}` | 204 (soft delete) | 404 |

If `ExceptionType` has no `NOT_FOUND`, **stop and tell the user** it is phase 2 of the roadmap instead of mapping not-found to 409 or 204.

## Error handling

- If a global `ExceptionMapper<Throwable>` exists, the service does **not** wrap calls in `try/catch`; it only throws business exceptions.
- If it does not exist yet, mirror the current `CategoryServiceImpl` style and mention to the user that phase 3 removes the duplication.
- Logging: `LOG.errorf("... id=%s", id, e)` style, never string concatenation; do not log business exceptions (not found, duplicates) as `error`.

## Validation rules

- Free text: `@Pattern(regexp = "^[\\p{L}0-9 .,'´-]+$")` (hyphen last so it is not a range; `\p{L}` accepts accented letters).
- Always pair `@Size(max = N)` with the column length.
- Required strings: `@NotBlank`; required numbers: `@NotNull` + `@Positive`/`@PositiveOrZero`; money: `BigDecimal` with `@Digits`.

## Database

- If Flyway is configured (`quarkus-flyway` in `pom.xml`), add `src/main/resources/db/migration/V<next>__create_<table>.sql` (SQL Server syntax).
- Otherwise print the `CREATE TABLE` DDL in your summary so the user can run it, and remind them Flyway is phase 1.

## Finish

1. Run `mvn -q spotless:apply`.
2. Run the `verify` skill (or `mvn verify`) and report the result honestly.
3. Summarize: files created, endpoints, and any convention you could not apply and why.
