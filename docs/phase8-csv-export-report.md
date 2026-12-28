# Phase 8 — CSV Export

## Implemented

- `GET /api/companies/export.csv?scope=all` exports the complete in-memory catalogue.
- `GET /api/companies/export.csv?scope=filtered&query=...&state=...&status=...` exports the same ranked, filtered record set used by search (without pagination).
- Source-aligned columns: `company_number`, `name`, `old_name`, `state`, `incorporated`, `status`, `paid_up_capital_inr`.
- UTF-8 output with BOM for spreadsheet compatibility.
- Apache Commons CSV handles commas, quotation marks and embedded newlines.
- Untrusted text values beginning with `=`, `+`, `-`, or `@` (including after leading whitespace) are prefixed with an apostrophe to mitigate spreadsheet formula injection.
- Identifiers remain text; paid-up capital remains a decimal text representation.
- Empty filtered results produce a header-only CSV.
- `Content-Disposition` supplies a download filename and the response uses `text/csv; charset=UTF-8`.
- Invalid export scopes return HTTP 400.

## Tests added

- UTF-8 BOM and source headers.
- CSV quoting/round-trip for commas, quotes and newlines.
- Formula-like text neutralization.
- Identifier and numeric value preservation.
- Empty result output.
- API export of all 600 records.
- API filtered export count (Tamil Nadu + Active = 35, from the supplied source data).
- API zero-match export and invalid scope.

## Verification status

The source and tests have been updated. Maven is not installed in the current execution environment, so compilation and JUnit execution have **not** been performed here. The test cases are written but must be run with `mvn clean test` in a Maven-enabled environment. API counts above are expected from the previously inspected source dataset; they are not live endpoint test results.
