# Company Search API

Base URL (local): `http://localhost:8080/api`

All endpoints use HTTP GET. JSON endpoints return JSON; the export endpoint returns `text/csv`.

## `GET /health`

Returns service health and the number of records loaded into the in-memory catalogue.

Example response:

```json
{"status":"UP","companyCount":600}
```

## `GET /companies/filters`

Returns distinct `states` and `statuses` derived from the loaded catalogue. Values are not hardcoded in the frontend.

## `GET /companies/search`

Searches and ranks records, applies optional filters, then paginates.

| Query parameter | Default | Constraints |
|---|---:|---|
| `query` | empty | Up to 200 characters |
| `state` | empty | Exact case-insensitive value from the catalogue |
| `status` | empty | Exact case-insensitive value from the catalogue |
| `page` | `0` | Zero-based integer, non-negative |
| `size` | `20` | Integer from 1 through 100 |

Example:

```http
GET /api/companies/search?query=Chandika%20Textiles&page=0&size=20
```

Response fields:

- `items`: page of results. Each item contains `company`, `matchType`, `matchedField`, `matchedValue`, and `matchScore`.
- `totalRecords`: count after query and filters, before pagination.
- `page`, `size`, `totalPages`, `hasNext`, `hasPrevious`: pagination metadata.
- `appliedFilters`: normalized query, state, and status values (null when absent).

`company` fields: `id`, `companyNumber`, `companyName`, `previousNames`, `state`, `incorporationDate`, `status`, `paidUpCapitalInr`.

Match types include exact identifier, exact registered/former name, registered/former-name prefix, partial registered/former name, partial identifier, and fuzzy registered/former name. Company numbers are never fuzzy-matched.

An empty query at the API level is a browse-all query (with optional filters). The React landing page intentionally does not call search until the user enters a non-whitespace query.

## `GET /companies/export.csv`

Returns a downloadable UTF-8 CSV.

- `scope=all`: exports all catalogue records.
- `scope=filtered`: applies the supplied `query`, `state`, and `status` criteria and exports all matching records, not only the visible page.

CSV generation is performed by the backend. The export service handles CSV quoting and formula-injection safeguards.

## Configuration

- `PORT`: backend HTTP port (default `8080`).
- `CORS_ALLOWED_ORIGINS`: comma-separated allowed frontend origins. Configure the deployed frontend origin explicitly.
- `VITE_API_BASE_URL`: frontend build-time API base URL (default local API origin `http://localhost:8080`).
