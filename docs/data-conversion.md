# Company data conversion

The source file is `data/source/companies.csv`. It is a UTF-8 CSV, not an Excel workbook. The conversion utility therefore uses Apache Commons CSV rather than Apache POI. No database is required.

## Run the Java converter

From `backend/` with Java 21 and Maven installed:

```bash
mvn -q -DskipTests compile
mvn -q -Dexec.mainClass=com.companysearch.data.CsvToJsonConverter -Dexec.args="../data/source/companies.csv src/main/resources/data/companies.json" org.codehaus.mojo:exec-maven-plugin:3.5.0:java
```

The converter validates required headers and values, rejects duplicate company numbers, parses ISO dates, retains company numbers as strings, creates deterministic IDs from SHA-256 of the company number, maps a non-empty `old_name` to a one-element `previousNames` array, and round-trips the JSON to verify record counts.

## Data mapping

| CSV | JSON / Java | Type |
|---|---|---|
| `company_number` | `companyNumber` | String |
| `name` | `companyName` | String |
| `old_name` | `previousNames` | List<String> |
| `state` | `state` | String |
| `incorporated` | `incorporationDate` | LocalDate |
| `status` | `status` | String |
| `paid_up_capital_inr` | `paidUpCapitalInr` | BigDecimal |

The source does not provide separate CIN, LLPIN, company type, or registered office columns. The converter does not infer them.

## Validation snapshot

The generated catalogue contains 600 records, matching the 600 CSV data rows. There are 600 unique company numbers, 0 duplicate company numbers, 0 missing company names, 90 companies with former names, 10 states, and 4 statuses. The full report is in `docs/data-quality-report.md` and `.json`.
