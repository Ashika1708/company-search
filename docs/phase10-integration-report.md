# Phase 10 — React and Spring Boot Integration

## Integration implemented

The React application uses `frontend/src/services/companyApi.js` as its single HTTP boundary. It reads `VITE_API_BASE_URL` and calls:

- `GET /api/health`
- `GET /api/companies/filters`
- `GET /api/companies/search`
- `GET /api/companies/export.csv`

The search page debounces query input, sends state/status/page/size together, resets pagination when the query or filters change, and cancels superseded requests with `AbortController`. Export requests go to the backend; the browser does not construct CSV records from frontend data.

## Contract cross-check

The frontend's expected response properties were compared with the Java controller and DTOs:

| Frontend expectation | Java API source | Result |
|---|---|---|
| Health `status`, `companyCount` | `HealthResponse` | Aligned |
| Filter `states`, `statuses` | `FilterOptionsResponse` | Aligned |
| Search `items`, `totalRecords`, `page`, `size`, `totalPages` | `CompanySearchResponse` | Aligned |
| Search item `company`, `matchType`, `matchedField` | `CompanyResult` | Aligned |
| Company `companyName`, `companyNumber`, `previousNames`, `state`, `incorporationDate`, `status`, `paidUpCapitalInr` | `Company` | Aligned |
| Export `scope`, `query`, `state`, `status` | `CompanyController.export` | Aligned |

## Tests added

`frontend/src/services/__tests__/companyApi.test.js` covers health/filter calls, query serialization, AbortSignal forwarding, unavailable-backend messaging, validation errors, and backend CSV export request parameters.

## Verification status

- Static source/contract review: completed.
- Dataset remains 600 records in backend JSON: checked separately from runtime.
- Maven compile/tests: not run; Maven executable is absent in this environment.
- `npm install`: attempted but timed out.
- Vitest and Vite production build: not run because dependencies could not be installed.
- Live browser-to-backend request/response: not run; no running Java backend was available.

No live integration success is claimed. Run the commands in the root README after installing Maven and npm dependencies locally.
