# Phase 12 — Independent QA and Automated Quality Assurance

## Scope

Audited the Java Spring Boot API, in-memory catalogue, search normalization and ranking, filtering, pagination, CSV export, React components, API client, and the supplied 600-row CSV / generated JSON catalogue.

## Corrections and test additions

- Added five exact registered-name cases, five misspelling cases (retained existing cases), five exact former-name cases, and five exact company-number cases against names and identifiers present in the supplied data.
- Added five real-data state/status filter combinations and invalid pagination checks at the API test layer.
- Expanded catalogue validation tests to assert 600 unique internal IDs and 600 unique company numbers, plus non-empty required text fields and non-null dates/capital.
- Added ranking coverage to ensure an exact registered-name match appears before similar registered names.
- Added React Testing Library coverage for typed search input, state/status selection and clear filters, loading and results display, export action, and pagination controls.
- Existing coverage remains for fuzzy spelling, former-name fuzzy matching, short/numeric queries, query-length validation, API errors, CSV escaping/formula neutralization, filtered/all exports, and empty states.

## Real-data examples

### Five exact-name targets

1. Chandika Textiles Private Limited
2. Bluepeak Infra India Limited
3. Kaveriya Trading India Private Limited
4. Quillon Agro India Private Limited
5. Parvatiya Trading Private Limited

### Five misspelt queries and intended registered-name targets

| Query | Expected registered name |
|---|---|
| Chandkia Textiles | Chandika Textiles Private Limited |
| Bluepeka Infra India | Bluepeak Infra India Limited |
| Kaveriya Tradng India | Kaveriya Trading India Private Limited |
| Quilon Agro India | Quillon Agro India Private Limited |
| Manthan Logistcs | Manthan Logistics Private Limited |

These cases are present in the backend JUnit parameterized test. The fuzzy matching algorithm has not been executed in this environment, so these are test expectations, not confirmed runtime matches.

### Five former-name mappings

| Former name | Current registered name |
|---|---|
| Everline Foods Pvt Ltd | Quillon Agro India Private Limited |
| Harbourly Electricals Private Limited | Manthan Logistics Private Limited |
| Udayan Healthcare Limited | Vasundhra Packaging Limited |
| Udayan Electricals Limited | Rangoliya Trading Limited |
| Vasundhra Trading Private Limited | Chandika Infra Private Limited |

### Five exact identifier cases

| Company number | Registered name |
|---|---|
| U63241UP2023PTC100000 | Chandika Textiles Private Limited |
| U26441RJ1988PLC100137 | Bluepeak Infra India Limited |
| U63583TN2003PTC100274 | Kaveriya Trading India Private Limited |
| U91543WB1991PTC100411 | Quillon Agro India Private Limited |
| U77625KA1992PTC100548 | Parvatiya Trading Private Limited |

### Similar but distinct registered names

| Name A | Name B |
|---|---|
| Chandika Textiles Private Limited | Chandika Textiles India Private Limited |
| Bluepeak Infra India Limited | Bluepeak Infra India Private Limited |
| Kaveriya Trading India Private Limited | Kaveriya Trading Private Limited |
| Quillon Agro India Private Limited | Quillon Agro Private Limited |
| Parvatiya Trading Private Limited | Parvatiya Trading (India) Private Limited |

These are separate source records/names; no records were merged.

### Five filter combinations

| State | Status | Expected records |
|---|---|---:|
| Tamil Nadu | Active | 35 |
| Tamil Nadu | Strike Off | 5 |
| Delhi | Active | 42 |
| Uttar Pradesh | Amalgamated | 13 |
| Kerala | Under Liquidation | 5 |

## Test report

| Test case | Expected result | Actual result | Pass/Fail | Correction |
|---|---|---|---|---|
| CSV and JSON catalogue count | 600 rows in each | 600 CSV rows and 600 JSON records verified with a local data check | PASS | None |
| Identifier uniqueness | 600 unique identifiers | 600 unique source company numbers verified | PASS | None |
| Internal JSON ID uniqueness | 600 unique IDs | 600 unique IDs verified | PASS | None |
| Required source fields | Names and identifiers populated | All 600 source rows have both populated | PASS | None |
| Exact name / fuzzy / former-name / identifier search | Parameterized JUnit tests return expected matches | Test cases added; Java execution blocked because Maven is not installed | NOT RUN | Run `mvn test` when Maven is available |
| Similar-name ranking and no-merge behavior | Exact match ranks first; separate records remain | JUnit tests added; Java execution blocked | NOT RUN | Run `mvn test` when Maven is available |
| Five state/status combinations | Counts match supplied CSV | All five counts independently verified against CSV; API JUnit cases added but not executed | DATA PASS / API NOT RUN | Run API JUnit tests when Maven is available |
| API validation and error handling | Invalid page/size/query/scope return 400 | Test cases exist; API execution blocked | NOT RUN | Run `mvn test` when Maven is available |
| CSV export behavior | Correct records, escaping, UTF-8 BOM, formula safety | Unit/API tests exist; Java execution blocked | NOT RUN | Run `mvn test` when Maven is available |
| React search, filters, results, empty/error/loading, export, pagination | UI tests pass | Vitest executable is unavailable (`vitest: not found`) | NOT RUN | Install frontend dependencies, then run `npm test` in `frontend/` |
| Java build | Maven package succeeds | `mvn: command not found` | BLOCKED | Install Maven 3.9+ and run `mvn -DskipTests package` in `backend/` |
| React production build | Vite build succeeds | `vite: not found` | BLOCKED | Install frontend dependencies, then run `npm run build` in `frontend/` |
| JavaScript syntax | All frontend `.js` files parse | `node --check` passed for all frontend `.js` files | PASS | None |
| Responsive widths 360/390/768/1024/1440 | No horizontal overflow and usable controls | CSS media queries exist; browser measurements not available | NOT RUN | Run viewport checks in a browser at all five widths |

## Environment and commands

- Java: OpenJDK 21.0.12.1 available.
- Node.js: v22.16.0 available.
- npm: 10.9.2 available.
- Maven: not installed (`mvn: command not found`).
- Frontend dependencies: `frontend/node_modules` absent; `vitest` and `vite` commands unavailable.
- `node --check` over every frontend `.js` file: passed.
- `npm test -- --reporter=dot` from `frontend/`: blocked because Vitest is not installed.
- `npm run build` from `frontend/`: blocked because Vite is not installed.
- `mvn test` and `mvn -DskipTests package` from `backend/`: blocked because Maven is not installed.

## QA conclusion

The dataset-level checks and JavaScript syntax checks passed. Automated backend and frontend test suites, Java compilation, the React production build, live API tests, and measured browser responsiveness checks remain unverified due to missing Maven and frontend dependencies. No unexecuted test is reported as passing. The next phase should address design, accessibility, and code review while preserving these explicit verification blockers.
