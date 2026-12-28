# Company Search

A full-stack web application for searching a supplied catalogue of 600 fictional Indian-company records. The browser interface is built with React and Vite; a Java 21 / Spring Boot API performs search, ranking, filtering, pagination, and CSV export. The application uses a packaged JSON catalogue and does not require a database.

> **Data notice:** The supplied dataset is fictional sample data, not an official MCA dataset or an authoritative company registry. The source field is named `company_number`; this project does not assert that it is a verified CIN or LLPIN. Do not use these records for legal, compliance, investment, or due-diligence decisions.

## Problem statement

A flat company list is difficult to explore when users may know only part of a registered name, a former name, or a company identifier. This project provides one search interface over the supplied records, with conservative fuzzy name matching, state/status filters, ranked results, pagination, and CSV export.

## Features

- Search-first landing page: the initial screen shows the heading and search controls, not all 600 records. Results appear after a non-whitespace query is entered.
- Search registered names and supplied former names.
- Exact and partial company-number matching; identifiers are never fuzzy-matched.
- Conservative typo-tolerant company-name matching.
- Match-type explanations and deterministic ranking.
- State and status filters, combined with AND semantics.
- Server-side pagination.
- Export all records or the filtered search result set as CSV.
- Loading, empty, filtered-empty, validation, and API-error states.
- Responsive, keyboard-accessible React interface.
- No database: the backend loads the packaged JSON catalogue into memory at startup.

## Technology stack

| Layer | Technology |
|---|---|
| Frontend | React, JavaScript/JSX, Vite, CSS, Lucide React |
| Backend | Java 21, Spring Boot 3.5.x, Spring Web, Bean Validation |
| Search | Apache Commons Text (Jaro-Winkler and Levenshtein similarity) |
| Data conversion | Java, Apache Commons CSV, Jackson |
| Data storage | Packaged JSON resource, loaded into an in-memory catalogue |
| Tests | JUnit 5 / Spring Boot Test; Vitest / Testing Library |
| Deployment preparation | Render Blueprint, Docker |

## Architecture

```mermaid
flowchart TD
    U[Browser] --> FE[React + Vite frontend]
    FE -->|HTTP / JSON and CSV| API[Spring Boot REST API]
    API --> CTRL[CompanyController]
    CTRL --> S[Search and filter services]
    S --> CAT[In-memory company catalogue]
    CAT --> JSON[companies.json - 600 records]
    CTRL --> CSV[CSV export service]
    CSV --> U
```

See [`docs/architecture.md`](docs/architecture.md) for the detailed design and data constraints.

## Backend explanation

The backend loads `backend/src/main/resources/data/companies.json` at startup. `CompanyController` validates API parameters and delegates to the search, filter, and export services. The catalogue is held in memory; no database or external data service is required. Search and filters are applied before pagination, so pagination metadata describes the complete filtered result set.

Run the backend from the `backend/` directory:

```bash
mvn spring-boot:run
```

Default local API origin: `http://localhost:8080`.

## Frontend explanation

The React application is in `frontend/`. It calls the backend through the shared API service in `frontend/src/services/companyApi.js`. The API base URL is read from `VITE_API_BASE_URL`. Search input is debounced, stale requests are cancelled, and filters/page state are sent to the backend. The first screen is intentionally search-first: it does not show the complete catalogue until a search is entered.

Run the frontend from the `frontend/` directory:

```bash
cp .env.example .env
npm install
npm run dev
```

Default local frontend origin: `http://localhost:5173`.

## Data processing

The supplied CSV is retained at `data/source/companies.csv`. Its columns are `company_number`, `name`, `old_name`, `state`, `incorporated`, `status`, and `paid_up_capital_inr`. The converted JSON is stored at `backend/src/main/resources/data/companies.json`.

The application maps those fields to `companyNumber`, `companyName`, `previousNames`, `state`, `incorporationDate`, `status`, and `paidUpCapitalInr`. Company numbers remain strings so leading characters are preserved. Source display values are retained; normalized forms are used for matching only. No missing company type, LLPIN, or registered-office fields are invented.

See [`docs/data-conversion.md`](docs/data-conversion.md) and [`docs/data-quality-report.md`](docs/data-quality-report.md).

## Search algorithm and ranking

The backend normalizes query and candidate text for case, whitespace, and punctuation differences while preserving original values for display. Matching precedence is:

1. Exact company number.
2. Exact registered name.
3. Exact former name.
4. Registered-name prefix.
5. Former-name prefix.
6. Partial registered name.
7. Partial former name.
8. Partial company-number substring (minimum three compact characters).
9. Fuzzy registered-name match.
10. Fuzzy former-name match.

Fuzzy name matching uses Jaro-Winkler similarity together with Levenshtein edit similarity and length-dependent thresholds. Queries shorter than five compact characters are not fuzzy-matched. Company identifiers are never fuzzy-matched. Results are sorted by match-type priority and then match score. State/status filters are applied after matching; pagination is applied last.

Implementation details: [`backend/src/main/java/com/companysearch/service/CompanySearchService.java`](backend/src/main/java/com/companysearch/service/CompanySearchService.java) and [`docs/phase6-search-design.md`](docs/phase6-search-design.md).

## API documentation

The backend API defaults to port `8080`. All endpoints are under `/api`.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | Service status and loaded record count |
| GET | `/api/companies/filters` | Distinct states and statuses from the catalogue |
| GET | `/api/companies/search` | Search, filter, rank, and paginate results |
| GET | `/api/companies/export.csv` | Download all or filtered records as CSV |

### Search parameters

`GET /api/companies/search`

| Parameter | Default | Rules |
|---|---:|---|
| `query` | empty | Optional; maximum 200 characters |
| `state` | empty | Optional exact state filter (case-insensitive) |
| `status` | empty | Optional exact status filter (case-insensitive) |
| `page` | `0` | Zero-based; must be non-negative |
| `size` | `20` | Between 1 and 100 |

Example:

```http
GET /api/companies/search?query=Chandika%20Textiles&page=0&size=20
```

The response includes `items`, `totalRecords`, `page`, `size`, `totalPages`, `hasNext`, `hasPrevious`, and `appliedFilters`. Each item contains the `company` object plus `matchType`, `matchedField`, `matchedValue`, and `matchScore`.

### Filter options

`GET /api/companies/filters` returns `states` and `statuses` derived from the actual loaded catalogue.

### Health

`GET /api/health` returns the service status and company count.

### CSV export

`GET /api/companies/export.csv?scope=all` exports the complete catalogue. Use `scope=filtered` with optional `query`, `state`, and `status` parameters to export all records matching those criteria (not only the current page). The backend generates the CSV and applies CSV escaping/formula-injection safeguards.

More detail and response examples: [`docs/api.md`](docs/api.md).

## Installation and local setup

### Prerequisites

- Java Development Kit 21
- Apache Maven 3.9 or compatible Maven installation
- Node.js (22 LTS recommended) and npm
- Git (optional, for version control)

### 1. Start the backend

```bash
cd backend
mvn clean test
mvn spring-boot:run
```

The API starts on port `8080` by default. Set `PORT` to override it. Set `CORS_ALLOWED_ORIGINS` to a comma-separated list of allowed frontend origins; the local default includes `http://localhost:5173`.

### 2. Start the frontend

In a second terminal:

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Set `VITE_API_BASE_URL=http://localhost:8080` in `frontend/.env` if the API is hosted elsewhere. Vite serves the frontend at `http://localhost:5173` by default.

## Testing instructions

### Backend tests

```bash
cd backend
mvn test
```

### Frontend tests

```bash
cd frontend
npm install
npm test
```

### Frontend production build

```bash
cd frontend
npm install
npm run build
```

The project has been tested locally by the project owner. In this authoring environment, Maven was not installed and the frontend dependency installation did not complete, so an independent full test/build rerun was not available. See [`docs/phase12-qa-report.md`](docs/phase12-qa-report.md) and [`docs/phase13-design-accessibility-code-review.md`](docs/phase13-design-accessibility-code-review.md) for recorded verification boundaries. Do not interpret source-level checks as a substitute for running the commands above.

## Build instructions

Backend executable JAR:

```bash
cd backend
mvn clean package
java -jar target/company-search-backend-1.0.0.jar
```

Frontend static production bundle:

```bash
cd frontend
npm install
npm run build
```

The frontend build output is written to `frontend/dist/`.

## Deployment instructions

Deployment configuration is prepared for Render:

- `render.yaml` describes the static frontend and backend web service.
- `backend/Dockerfile` builds and runs the Java service.
- `frontend/.env.example` documents the API URL setting.
- [`docs/phase14-deployment-guide.md`](docs/phase14-deployment-guide.md) explains the deployment workflow and checks.

Connect the repository to Render using its Blueprint workflow, review the generated service URLs and environment variables, deploy both services, then verify the health endpoint, search, filters, CSV export, CORS, and responsive layout. A live application URL is intentionally not listed: no public deployment has been completed or verified yet.

## Known limitations

- The source dataset is fictional sample data and is not an authoritative registry.
- No database is used; the JSON catalogue is loaded into backend memory.
- Data updates require regenerating/replacing the JSON resource and redeploying the backend.
- Fuzzy matching is heuristic and may return false positives or miss some intended matches.
- Company-number matching is exact/substring only; it is deliberately not fuzzy.
- The source has no verified CIN/LLPIN designation, company type, or registered-office address.
- A public deployment and live URL are still pending.
- Full automated test/build execution should be repeated in an environment with Maven and installed npm dependencies.

## Repository structure

```text
company-search/
├── ai-chats/                 # Place original AI conversation exports here; none are fabricated
├── backend/
│   ├── src/main/java/        # Spring Boot API, search, filters, export, data conversion
│   ├── src/main/resources/   # Configuration and companies.json catalogue
│   ├── src/test/java/        # JUnit tests
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   ├── src/components/       # Reusable UI components
│   ├── src/hooks/            # Debounce hook
│   ├── src/pages/            # Search page
│   ├── src/services/         # Backend API client and tests
│   ├── package.json
│   └── vite.config.js
├── data/source/              # Original supplied CSV
├── docs/                     # Architecture, API, data, QA, phase reports
├── scripts/                  # Data conversion utility
├── .gitignore
├── render.yaml
└── README.md
```

## Project reports

- [Architecture](docs/architecture.md)
- [API documentation](docs/api.md)
- [Data conversion](docs/data-conversion.md)
- [Data quality report](docs/data-quality-report.md)
- [QA report](docs/phase12-qa-report.md)
- [Accessibility and code review](docs/phase13-design-accessibility-code-review.md)
- [Deployment guide](docs/phase14-deployment-guide.md)
- [Search-first landing-page change](docs/phase14-search-first-change.md)

## AI conversation exports

The `ai-chats/` directory is reserved for the original conversation exports supplied by the project owner. Add the actual exported files there when available. No conversation transcripts have been recreated, summarized, or fabricated.
