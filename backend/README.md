# StockMate Backend

Kotlin + Spring Boot + MongoDB REST API for the StockMate inventory app. See
`../docs/PROJECT_ARCHITECTURE.md` for the full design (schema, API contract, business rules).

Status: full v1 API surface is implemented and smoke-tested — auth (login/logout/me), category
CRUD, product CRUD with search/filter/pagination, stock in/out with an atomic race-safe stock
update (§7.5 of the architecture doc) and transaction history, and the dashboard aggregate.
`ADMIN`-only delete on products/categories. Not built yet: anything listed under "Future
Enhancements" in the architecture doc (password reset, image upload, user management API, etc).

## Requirements

- JDK 21+ (the wrapper will use whichever JVM runs it — see below if `java` isn't on your `PATH`)
- A running MongoDB instance (defaults to `mongodb://localhost:27017/stockmate`)

## Running

```bash
./gradlew bootRun
```

If `java` isn't on your `PATH` but Android Studio is installed, point `JAVA_HOME` at its bundled
JetBrains Runtime first, e.g.:

```bash
export JAVA_HOME=/snap/android-studio/241/jbr
./gradlew bootRun
```

The app starts on `http://localhost:8080`. On first boot it seeds one `ADMIN` user (see
`AdminUserSeeder`) from these environment variables (defaults shown):

```text
ADMIN_EMAIL=admin@stockmate.local
ADMIN_PASSWORD=admin1234
ADMIN_NAME=Admin
```

Other configurable env vars: `MONGODB_URI`, `SERVER_PORT`, `JWT_SECRET`, `JWT_EXPIRATION_SECONDS`
(see `src/main/resources/application.yml`).

## Trying it out

```bash
curl -s http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@stockmate.local","password":"admin1234"}'
```

Copy the returned `token` and call an authenticated endpoint:

```bash
curl -s http://localhost:8080/api/auth/me -H "Authorization: Bearer <token>"
curl -s http://localhost:8080/api/dashboard -H "Authorization: Bearer <token>"
curl -s -X POST http://localhost:8080/api/categories -H "Authorization: Bearer <token>" \
  -H 'Content-Type: application/json' -d '{"name":"Beverages"}'
```

## Building / testing

```bash
./gradlew build   # compiles + runs unit tests (JwtServiceTest doesn't need Mongo running)
```
