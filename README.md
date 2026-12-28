# Company Search

A full-stack search application for a supplied catalogue of 600 fictional Indian-company records. See the source tree and `docs/` for architecture, API, data-quality, QA, accessibility, and deployment documentation.

> **Data notice:** This is fictional sample data, not an official MCA dataset or an authoritative company registry.

## Stack
- Frontend: React, JavaScript, Vite
- Backend: Java 21, Spring Boot
- Data: packaged JSON, loaded in memory; no database

## Features
- Search-first landing page; results appear only after a non-whitespace query is entered
- Company registered-name and former-name search
- Exact and partial company-number matching
- Typo-tolerant name matching
- State/status filters, pagination, and CSV export
- Loading, empty, validation, and API-error states

## Run locally
Backend:
```bash
cd backend
mvn test
mvn spring-boot:run
```
Frontend (new terminal):
```bash
cd frontend
cp .env.example .env
npm install
npm test
npm run dev
```

Default API: `http://localhost:8080`; default Vite URL: `http://localhost:5173`. Configure `VITE_API_BASE_URL` and `CORS_ALLOWED_ORIGINS` for other origins.

## API
- `GET /api/health`
- `GET /api/companies/filters`
- `GET /api/companies/search?query=&state=&status=&page=0&size=20`
- `GET /api/companies/export.csv?scope=all`

See [`docs/api.md`](docs/api.md) and [`docs/architecture.md`](docs/architecture.md).

## Documentation
See `docs/` for conversion and quality reports, search design, QA results, accessibility/code review, deployment steps, and the pre-deployment search-first change.

## Data limitations
The company number field is preserved as supplied and is not asserted to be a verified CIN or LLPIN. The input records are fictional. No missing company type or registered-office fields are invented. Do not use this dataset for legal, compliance, investment, or due-diligence decisions.

## Status
The project owner reports local testing. Independent Java/React test reruns and live deployment are not claimed here. Render deployment configuration is in `render.yaml`; see `docs/phase14-deployment-guide.md`.

Original AI conversation exports may be added to `ai-chats/` when supplied; none are fabricated.