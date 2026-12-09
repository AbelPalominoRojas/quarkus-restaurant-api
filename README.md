# quarkus-restaurant-api

REST API for a restaurant, built with [Quarkus](https://quarkus.io/) (Java 25, Maven) on SQL Server.
This is a learning project: see `.claude/skills/learning-step/roadmap.md` for the roadmap.

## Requirements

- Java 25
- Maven 3.9+
- SQL Server reachable from your machine (dev profile)
- Docker (tests start a SQL Server container through Dev Services)

## Configuration

Secrets are never stored in the repository.

```shell script
cp .env.example .env   # then set DATABASE_PASSWORD
```

| Variable | Default (dev) | Required in prod |
|---|---|---|
| `DATABASE_PASSWORD` | none | yes |
| `DATABASE_USERNAME` | `developer` | yes |
| `DATABASE_SERVER` | `localhost` | yes |
| `DATABASE_PORT` | `1433` | no |
| `DATABASE_NAME` | `restaurant` | yes |

Profiles: `%dev` (local SQL Server, SQL logging), `%test` (Dev Services container), `%prod` (no defaults).

## Running in dev mode

```shell script
mvn quarkus:dev
```

- API: <http://localhost:8089/categories>
- OpenAPI / Swagger UI: <http://localhost:8089/q/swagger-ui>

## Tests

```shell script
mvn verify
```

## Code formatting

```shell script
mvn spotless:apply   # format
mvn spotless:check   # verify
```
