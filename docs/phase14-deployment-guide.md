# Phase 14 — Deployment preparation

## Deployment status

Deployment configuration is prepared for Render. The services have **not** been published from this workspace: no GitHub repository has been connected and no Render account action or credentials were provided. Therefore there are no live URLs or live verification claims in this report.

## Architecture

- Frontend: Render Static Site, built from `frontend/`, published from `frontend/dist`.
- Backend: Render Docker Web Service, built from `backend/Dockerfile`.
- Data: the 600-record JSON catalogue is packaged in the Spring Boot application; no database or persistent disk is required.

## Files added

- `backend/Dockerfile`: multi-stage Maven/Java 21 build and Java 21 JRE runtime.
- `backend/.dockerignore`: excludes build outputs, local environment files and IDE metadata.
- `.gitignore`: excludes Maven targets, Node dependencies/build output, local environment files, secrets and IDE/OS files.
- `render.yaml`: Render Blueprint for the backend and frontend, including API URL, CORS origin, health check and SPA rewrite.

## Render Blueprint configuration

The Blueprint uses these service names and expected public origins:

- API: `https://company-search-api.onrender.com`
- Frontend: `https://company-search.onrender.com`

If Render changes either generated hostname (for example, because the service name is already taken), update both linked settings before the first deployment:

1. Frontend service build-time variable `VITE_API_BASE_URL` must equal the actual public API origin.
2. Backend runtime variable `CORS_ALLOWED_ORIGINS` must equal the actual frontend origin.

`VITE_API_BASE_URL` is baked into the frontend at build time; changing it requires a new frontend build/deploy.

## Manual deployment steps

1. Push the complete `company-search` folder to a GitHub repository. Include `backend/`, `frontend/`, `data/`, `docs/`, `.gitignore`, and `render.yaml`.
2. In Render, choose **New → Blueprint**, connect the GitHub repository, select its branch, and apply the Blueprint from `render.yaml`.
3. Confirm the API service is a Docker web service and the static site publishes `frontend/dist`.
4. Check the two environment values against the actual Render-generated service origins. Correct them if service names were changed or suffixed.
5. Wait for both deployments to finish. Inspect the backend build logs for Maven test/build completion and the frontend logs for a successful Vite build.
6. Open the public frontend and API health URL. The health endpoint should return JSON with `status: UP` and `companyCount: 600`.
7. Run the live verification checklist below.

## Live verification checklist

- [ ] Frontend loads in a signed-out/private browser session.
- [ ] `https://<actual-api-host>/api/health` reports `UP` and 600 companies.
- [ ] Exact company-name search works.
- [ ] Misspelt company-name search works.
- [ ] Former-name search works.
- [ ] Exact company-number search works. The source calls this field `company_number`; it is not asserted to be a verified CIN or LLPIN.
- [ ] State and status filters work together.
- [ ] CSV export downloads and contains the expected filtered records.
- [ ] Mobile layout is usable without horizontal overflow.
- [ ] Browser console has no CORS or failed API requests.

## Render free-tier considerations (checked 28 December 2026)

Render currently offers free static sites and free web-service instances, subject to usage limits. Free web services spin down after 15 minutes without inbound traffic; the next request can take about a minute to wake the service. Free instances have 512 MB RAM, 750 free instance hours per workspace per calendar month, ephemeral filesystems, and are not recommended by Render for production workloads. This project keeps its catalogue inside the packaged application, so it does not depend on filesystem writes or a database. Expect a cold-start delay on the first API request after idle time.

Review current plan terms before publishing: https://render.com/docs/free

## Verification boundary

The Dockerfile, Blueprint, ignore rules and deployment instructions were added and statically inspected. This environment does not have Docker or a connected Render/GitHub deployment session, so container image build, Blueprint application, public HTTP checks, CORS verification and mobile browser testing remain for the account owner to perform after connecting the repository.
