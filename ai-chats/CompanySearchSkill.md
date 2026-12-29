Follow the prompts in order, one at a time. Review has to be done at each step.
RECOMMENDED TECHNOLOGY
---------------------
Backend: Java 21  Spring Boot, Maven, Spring Web, Apache POI, Apache Commons Text, Jackson JSON, and a reliable CSV library such as Apache Commons CSV.
Frontend: React.js, JavaScript (JSX), Vite, CSS or Tailwind CSS, and Lucide React icons.
Data: Convert the workbook to validated JSON and load the approximately 600 records into backend memory at application startup.
Deployment: Public GitHub repository; deploy the Java backend and React frontend using suitable free hosting services. Verify current free-tier terms before choosing a host.

============================================================
STEP 1 — PROJECT INITIALIZATION AND AI WORKING INSTRUCTIONS
============================================================

Act as a senior full-stack developer, Java Spring Boot architect, React.js developer and UI/UX designer.

I have been assigned to develop a company search application inspired by https://www.filesure.in/.

PROJECT REQUIREMENT:

Build a professional web application that searches approximately 600 fictional Indian company records supplied in an Excel workbook.

MY PREFERRED TECHNOLOGIES:

Backend:
- Java
- Spring Boot
- Maven
- Spring Web
- Apache POI
- Apache Commons Text
- Jackson JSON

Frontend:
- React.js
- JavaScript (JSX)
- Vite
- CSS or Tailwind CSS
- Lucide React icons

Deployment:
- GitHub
- Render or another suitable free hosting provider

APPLICATION FEATURES:

1. Search registered company names.
2. Search former company names.
3. Search CIN, LLPIN and company numbers where available.
4. Find companies even when the search query contains spelling mistakes.
5. Display enough information to distinguish similar companies.
6. Filter by state.
7. Filter by company status.
8. Support multiple filters together.
9. Display useful messages when no companies match.
10. Download the complete company list as CSV.
11. Download filtered search results as CSV.
12. Work properly on mobile and desktop.

IMPORTANT INSTRUCTIONS:

- Use Java for the backend.
- Use React.js for the frontend.
- Do not use Python or Node.js for the backend. Node.js may be used only for the Vite frontend tooling.
- Do not assume Excel column names.
- Do not fabricate company information.
- Keep company identifiers as strings.
- Do not delete records.
- Do not merge similar company names.
- Do not introduce an unnecessary database.
- Use clean and maintainable architecture.
- Write reusable components.
- Keep backend business logic separate from frontend presentation.
- Write tests.
- Use the actual Excel dataset.

WORKING METHOD:

Work through the project in phases.

For every phase:
1. Understand the requirement.
2. Explain the technical approach.
3. Implement the solution.
4. Run the relevant checks.
5. Report what worked and what failed.
6. Correct errors before moving forward.

Never claim that something works without testing it.

Do not generate the entire project in one response.

First inspect my development environment and the project requirements. Do not start implementing the application yet.

Check:
- Java version
- Maven version
- Node.js version
- npm version
- Available development tools

Recommend compatible versions of Spring Boot and other dependencies based on the installed environment.

Wait for the next instruction.


============================================================
STEP 2 — EXCEL WORKBOOK INSPECTION AND DATA ANALYSIS
============================================================

I am providing an Excel workbook containing approximately 600 fictional Indian company records.

Act as a data analyst and Java developer.

Before writing application code, inspect the complete Excel workbook.

TASKS:

1. Identify every worksheet.
2. Count the total number of records.
3. Identify all column headings.
4. Explain the purpose of every column.
5. Identify the registered company name column.
6. Identify the previous company name column, if available.
7. Identify CIN, LLPIN and registration number columns, if available.
8. Identify state and company status columns.
9. Identify company type and incorporation date.
10. Identify registered office and other useful information.

DATA QUALITY ANALYSIS:

Check:
- Missing company names.
- Missing company identifiers.
- Duplicate CIN or LLPIN values.
- Duplicate records.
- Similar company names.
- Missing previous names.
- Inconsistent state values.
- Inconsistent company statuses.
- Dates in inconsistent formats.
- Extra spaces and inconsistent capitalization.

OUTPUT:

Create a data-quality report with:

Column name | Data type | Example | Required for application | Issues

Also report:
- Total records.
- Total unique company identifiers.
- Number of duplicate identifiers.
- Number of missing company names.
- Number of unique states.
- Number of unique company statuses.
- Number of companies with former names.

IMPORTANT:

Do not modify the original workbook.

Do not remove duplicate-looking records automatically. Report them first.

Do not assume any missing information.

Recommend a Java data model based on the actual workbook structure.

Wait for the next prompt before implementing the converter.


============================================================
STEP 3 — DESIGN THE COMPANY DATA MODEL AND EXCEL CONVERSION
============================================================

Based on the actual Excel workbook inspection, create the data model and data conversion process.

TECHNOLOGY:

- Java
- Apache POI
- Jackson JSON
- Maven

TASK:

Create a Java utility that reads the original Excel workbook and converts the company records into a structured JSON file.

Create a Company model that accommodates these fields wherever available:

- id
- companyName
- previousNames
- cin
- llpin
- companyNumber
- state
- status
- companyType
- incorporationDate
- registeredOffice
- other useful fields from the workbook

RULES:

1. Map the actual Excel columns.
2. Keep identifiers as strings.
3. Preserve leading zeros and alphanumeric identifiers.
4. Preserve the original registered company names.
5. Convert former names into an array.
6. Trim unnecessary whitespace.
7. Normalize empty values safely.
8. Preserve the meaning of the original state and status values.
9. Do not create invented data.
10. Do not merge separate companies with similar names.
11. Generate stable unique internal IDs.
12. Report records that cannot be mapped confidently.

CREATE:

- Java company model.
- Excel-to-JSON conversion utility.
- Processed companies.json.
- Data quality report.
- A validation step to compare Excel and JSON record counts.

Place the final JSON dataset in:

backend/src/main/resources/data/companies.json

Place the conversion utility and documentation in appropriate project folders.

The original Excel file must remain unchanged.

After conversion, validate:
- Source record count.
- JSON record count.
- Duplicate identifiers.
- Missing values.
- Former names.
- State and status values.

Do not continue until the dataset has been validated.


============================================================
STEP 4 — DESIGN THE FULL-STACK ARCHITECTURE
============================================================

Now design the architecture using Java Spring Boot and React.js.

Use a single Git repository with separate frontend and backend applications.

PROPOSED STRUCTURE:

filesure-company-search/
|
|-- backend/
|   |-- src/main/java/
|   |   |-- controller/
|   |   |-- service/
|   |   |-- repository/
|   |   |-- model/
|   |   |-- dto/
|   |   |-- config/
|   |
|   |-- src/main/resources/
|   |   |-- data/companies.json
|   |
|   |-- pom.xml
|   |-- Dockerfile
|
|-- frontend/
|   |-- src/
|   |   |-- components/
|   |   |-- pages/
|   |   |-- services/
|   |   |-- hooks/
|   |   |-- utils/
|   |   |-- App.jsx
|   |   |-- main.jsx
|   |
|   |-- package.json
|
|-- scripts/
|-- tests/
|-- docs/
|-- ai-chats/
|-- README.md
|-- .gitignore

BACKEND RESPONSIBILITIES:

- Load the JSON data.
- Maintain the company catalogue in memory.
- Implement search logic.
- Implement fuzzy matching.
- Implement state and status filtering.
- Implement pagination.
- Generate CSV downloads.
- Expose REST endpoints.

FRONTEND RESPONSIBILITIES:

- Display the search interface.
- Accept search queries.
- Communicate with Java REST APIs.
- Display matching companies.
- Display filters.
- Display empty states.
- Support CSV downloads.
- Handle API errors.
- Support mobile layouts.

PROPOSED API ENDPOINTS:

GET /api/health

GET /api/companies/search

GET /api/companies/filters

GET /api/companies/export.csv

SEARCH API PARAMETERS:

- query
- state
- status
- page
- size

EXPORT PARAMETERS:

- scope=all or filtered
- query
- state
- status

Explain the request-response flow.

Define the JSON response structure for the search API.

Explain how filtering, fuzzy search and pagination interact.

Do not create a database because the dataset contains only approximately 600 records.

First finalise the architecture, folder structure and API contract. Then wait for the next instruction.


============================================================
STEP 5 — BUILD THE JAVA SPRING BOOT BACKEND
============================================================

Implement the Java backend using Spring Boot and Maven.

Follow the architecture agreed in the previous stage.

CREATE THE FOLLOWING COMPONENTS:

1. Company model.
2. Company repository or in-memory catalogue component.
3. Company search service.
4. Company search controller.
5. Filter service.
6. CSV export service.
7. API response DTOs.
8. CORS configuration.
9. Global exception handler.
10. Health-check endpoint.

DATA LOADING:

Load companies.json from:

src/main/resources/data/companies.json

Load the complete dataset when the application starts.

Store company records in memory.

Do not read Excel on every API request.

Validate the dataset during startup:
- Check required fields.
- Check unique internal IDs.
- Report duplicate identifiers.
- Report total records loaded.
- Handle missing optional fields safely.

API:

Implement:

GET /api/health

GET /api/companies/search

GET /api/companies/filters

GET /api/companies/export.csv

SEARCH API:

Accept:
- query
- state
- status
- page
- size

Return structured JSON containing:
- Matching company records.
- Total matching records.
- Current page.
- Page size.
- Total pages.
- Applied filters.
- Match type where available.

FILTER API:

Return distinct state and status options derived from the actual dataset.

ERROR HANDLING:

Return appropriate HTTP status codes.

Handle invalid parameters and malformed requests safely.

Use Spring Boot dependency injection.

Keep controller methods simple. Put business logic in service classes.

Add CORS support for the React frontend.

Make the backend port configurable using an environment variable.

Do not introduce unnecessary database dependencies.

Compile the project and run the backend.

Report the API endpoints and actual test results.


============================================================
STEP 6 — IMPLEMENT ADVANCED COMPANY SEARCH AND FUZZY MATCHING
============================================================

This is the most important functionality of the project.

Act as an experienced Java search-engine developer.

Implement intelligent company searching using Java and Apache Commons Text.

The application must find the correct company even if the user does not type the registered company name exactly.

SEARCH FIELDS:

- Registered company name.
- Former company names.
- CIN.
- LLPIN.
- Other registration numbers.

SEARCH TYPES:

1. Exact registered name.
2. Partial registered name.
3. Exact former name.
4. Partial former name.
5. Exact company identifier.
6. Partial company identifier.
7. Misspelt company name.
8. Missing character.
9. Additional character.
10. Transposed characters.
11. Extra spaces.
12. Different capitalization.
13. Punctuation differences.
14. Common legal-name abbreviations.

NORMALIZATION:

Create reusable methods to:
- Convert strings to lowercase.
- Trim whitespace.
- Collapse repeated spaces.
- Normalize punctuation.
- Handle common suffix variations such as Pvt Ltd and Private Limited.
- Preserve original values for display.

Do not permanently remove legal company suffixes from the original data.

MATCHING PRIORITY:

1. Exact identifier match.
2. Exact registered name.
3. Exact former name.
4. Registered name prefix.
5. Former name prefix.
6. Strong partial match.
7. Fuzzy spelling match.

FUZZY ALGORITHM:

Use Apache Commons Text similarity algorithms such as Jaro-Winkler or Levenshtein distance.

Tune similarity thresholds against actual records.

Do not blindly accept every fuzzy match.

A short query must be treated more conservatively than a longer query.

IDENTIFIER MATCHING:

Never use approximate fuzzy matching to identify CIN or LLPIN.

Exact identifier matches should receive the highest priority.

Partial identifiers may be supported separately.

RESULT EXPLANATION:

For each matching company, identify why it matched:

- Exact identifier.
- Registered name.
- Former name.
- Partial name.
- Fuzzy name.

SIMILAR COMPANIES:

Do not remove companies with similar names.

Return all relevant candidates and rank the strongest result first.

If several records are equally plausible, display them clearly instead of pretending there is only one answer.

PERFORMANCE:

The application has approximately 600 records.

The search must be responsive and should not rebuild unnecessary indexes on every request.

Create a separate CompanySearchService.

Write unit tests for all matching types.

Test with actual company names from the dataset.

Explain the algorithm and the reason for the chosen ranking thresholds.


============================================================
STEP 7 — IMPLEMENT STATE FILTERS, STATUS FILTERS AND PAGINATION
============================================================

Implement all filtering and pagination functionality in the Java backend.

FILTERS:

1. State filter.
2. Company status filter.
3. Combined state and status filters.
4. Case-insensitive matching.
5. Dynamic options from the dataset.
6. Clear filter support.
7. Support filters without a search query.

IMPORTANT:

Apply the company search first, then apply the requested filters, and then paginate the final matching result set.

Ensure that the total count reflects the actual matching records after filtering.

PAGINATION:

Support:
- Page number.
- Page size.
- Total records.
- Total pages.
- Next page and previous page information.

Set a sensible maximum page size to prevent excessive responses.

Make sure pagination does not change the search ranking unexpectedly.

API:

GET /api/companies/search?query=...&state=...&status=...&page=0&size=20

When the query is empty, allow users to browse the full dataset using filters.

When no companies match, return an empty result list and accurate counts.

TEST:

- Search without filters.
- State filter alone.
- Status filter alone.
- State and status together.
- Search with state.
- Search with status.
- Search with both filters.
- Empty search with filters.
- Clear filters.
- Pagination across multiple pages.

Verify all results against the original company dataset.


============================================================
STEP 8 — IMPLEMENT CSV EXPORT IN JAVA
============================================================

Implement reliable CSV export functionality using Java.

The application must support two types of download:

1. Complete company dataset.
2. Current filtered search results.

API:

GET /api/companies/export.csv?scope=all

GET /api/companies/export.csv?scope=filtered&query=...&state=...&status=...

CSV COLUMNS:

Include all useful available fields:

- Company name.
- Previous names.
- CIN.
- LLPIN.
- Company number.
- State.
- Company status.
- Company type.
- Incorporation date.
- Registered office.
- Other useful company information.

TECHNICAL REQUIREMENTS:

1. Use reliable CSV escaping.
2. Handle commas within values.
3. Handle quotation marks.
4. Handle newlines.
5. Preserve company identifiers as text.
6. Support UTF-8 encoding.
7. Add a UTF-8 BOM for Excel compatibility.
8. Prevent CSV formula injection for untrusted text values.
9. Return correct HTTP content type.
10. Add a suitable Content-Disposition filename.
11. Handle empty filtered results correctly.
12. Never export a different dataset from the one represented by the selected filters.

Use Apache Commons CSV or another reliable Java CSV library.

TEST:

- Download all records.
- Download search results.
- Download state-filtered results.
- Download status-filtered results.
- Download combined-filter results.
- Download zero matching results.

Verify the exported row count against the backend result count.


============================================================
STEP 9 — CREATE THE REACT.JS COMPANY SEARCH FRONTEND
============================================================

Now build the complete frontend using React.js and JavaScript.

Use:
- React.
- Vite.
- JSX.
- CSS or Tailwind CSS.
- Lucide React icons.

DESIGN REFERENCE:

https://www.filesure.in/

Study the visual language and information hierarchy.

Build an original professional company search interface inspired by the reference. Do not copy its logo or imply that the fictional dataset is official MCA data.

TARGET USERS:

- Chartered accountants.
- Company secretaries.
- Corporate lawyers.
- Business owners.
- Compliance professionals.

DESIGN REQUIREMENTS:

HEADER:
- Professional branding.
- Company search navigation.
- Clear page identity.
- Small sample-data indicator.

HERO:
- Heading: "Find the right company."
- Short description.
- Prominent company search input.
- Search icon.
- Clear input button.
- Useful example searches.

SEARCH INPUT:
- Search company name.
- Search former name.
- Search CIN.
- Search LLPIN.
- Search registration number.

FILTER SECTION:
- State dropdown.
- Company status dropdown.
- Clear filters button.

RESULTS AREA:
- Number of matching companies.
- Number of total records where appropriate.
- Search match reason.
- Company information cards.
- CSV download button.

COMPANY RESULT CARD:

Display available details:
- Current registered company name.
- Former name, if applicable.
- CIN/LLPIN/company number.
- State.
- Status.
- Company type.
- Incorporation date.

Make company identifiers easy to copy.

VISUAL STYLE:

Use a premium financial-services SaaS aesthetic.

Suggested palette:
- Dark navy or charcoal.
- White or off-white background.
- Teal or green brand accent.
- Light grey borders.
- Muted secondary text.

Use:
- Consistent typography.
- Proper spacing.
- Clean icons.
- Subtle borders and shadows.
- Clear status labels.
- Consistent component sizes.

Avoid:
- Excessive gradients.
- Too many animations.
- Oversized icons.
- Unnecessary decoration.
- Generic dashboard appearance.

Create reusable React components.

Deliver a complete, visually polished interface rather than a wireframe.


============================================================
STEP 10 — CONNECT REACT FRONTEND WITH JAVA BACKEND
============================================================

Integrate the React.js frontend with the Java Spring Boot REST APIs.

Do not use hardcoded company records in the frontend.

API BASE URL:

Read the backend URL from a Vite environment variable:

VITE_API_BASE_URL

Create a reusable API service in:

frontend/src/services/companyApi.js

CONNECT THESE ENDPOINTS:

GET /api/companies/search

GET /api/companies/filters

GET /api/companies/export.csv

GET /api/health

SEARCH BEHAVIOUR:

1. User types in the search box.
2. React sends the query to the Java backend.
3. Backend performs normalization.
4. Backend performs name and identifier matching.
5. Backend ranks results.
6. Backend applies filters.
7. Backend returns JSON.
8. React displays the matching company records.

IMPLEMENT:

- Search input state.
- Debounced search to reduce unnecessary API requests.
- Cancellation or protection against outdated responses.
- Filter state.
- Pagination state.
- Loading state.
- API error state.
- Empty result state.
- CSV export action.

SEARCH UX:

- Update results when the user searches.
- Preserve the query when filters change.
- Update the result count correctly.
- Make clearing the search easy.
- Support keyboard submission.
- Show the match reason for every result where available.

CSV:

Connect the download button to the Java export endpoint.

Support complete and filtered exports.

Do not generate a different CSV dataset inside React.

ERROR HANDLING:

If Java is unavailable, display a useful message.

Do not show a blank page or silently fail.

Keep API integration separate from presentation components.

Test the entire request-response flow.


============================================================
STEP 11 — IMPLEMENT EMPTY STATES AND EDGE CASES
============================================================

Perform a complete UX and functional implementation for search edge cases.

TEST THESE INPUTS:

1. Empty input.
2. Only whitespace.
3. Uppercase letters.
4. Lowercase letters.
5. Punctuation.
6. Numeric input.
7. Exact company name.
8. Misspelt company name.
9. Former company name.
10. Exact CIN.
11. Partial CIN.
12. Very short query.
13. Approximately 1,000-character query.
14. Company that does not exist.
15. Two very similar company names.

EMPTY STATES:

INITIAL STATE:

Provide a helpful search introduction and example searches.

NO RESULTS:

Display:

"No companies found."

Also suggest:
- Check the spelling.
- Try a shorter company name.
- Search using a former name.
- Try CIN or LLPIN.
- Remove active filters.

FILTERED EMPTY STATE:

Explain that the selected filters may be too restrictive.

Provide a clear-filters action.

API ERROR:

Explain that the company search service is temporarily unavailable.

LONG INPUT:

Set a documented maximum search length, such as 120 or 200 characters.

If the input exceeds the limit, clearly tell the user rather than silently truncating it.

The backend must enforce the same limit.

Avoid server errors caused by extremely long inputs.

RESPONSIVENESS:

Test:
- 360px width.
- 390px width.
- 768px width.
- 1024px width.
- 1440px width.

Ensure there is no horizontal overflow.

Make sure every control remains usable on mobile.


============================================================
STEP 12 — TESTING AND AUTOMATED QUALITY ASSURANCE
============================================================

Act as an independent QA engineer.

Audit the complete Java Spring Boot and React.js application.

Do not assume existing code is correct.

BACKEND TESTING:

Use JUnit 5 and appropriate Spring Boot testing tools.

Test:

- JSON data loading.
- Data validation.
- Name normalization.
- Exact matching.
- Partial matching.
- Former-name matching.
- Fuzzy spelling matching.
- Exact identifier matching.
- Similar company ranking.
- State filtering.
- Status filtering.
- Combined filtering.
- Pagination.
- CSV exports.
- API validation.
- Error handling.

FRONTEND TESTING:

Use Vitest and React Testing Library where practical.

Test:

- Search input.
- Search submission.
- Loading state.
- Results display.
- Filters.
- Clear filters.
- Empty state.
- Error state.
- CSV download.
- Pagination.
- Mobile-friendly layouts.

REAL DATA TESTING:

Use the actual workbook-derived JSON.

Identify at least five similar-name company pairs from the dataset.

Test at least:
- Five exact name searches.
- Five misspelt searches.
- Five former-name searches, if available.
- Five identifier searches.
- Five filter combinations.

TEST REPORT:

Create a report containing:

Test case | Expected result | Actual result | Pass/Fail | Correction

Do not invent successful test results.

Fix genuine failures and rerun the affected tests.

Finally:
- Run Maven tests.
- Run the frontend tests.
- Run the Java build.
- Run the React production build.

Report the actual results.


============================================================
STEP 13 — PROFESSIONAL DESIGN, ACCESSIBILITY AND CODE REVIEW
============================================================

Act as a senior product designer and full-stack engineering reviewer.

Critically review the entire application.

DESIGN REVIEW:

- Typography.
- Colour consistency.
- Spacing.
- Header.
- Search section.
- Filter controls.
- Search results.
- Company cards.
- Status labels.
- CSV download control.
- Mobile interface.
- Empty states.

ACCESSIBILITY:

- Semantic HTML.
- Accessible input labels.
- Keyboard navigation.
- Visible focus indicators.
- Appropriate contrast.
- Touch-friendly controls.
- Screen-reader-friendly result updates.

CODE REVIEW:

JAVA:
- Separation of concerns.
- Dependency injection.
- Error handling.
- Data loading.
- Search implementation.
- API validation.
- Thread-safe handling of the in-memory dataset.

REACT:
- Reusable components.
- Correct state management.
- API handling.
- Loading states.
- Avoiding unnecessary re-renders.
- Correct component structure.

SECURITY:

- Validate incoming requests.
- Restrict CORS to the deployed frontend origin.
- Do not expose stack traces.
- Do not expose API credentials.
- Prevent CSV formula injection.
- Avoid unsafe HTML rendering.
- Do not log sensitive information.

Identify real issues and fix them.

Do not change working features without a reason.

After each correction, run the relevant tests and confirm the change.


============================================================
STEP 14 — DEPLOY JAVA BACKEND AND REACT FRONTEND PUBLICLY
============================================================

Prepare the project for deployment.

The application must be accessible through a public link without authentication.

Use Render unless a different suitable free deployment option is more appropriate. Check the current hosting plan limitations before selecting it.

DEPLOYMENT ARCHITECTURE:

1. React frontend: Render Static Site.
2. Java Spring Boot backend: Render Web Service using Docker.

BACKEND DEPLOYMENT:

Create a production-ready Dockerfile.

Build the Spring Boot application using Maven.

Use a compatible JDK during the build and a compatible Java runtime during execution.

Ensure:
- The server uses the deployment-provided PORT environment variable.
- The application listens on 0.0.0.0.
- The JSON dataset is packaged in the application.
- The health endpoint works.
- CORS permits the deployed frontend origin.
- There are no localhost-only API dependencies.
- No secrets are committed to GitHub.

FRONTEND DEPLOYMENT:

Build the React project for production.

Use:

VITE_API_BASE_URL

to configure the Java backend URL.

Deploy the frontend as a static website.

Configure:
- Build command.
- Publish directory.
- Environment variables.
- Backend API URL.
- SPA fallback where required.

GITHUB:

Connect the repository.

Ensure the frontend and backend folders are committed.

Do not commit:
- node_modules.
- target directories.
- local environment files.
- IDE temporary files.
- secrets.

LIVE VERIFICATION:

Once deployed:
1. Open the public frontend URL.
2. Verify that the page loads without signing in.
3. Check the backend health endpoint.
4. Search an exact company name.
5. Search a misspelt company name.
6. Search a former name.
7. Search a CIN or LLPIN.
8. Apply both filters.
9. Download the CSV.
10. Check the mobile layout.

Report the actual URLs and verification results.

Do not fabricate a deployment URL.

Give me any manual deployment steps that require my account or credentials.


============================================================
STEP 15 — PREPARE GITHUB REPOSITORY AND PROJECT DOCUMENTATION
============================================================

Prepare a professional public GitHub repository.

PROJECT NAME:

company-search

CREATE README.md WITH:

1. Project overview.
2. Problem statement.
3. Features.
4. Technology stack.
5. Architecture.
6. Backend explanation.
7. Frontend explanation.
8. Data processing explanation.
9. Search algorithm explanation.
10. Search ranking logic.
11. API documentation.
12. Installation instructions.
13. Java backend run instructions.
14. React frontend run instructions.
15. Maven testing instructions.
16. Frontend testing instructions.
17. Build instructions.
18. Deployment instructions.
19. Live application link.
20. Known limitations.

ADD:

- Architecture diagram.
- API endpoint table.
- Example search screenshots only if genuinely captured.
- Data-quality report.
- Test report.
- Clear project folder structure.

AI CONVERSATION REQUIREMENTS:

Create an ai-chats directory in the repository.

I will save the actual original AI conversation exports there.

Do not recreate, summarise or fabricate any AI conversation.

Do not claim to have generated an original chat export unless the actual export exists.

Include the following files only when I supply the real exports:

ai-chats/
  chatgpt-project-planning.md
  cursor-development.md

Prepare the repository for the final submission.

Verify the README instructions against the actual project.



============================================================
END OF PROMPT SEQUENCE
============================================================

FINAL REMINDERS
---------------
- Use the exact Excel workbook supplied for the assignment. The dataset is fictional; do not describe it as verified official MCA data.
- First inspect the workbook and map its real columns. The model fields in these prompts are suggestions, not permission to invent missing values.
- Preserve CIN, LLPIN and all registration identifiers as strings.
- Tune fuzzy matching against actual examples. Do not fuzzy-match identifiers.
- Verify that filtered CSV exports contain exactly the matching records.
- Keep the UI professional, responsive and accessible.
- Preserve the real AI conversations using an export tool. Never fabricate or rewrite them as transcripts.
- Record a genuine example of an AI mistake and explain how you detected and corrected it in the required video.
- Confirm the live site and repository are publicly accessible before submitting.
