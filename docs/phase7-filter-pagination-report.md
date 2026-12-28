# Phase 7 — State Filters, Status Filters and Pagination

## Scope

Implemented state and company-status filtering, including combined filters, case-insensitive value matching, empty-query browsing, and pagination after search and filtering.

## Implementation

- `CompanyFilterService.apply` treats blank filters as absent and compares values case-insensitively after trimming whitespace.
- State and status dropdown options are derived from the loaded catalogue, de-duplicated case-insensitively, and sorted for presentation.
- `CompanySearchService.search` ranks search matches first, applies state/status filters to the ranked records, and only then slices the result set for pagination.
- `totalRecords` and `totalPages` describe the post-filter result set, not the unfiltered catalogue.
- Page numbering is zero-based. Page size is constrained by the controller to 1–100.
- Empty queries browse the catalogue and can be combined with state/status filters.
- The CSV filtered-export path uses the same search and filter pipeline without pagination.

## Source dataset reference counts

Counts below were independently calculated from `data/source/companies.csv`:

| Scenario | Expected records |
|---|---:|
| Entire catalogue | 600 |
| State = Tamil Nadu | 52 |
| Status = Active | 339 |
| State = Tamil Nadu AND status = Active | 35 |
| State = Tamil Nadu AND status = Strike Off | 5 |

## Automated tests added

- State-only filter count.
- Status-only filter count.
- Combined state/status filter count.
- Search combined with both filters.
- Case-insensitive filter matching.
- Filtered pagination totals and page size.
- Final-page remainder and `hasNext` behavior.
- Empty-query browsing with filters.
- No-match response and zero totals.
- Stable match type across paginated pages.
- Case-insensitive de-duplication of filter options.
- Whitespace-tolerant filter matching.

## Verification status

- Source CSV counts were recalculated locally and match the expected counts above.
- JSON catalogue still contains 600 records.
- Maven/JUnit execution has **not** been performed in this environment because Maven is not installed (`mvn: command not found`).
- Therefore, Java compilation and automated test execution remain pending and are not claimed as passing.

## API

`GET /api/companies/search?query=&state=Tamil%20Nadu&status=Active&page=0&size=20`

The response contains `items`, `totalRecords`, `page`, `size`, `totalPages`, `hasNext`, `hasPrevious`, and `appliedFilters`.
