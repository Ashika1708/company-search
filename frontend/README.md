# Company Search Frontend

React + Vite frontend for the Company Search sample-data application.

## Requirements
- Node.js 22 LTS
- npm 10+
- Java Spring Boot API running separately

## Setup

```bash
cp .env.example .env
npm install
npm run dev
```

The default API origin is `http://localhost:8080`. Configure `VITE_API_BASE_URL` for another backend origin.

## Build and test

```bash
npm run build
npm test
```

The frontend uses backend endpoints for all company records, filter options and CSV exports. No company data is hardcoded in React.
