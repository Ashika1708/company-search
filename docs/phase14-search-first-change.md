# Pre-deployment change: search-first initial screen

## Requirement
On first load, do not list the full 600-company catalogue. Show the landing/search introduction and search field. Fetch and display matching companies only after the user enters a non-whitespace search term.

## Changes
- The initial search loading state is now false.
- The search effect trims the debounced query and exits without calling the search API when it is empty or whitespace-only.
- Clearing the search returns the page to the initial search introduction and clears stale result data.
- Filters, result export, and download-all controls are hidden until a non-empty search has been entered.
- Added a concise initial-state prompt in the results area with guidance to use the search field or example searches.
- Added page-level tests for no initial catalogue request and search activation only after a meaningful query.

## Expected behavior
1. Open the page: no `/api/companies/search` request; no company cards; no filter panel; no download-all action.
2. Enter whitespace: still no search request or company cards.
3. Enter a company name or company number: after the existing 300 ms debounce, request matching records and reveal filters/results.
4. Clear the query: hide result controls/cards and restore the initial prompt.

## Verification
JavaScript syntax and static project checks are run as part of this change. Automated Vitest execution and a browser-level check are reported separately based on the dependencies and runtime available in this environment. The user's prior local testing of the application is acknowledged but is not represented as a test run of this new change.
