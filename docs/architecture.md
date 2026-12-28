# Company Search — Full-Stack Architecture (Phase 4)

## 1. Scope and source-data constraints

The application searches the supplied fictional Indian-company catalogue. The current source is `data/source/companies.csv`, not an Excel workbook. The converted catalogue is `backend/src/main/resources/data/companies.json` and currently contains 600 records.

The source columns are `company_number`, `name`, `old_name`, `state`, `incorporated`, `status`, and `paid_up_capital_inr`. The application maps these to `companyNumber`, `companyName`, `previousNames`, `state`, `incorporationDate`, `status`, and `paidUpCapitalInr`. `companyNumber` is kept as a string. The source does not explicitly label it as CIN or LLPIN, and has no separate LLPIN, company type, or registered-office columns. The UI and API must not invent those fields or claim official MCA verification.

## 2. Architecture decisions

- Single Git repository with independent `backend/` and `frontend/` applications.
- Backend: Java 21, Spring Boot 3.5.x, Maven, Spring Web, Jackson, Apache Commons Text, and Apache Commons CSV.
- Frontend: React, JavaScript/JSX, Vite, CSS, and Lucide React.
- No database. Load the packaged JSON once at backend startup into an immutable in-memory catalogue.
- Search, filtering, pagination, and CSV export are implemented in Java. The frontend never contains a second copy of the company dataset.
- Source CSV remains unchanged; conversion tooling and reports remain in the repository.

## 3. Request/response flow

1. Vite serves the React application.
2. React calls the Java REST API using `VITE_API_BASE_URL`.
3. The controller validates request parameters and delegates to services.
4. Search service normalizes the query and ranks matches across registered names, former names, and exact/partial identifiers. Identifiers are never fuzzy-matched.
5. State and status filters are applied to the ranked results.
6. Pagination is applied last, preserving ranking order.
7. The API returns result records, total count, pagination metadata, applied filters, and match explanations.
8. CSV export calls the same search/filter pipeline (without pagination for filtered export) to ensure exported rows correspond exactly to the requested scope.

## 4. Proposed repository structure

```text
company-search/
├── backend/
│   ├── src/main/java/com/companysearch/
│   │   ├── CompanySearchApplication.java
│   │   ├── controller/CompanyController.java
│   │   ├── service/CompanySearchService.java
│   │   ├── service/CompanyFilterService.java
│   │   ├── service/CsvExportService.java
│   │   ├── repository/InMemoryCompanyCatalogue.java
│   │   ├── model/Company.java
│   │   ├── dto/CompanySearchResponse.java
│   │   ├── dto/CompanyResult.java
│   │   ├── dto/FilterOptionsResponse.java
│   │   ├── config/CorsConfig.java
│   │   └── exception/GlobalExceptionHandler.java
│   ├── src/main/resources/data/companies.json
│   ├── src/test/java/com/companysearch/...
│   ├── pom.xml
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── components/ (Header, SearchBar, FilterPanel, CompanyCard, ResultsList, Pagination, EmptyState)
│   │   ├── pages/CompanySearchPage.jsx
│   │   ├── services/companyApi.js
│   │   ├── hooks/useDebouncedValue.js
│   │   ├── utils/formatters.js
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── styles/
│   ├── tests/
│   ├── package.json
│   └── vite.config.js
├── data/source/companies.csv
├── scripts/
├── docs/
│   ├── architecture.md
│   ├── data-conversion.md
│   └── data-quality-report.md
├── tests/
├── .gitignore
└── README.md
```

## 5. API contract

### `GET /api/health`

Returns service health and loaded catalogue count.

```json
{"status":"UP","companyCount":600}
```

### `GET /api/companies/filters`

Returns distinct values derived from the loaded dataset, not hardcoded frontend lists.

```json
{"states":["Delhi","Gujarat"],"statuses":["Active","Amalgamated"]}
```

The example arrays are abbreviated; the real response contains every distinct source value.

### `GET /api/companies/search`

Parameters:

| Parameter | Type | Default | Rules |
|---|---|---:|---|
| `query` | string | empty | Optional; maximum 200 characters |
| `state` | string | empty | Exact case-insensitive state value |
| `status` | string | empty | Exact case-insensitive status value |
| `page` | integer | 0 | Zero-based, must be non-negative |
| `size` | integer | 20 | 1–100 |

Example response shape:

```json
{
  "items": [
    {
      "company": {
        "id": "company-07990386f4bc88e0",
        "companyNumber": "U63241UP2023PTC100000",
        "companyName": "Chandika Textiles Private Limited",
        "previousNames": [],
        "state": "Uttar Pradesh",
        "incorporationDate": "2023-07-22",
        "status": "Strike Off",
        "paidUpCapitalInr": 14200000
      },
      "matchType": "EXACT_NAME",
      "matchedField": "companyName",
      "matchedValue": "Chandika Textiles Private Limited"
    }
  ],
  "totalRecords": 1,
  "page": 0,
  "size": 20,
  "totalPages": 1,
  "hasNext": false,
  "hasPrevious": false,
  "appliedFilters": {"query": "Chandika Textiles", "state": null, "status": null}
}
```

`matchType` is an explanation enum such as `EXACT_IDENTIFIER`, `PARTIAL_IDENTIFIER`, `EXACT_NAME`, `EXACT_FORMER_NAME`, `NAME_PREFIX`, `FORMER_NAME_PREFIX`, `PARTIAL_NAME`, or `FUZZY_NAME`. The final enum and ranking are implemented and tested in Phase 6. Empty query means browse all records, optionally filtered.

### `GET /api/companies/export.csv`

Parameters:

- `scope=all`: exports all 600 records; search filters are ignored or rejected to avoid ambiguity.
- `scope=filtered`: accepts the same `query`, `state`, and `status` parameters as search and exports every matching record, not just the current page.

CSV is generated by the backend with UTF-8 BOM, proper quoting/escaping, formula-injection protection, and a download filename. The export uses the same filtering service as search.

## 6. Search, filters, and pagination interaction

- Normalize query text (case, whitespace, punctuation) without changing source display values.
- Rank exact identifiers first, then exact registered names, exact former names, prefixes, partial names, and conservative fuzzy name matches.
- Never apply approximate matching to company numbers.
- Apply state and status filters after matching; both filters combine with AND semantics.
- When query is empty, begin with the full catalogue and apply filters.
- Paginate only after all matching and filtering are complete. `totalRecords` is the post-filter count.

## 7. Frontend responsibilities

- Present a professional, responsive search page and a clear sample-data notice.
- Fetch dynamic filter options and search results from the backend.
- Debounce text entry and prevent stale responses from overwriting newer results.
- Preserve the query when filters change; reset page to zero when query or filters change.
- Provide loading, empty, filtered-empty, and API-error states.
- Copy company numbers and download all/filtered CSV through backend endpoints.
- Use semantic labels, keyboard-accessible controls, visible focus states, and screen-reader result announcements.

## 8. Configuration and deployment boundaries

- Backend port: environment variable `PORT`, with a local default of `8080`.
- Frontend API origin: `VITE_API_BASE_URL`.
- CORS: allow configured frontend origin(s), not wildcard origins in production.
- Keep secrets and local `.env` files out of Git.
- Deployment provider and free-tier suitability must be rechecked in Phase 14 before selecting a host.

## 9. Phase boundary

This document finalizes the architecture and API contract only. It does not claim that the REST endpoints, React application, search engine, or deployment have been implemented. Those are subsequent phases in `CompanySearchSkill.md`.
