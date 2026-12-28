# Phase 13 — Professional Design, Accessibility and Code Review

## Scope reviewed
Reviewed the React page and reusable components, stylesheet and responsive breakpoints, Spring MVC controller/configuration, in-memory catalogue, exception handler, CSV export service, and runtime properties.

## Corrections made
- Added visible keyboard focus indicators for links, buttons, inputs and selects.
- Increased select and button minimum target sizing; mobile search, pagination and filter controls use a 44px minimum target.
- Added polite live announcements for service health, loading, empty results and result updates; errors remain assertive alerts.
- Connected the results heading to the results section and the search input to the results region.
- Added the 200-character input maxlength to complement the existing validation.
- Updated the no-results hint to say “company number”; the supplied source does not establish that every identifier is a CIN or LLPIN.
- Made the copy-number accessible label include the actual number.

## Review findings

### Design and responsive layout
The interface uses a consistent navy/teal palette, reusable card and control styles, and breakpoints at 800px and 560px. The mobile stylesheet wraps company identifiers and changes filter controls to a two-column layout. CSS inspection indicates intentional responsive behavior, but actual device/browser validation remains dependent on the user's local test run.

### Accessibility
Search input and filters have labels; navigation landmarks and page headings are present; dynamic service and result states now announce changes; visible focus treatment and reduced-motion rules are present. A formal contrast-ratio audit and screen-reader test were not available in this environment.

### Java review
- Constructor injection is used; services are separated by responsibility.
- Catalogue data is loaded once and exposed as an immutable `List.copyOf` snapshot, supporting safe concurrent reads.
- Request query length and pagination bounds are validated.
- CORS origins are configurable through `CORS_ALLOWED_ORIGINS`; deployment must set this to the exact frontend origin(s), not a wildcard.
- The global exception handler returns a generic message for unexpected server errors and does not return stack traces.
- CSV text fields are protected against spreadsheet formula prefixes (`=`, `+`, `-`, `@`) and CSV quoting is delegated to Commons CSV.

### React review
- Components are separated by responsibility; API calls are centralized.
- Debounced search and AbortController cancellation are used to avoid stale responses.
- User-provided company text is rendered as React text, not injected HTML.
- No API credentials are embedded in the frontend.

## Verification
The user reports that the application has been tested locally. This report records that as user-reported verification; no local test logs or browser recordings were supplied in this session, so no specific pass counts are asserted here. Source-level changes were reviewed. Automated backend/frontend suites were not re-run in this environment because Maven was unavailable and frontend dependencies were not installed.

## Deployment configuration reminder
Set `CORS_ALLOWED_ORIGINS` to the deployed frontend origin (for example, `https://your-frontend.example`) before publishing the backend. Keep the local default only for local development.
