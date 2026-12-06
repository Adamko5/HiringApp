# Repo Map

HiringApp is a SvelteKit + Kotlin/Spring Boot monorepo for candidate-first hiring. Employers create jobs and search discoverable candidate profiles; candidates control profile visibility and privacy.

## Top-Level Layout

| Path | Purpose |
|------|---------|
| `apps/frontend` | SvelteKit app, shared UI primitives, API wrappers, generated OpenAPI clients |
| `apps/backend` | Gradle multi-project backend services |
| `apps/backend/shared` | Shared auth, security, web, observability, and OpenAPI helpers |
| `docs/architecture` | Structure, storage, and schema documentation |
| `docs/product/workHistory` | Completed feature history and implementation notes |
| `.openapi` | Generated OpenAPI YAML specs, used to generate frontend clients |
| `AGENTS.md` | Standard agent entrypoint that points to repo AI docs and skills |
| `.agents/skills` | Task-focused AI skills for backend, frontend, and DevOps work |
| `TODO.md` | Active planning backlog only; completed major sections should move to work history |

## Backend Services

| Service | Owns | Public Prefix |
|---------|------|---------------|
| `gateway` | Browser edge routing, session-to-internal-token relay, CORS/request IDs | edge service |
| `auth` | Users, roles, sessions, registration/login | `/api/auth/**` |
| `candidate` | Candidate profiles, profile settings, candidate skills, candidate file references, candidate discovery projection | `/api/candidate/**` |
| `employer` | Employer profiles, companies, company memberships, jobs, job skills, job managers | `/api/employer/**` |
| `matching` | Employer-candidate cross-domain workflows: candidate search orchestration and saved candidates | `/api/matching/**` |
| `notification` | Durable in-app notifications, notification preferences, and SSE notification updates | `/api/notifications/**` |
| `storage` | Private uploaded files and storage access | `/api/storage/**` |
| `shared` | Shared libraries, not a running service | none |

Internal service calls use `/api/internal/<service>/...` endpoints and `X-HiringApp-Internal-Token`. The gateway does not route internal endpoints.

## Frontend Map

| Path | Purpose |
|------|---------|
| `apps/frontend/src/routes` | SvelteKit pages and layouts |
| `apps/frontend/src/routes/(authenticated)` | Authenticated app routes |
| `apps/frontend/src/routes/(authenticated)/candidate` | Candidate workspace |
| `apps/frontend/src/routes/(authenticated)/employer` | Employer dashboard, job workspace, candidate search/detail |
| `apps/frontend/src/routes/(authenticated)/notifications` | Authenticated notification history and preferences |
| `apps/frontend/src/lib/api` | Handwritten API wrappers and error normalization |
| `apps/frontend/src/lib/api/generated` | Generated OpenAPI clients; never edit manually |
| `apps/frontend/src/lib/ui/generic` | App-wide reusable controls such as buttons, select, dialog, tooltip, loading, toast |
| `apps/frontend/src/lib/ui/employer` | Employer-specific reusable UI |
| `apps/frontend/src/lib/config/routes.ts` | Route access/navigation rules |

Current employer routes:

| Route | Purpose |
|-------|---------|
| `/employer` | Employer overview dashboard and job actions |
| `/employer/search` | Job-scoped candidate search and filters |
| `/employer/candidates/[candidateUserId]?jobId=...` | Linkable employer candidate detail in a job context |
| `/employer/jobs` | Job workspace/list |
| `/employer/jobs/new` | Create job |
| `/employer/jobs/[jobId]` | Edit/manage job |

## Generated API Rule

If a backend API contract changes:

1. Update backend controller/request/response models.
2. Run from repo root:

```powershell
.\gradlew.bat generateWebClients
```

3. Use or adjust handwritten wrappers in `apps/frontend/src/lib/api`.
4. Do not hand-edit `apps/frontend/src/lib/api/generated`.

## Verification Shortcuts

Frontend:

```powershell
cd apps/frontend
pnpm.cmd check
```

Backend targeted checks:

```powershell
.\gradlew.bat :candidate:check :employer:check :matching:check :notification:check :gateway:check
```

OpenAPI/client generation:

```powershell
.\gradlew.bat generateWebClients
```

## Core Ownership Rules

- Candidate privacy decisions belong in `candidate`, not in frontend or matching.
- Employer company/job access decisions belong in `employer`.
- Cross-domain employer-to-candidate discovery belongs in `matching`.
- Private file IDs should not be exposed to employers unless storage/matching add a revalidated access path.
- Frontend pages should use handwritten wrappers in `src/lib/api`, not raw generated clients directly when app-specific normalization is needed.
- Shared UI behavior belongs in `src/lib/ui/generic`; role-specific composition belongs under `src/lib/ui/candidate` or `src/lib/ui/employer`.
