# Company Search Backend

Java 21 / Spring Boot REST backend. It loads `src/main/resources/data/companies.json` once at startup and stores the 600 fictional company records in memory. No database is used.

## Run

```bash
mvn test
mvn spring-boot:run
```

Default port: `8080`. Override with `PORT`. Configure frontend origins with `CORS_ALLOWED_ORIGINS` (comma-separated; defaults to `http://localhost:5173`).

## Endpoints

- `GET /api/health`
- `GET /api/companies/filters`
- `GET /api/companies/search?query=&state=&status=&page=0&size=20`
- `GET /api/companies/export.csv?scope=all`
- `GET /api/companies/export.csv?scope=filtered&query=&state=&status=`

Search size is limited to 1–100 and query length to 200 characters. Page numbering starts at zero.

The supplied source calls its identifier `company_number`; the API calls it `companyNumber`. The project does not claim it is verified as a CIN or LLPIN.
