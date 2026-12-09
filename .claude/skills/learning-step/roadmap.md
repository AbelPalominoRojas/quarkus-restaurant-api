# Roadmap — quarkus-restaurant-api

Each phase teaches one concept and ends in one commit/PR.

## Phase 0 — Security & hygiene

Concept: Quarkus configuration, profiles and MicroProfile Config.

- [x] Move DB credentials to env vars (`${DB_PASSWORD}`, `.env` is already git-ignored). Rotate the SQL Server password: the old one is in git history.
- [x] Split config into `%dev`, `%test`, `%prod` profiles; `log.sql` only in `%dev`.
- [x] Fix README (typo "quakus", how to run, env vars).

Docs: https://quarkus.io/guides/config-reference · https://quarkus.io/guides/config-yaml

## Phase 1 — Safety net: tests

Concept: `@QuarkusTest`, Dev Services, database migrations.

- [x] Dev Services for SQL Server in tests (license acceptance file, no JDBC URL in `%test`).
- [x] `rest-assured` + `@QuarkusTest` tests for the Category CRUD, including error cases (skill `quarkus-test`).
- [x] Flyway: `quarkus-flyway` + `org.flywaydb:flyway-sqlserver` (database module, see the guide), `V1__create_categories.sql`; `schema-management: validate` in test.

Docs: https://quarkus.io/guides/getting-started-testing · https://quarkus.io/guides/databases-dev-services · https://quarkus.io/guides/flyway

## Phase 2 — Fix bugs

Concept: HTTP semantics and business rules.

- [x] Fix regex in `CategoryRequest` (`'-ñ` is a range U+0027–U+00F1): use `^[\p{L}0-9 .,'´-]+$`.
- [x] Add `NOT_FOUND` to `ExceptionType`; return 404 for missing/deleted; POST returns 201 + `Location`; align OpenAPI.
- [x] Filter soft-deleted rows in `findById`, `update`, `deleteById`.
- [x] Enforce unique name (`CATEGORY_NAME_ALREADY_EXISTS`) and generate `urlKey` slug.
- [ ] Deferred: DB-level unique index on enabled names (`CREATE UNIQUE INDEX ... WHERE status = 'A'`, check existing data first) and `@Version` optimistic locking exposed via `ETag`/`If-Match` (a version column alone protects almost nothing without the client sending it).

Docs: https://quarkus.io/guides/rest · https://quarkus.io/guides/validation · https://www.rfc-editor.org/rfc/rfc9110#name-status-codes

## Phase 3 — Refactor & simplify

Concept: exception mappers, advanced Panache, MapStruct.

- [x] Package by feature (`category/`, `shared/exception/`).
- [x] (done early in phase 2) Remove repeated `try/catch` in services; global mappers for `Throwable`, `WebApplicationException`, Jackson errors. Optional: RFC 9457 (`quarkus-resteasy-problem`).
- [x] `RestResponse<T>` in resources, fewer `@APIResponse`; MapStruct `unmappedTargetPolicy = ERROR`.
- [x] Replace `"A"`/`"E"` with an enum + `AttributeConverter` or Hibernate `@SoftDelete`.
- [ ] Pagination on `GET /categories` (`page`, `size`). Pending: it changes the API contract (default page size, total-count header) and the list tests must be adapted; decide the contract first.

Docs: https://quarkus.io/guides/hibernate-orm-panache · https://quarkus.io/guides/rest#exception-mapping · https://mapstruct.org/documentation/stable/reference/html/ · https://github.com/quarkiverse/quarkus-resteasy-problem

## Phase 4 — Observability & delivery

Concept: what a cloud-ready app needs.

- [x] `quarkus-smallrye-health`, `quarkus-micrometer-registry-prometheus`.
- [ ] JSON logging for `%prod` (`quarkus-logging-json`; check the exact property name in the logging guide first).
- [x] GitHub Actions (not yet run on GitHub: verify the first workflow run): `spotless:check` + `mvn verify` + JaCoCo report.
- [x] Container image (Jib dependency added; image build not yet tested) with `quarkus-container-image-jib`; `docker-compose.yml` with SQL Server for local dev.

Docs: https://quarkus.io/guides/smallrye-health · https://quarkus.io/guides/telemetry-micrometer · https://quarkus.io/guides/container-image · https://quarkus.io/guides/logging

## Phase 5 — Grow the domain

Concept: JPA relations, fetch strategies, N+1; security.

- [ ] `Product` with `@ManyToOne Category` (skill `quarkus-feature`), `join fetch` queries.
- [ ] Authentication/authorization with `quarkus-oidc` or `smallrye-jwt` and roles.

Docs: https://quarkus.io/guides/hibernate-orm · https://quarkus.io/guides/security-overview · https://quarkus.io/guides/security-jwt

## Reference projects

- https://github.com/quarkusio/quarkus-super-heroes — official reference app (`rest-heroes`, `rest-villains`).
- https://github.com/quarkusio/quarkus-quickstarts — minimal example per extension.
- https://github.com/arolfes/quarkus-testing-java — Panache + Testcontainers testing styles.
