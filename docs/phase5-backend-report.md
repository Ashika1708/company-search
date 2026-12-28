# Phase 5 — Java Spring Boot Backend Implementation

## Implemented

- Spring Boot application entry point.
- Startup JSON loader with required-field and unique-internal-ID validation.
- Immutable in-memory company catalogue; source data is loaded once at startup.
- Company search service supporting browse, exact/partial company-number, registered-name, and former-name matching. Fuzzy matching is intentionally reserved for Phase 6.
- State/status filter service and dynamically derived filter options.
- Search response DTOs with match explanations and pagination metadata.
- REST endpoints: `/api/health`, `/api/companies/search`, `/api/companies/filters`, and `/api/companies/export.csv`.
- CSV export with UTF-8 BOM, Commons CSV escaping, and formula-injection protection for text fields.
- Configurable port (`PORT`, default 8080), bind address, configurable CORS origins, and generic internal-error responses.
- JUnit tests for catalogue loading, filters, CSV export, and API behavior.

## Dataset mapping

Only fields available in the supplied CSV are exposed: company number, registered name, former names, state, incorporation date, status, and paid-up capital. `companyNumber` remains a string and is not asserted to be an official CIN/LLPIN.

## API behavior

- Search defaults: empty query, page `0`, size `20`.
- Page is zero-based; size is restricted to 1–100; query length is restricted to 200 characters.
- State and status are case-insensitive exact filters and combine with AND semantics.
- Filtering is applied before pagination.
- `scope=all` exports the full catalogue; `scope=filtered` exports all matching records without pagination.

## Verification status

- Static source-data/JSON checks: to be reported alongside the execution results for this phase.
- Maven compile, JUnit tests, and live endpoint checks require Maven and dependency resolution. Maven is not installed in the current execution environment; an attempted package-manager installation timed out. These Java runtime checks are therefore **not yet verified** and must be run on a machine with Maven 3.6.3+ and network/dependency access.

## Run locally

From `backend/`:

```bash
mvn test
mvn spring-boot:run
```

Then check `http://localhost:8080/api/health`.
