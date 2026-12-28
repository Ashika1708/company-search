# Phase 11 — Empty States, Search Edge Cases and Responsiveness

## Implemented

- Kept the initial search introduction and example-search chips in the hero section.
- Added an explicit `aria-invalid` state for over-limit search input.
- Enforced the documented 200-character limit in the React page and retained the matching backend `@Size(max = 200)` validation for search and filtered export.
- Kept over-limit text visible and report the limit; the input is not silently truncated.
- Improved no-results copy to show the required `No companies found.` message and guidance for spelling, shorter names, former names, company numbers (CIN/LLPIN where applicable), and active filters.
- Added a visible Clear filters action when the current filter selection returns no results.
- Changed the API error state to clearly say the company search service is temporarily unavailable and offer a practical recovery hint.
- Added responsive CSS adjustments for narrow search metadata, section heading wrapping, filter layout, state panels, footer wrapping, and long company-number wrapping.
- Added frontend component tests for invalid long input, no-results guidance, clear-filters interaction, API-error copy, and query-limit copy.
- Added backend tests for 1,000-character rejection, acceptance at exactly 200 characters, whitespace-only browsing, case/punctuation-insensitive name search, partial company-number lookup, and numeric query behavior.

## Edge-case coverage designed

| Requested input/state | Handling or test coverage |
|---|---|
| Empty input | Existing browse behavior returns catalogue records |
| Whitespace only | Trimmed to browse; backend API test added |
| Uppercase/lowercase | Search normalization lowercases text; case/punctuation test added |
| Punctuation | Normalizer removes punctuation for comparison; test added |
| Numeric input | Identifier substring matching only; numeric query test added |
| Exact company name | Existing service test |
| Misspelt company name | Existing fuzzy-match tests |
| Former company name | Existing exact and fuzzy former-name tests |
| Exact company number | Existing exact identifier test; source calls this `companyNumber` |
| Partial company number | Backend service test added |
| Very short query | Existing test prevents fuzzy matching for short queries |
| ~1,000-character query | Backend API test expects HTTP 400 |
| Nonexistent company | Empty-state UI component test |
| Similar company names | Existing test confirms distinct records are not merged |
| Filtered empty result | Empty-state clear-filters action and component test |
| API unavailable | API error state and component test |

The supplied data labels the identifier `company_number`; it does not independently establish that every identifier is a CIN or LLPIN. The UI therefore presents CIN/LLPIN only as possible identifier search terms “where applicable.”

## Verification status

- Passed: `node --check` for `frontend/src/services/companyApi.js`, `frontend/src/services/__tests__/companyApi.test.js`, and `frontend/vite.config.js`.
- Backend test source has been extended, but Maven tests could not be run because Maven is not installed in this environment (`mvn: command not found`).
- Frontend Vitest/build could not be run because `frontend/node_modules` is absent. An offline install attempt failed because required packages are not cached; the earlier online install attempt timed out.
- Responsive CSS breakpoints cover the requested widths through the mobile (max 560px), tablet (max 800px), and desktop base layouts. Actual browser viewport checks at 360, 390, 768, 1024, and 1440 pixels remain pending because browser dependencies are not installed. No claim of measured zero overflow is made.
- Live API/browser request-response verification remains pending until the Java backend and frontend dependencies can be run.

## Limitations carried forward

This phase adds implementation and automated test cases, but the application is not yet runtime-verified end-to-end. Install Maven and frontend dependencies, run the backend and frontend, then execute JUnit, Vitest, production build, and browser viewport checks in Phase 12.
