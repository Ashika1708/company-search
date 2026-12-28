# Phase 9 — React frontend implementation report

## Implemented

- Vite + React JavaScript frontend under `frontend/`.
- Original premium financial-services search UI with navy, white and teal palette.
- Header with live backend status indicator and sample-data disclosure.
- Search input for registered names, former names and company numbers; examples; clear action; 200-character client-side validation.
- Dynamic state and status dropdowns loaded from `/api/companies/filters`.
- Company result cards showing source-backed fields only: company name, former names, company number, state, status, incorporation date and paid-up capital.
- Copy company-number action.
- Loading, error, no-results and filtered-empty states.
- Pagination controls.
- Full and filtered CSV export actions through the Java backend.
- API calls isolated in `src/services/companyApi.js`; API base URL configured by `VITE_API_BASE_URL`.
- Debounced search and AbortController cancellation to avoid stale responses.
- Responsive breakpoints for mobile, tablet and desktop; semantic labels, focus styles and reduced-motion support.

## Data integrity

The UI does not hardcode company records. Filter options and results come from backend APIs. It does not label `companyNumber` as CIN/LLPIN because the supplied CSV does not explicitly identify it as either. It does not invent company type or registered office fields. The sample dataset is clearly described as fictional and not official MCA data.

## API contract used

- `GET /api/health` -> `{ status, companyCount }`
- `GET /api/companies/filters` -> `{ states, statuses }`
- `GET /api/companies/search` -> `{ items: [{ company, matchType, matchedField, ... }], totalRecords, page, size, totalPages, ... }`
- `GET /api/companies/export.csv?scope=all|filtered...`

## Verification

- Source files and project structure created.
- `npm install --no-audit --no-fund` attempted but timed out in this execution environment, so dependencies were not installed.
- Consequently, Vite production build, browser rendering, responsive viewport checks and frontend test execution remain unverified. No claim of a successful build is made.
- Maven is also not installed in this environment, so the Java API cannot be launched here for end-to-end browser/API testing.

## Run locally

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Set `VITE_API_BASE_URL` in `.env` to the Spring Boot API origin. Start the backend separately on port 8080.
