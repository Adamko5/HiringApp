# Job Tracking Flow

This doc explains how employer jobs are represented, managed, and used for candidate matching.

## Product Meaning

An employer job is the concrete hiring intent for matching. Candidate discovery should usually answer: "who fits this job?"

The first implemented lifecycle is simple:

```text
DRAFT -> PUBLISHED -> CLOSED or ARCHIVED
```

Published jobs are selectable for candidate search. Draft, closed, archived, and inaccessible jobs are not valid matching contexts.

## Data Ownership

| Domain | Owner |
|--------|-------|
| Company and membership | `employer` service |
| Job CRUD and lifecycle | `employer` service |
| Job skills | `employer` service, reading shared skill catalog |
| Candidate search for a job | `matching` service |
| Candidate profile visibility | `candidate` service |
| Saved candidates for a job | `matching` service |

## Backend Files

Employer job API and rules:

| Path | Purpose |
|------|---------|
| `apps/backend/employer/src/main/kotlin/com/hiringapp/employer/controller/job/EmployerJobController.kt` | Public job workspace and job lifecycle endpoints |
| `apps/backend/employer/src/main/kotlin/com/hiringapp/employer/service/job/EmployerJobService.kt` | Job service interface |
| `apps/backend/employer/src/main/kotlin/com/hiringapp/employer/service/impl/job/EmployerJobServiceImpl.kt` | Job create/update/publish/close/archive rules |
| `apps/backend/employer/src/main/kotlin/com/hiringapp/employer/service/job/EmployerMatchingContextService.kt` | Internal matching-ready company/job projection |
| `apps/backend/employer/src/main/kotlin/com/hiringapp/employer/persistence/model/job` | Company/job persistence models |
| `apps/backend/employer/src/main/kotlin/com/hiringapp/employer/persistence/repository/job` | Company/job repositories |
| `apps/backend/employer/src/main/resources/db/migration` | Employer schema migrations |

Matching usage:

| Path | Purpose |
|------|---------|
| `apps/backend/matching/src/main/kotlin/com/hiringapp/matching/controller/EmployerDashboardController.kt` | Public matching dashboard/search/save endpoints |
| `apps/backend/matching/src/main/kotlin/com/hiringapp/matching/service/EmployerDashboardService.kt` | Job-scoped candidate search, scoring, save/unsave |
| `apps/backend/matching/src/main/kotlin/com/hiringapp/matching/client/MatchingDownstreamClient.kt` | Internal calls to employer and candidate |
| `apps/backend/matching/src/main/resources/db/migration/V1__create_saved_candidates_table.sql` | Job-scoped saved candidate persistence |

## Frontend Files

| Path | Purpose |
|------|---------|
| `apps/frontend/src/routes/(authenticated)/employer/+page.svelte` | Employer overview dashboard |
| `apps/frontend/src/routes/(authenticated)/employer/jobs/+page.svelte` | Job workspace/list |
| `apps/frontend/src/routes/(authenticated)/employer/jobs/new/+page.svelte` | Create job |
| `apps/frontend/src/routes/(authenticated)/employer/jobs/[jobId]/+page.svelte` | Edit/manage job |
| `apps/frontend/src/routes/(authenticated)/employer/search/+page.svelte` | Candidate search for selected job |
| `apps/frontend/src/routes/(authenticated)/employer/candidates/[candidateUserId]/+page.svelte` | Job-scoped candidate detail |
| `apps/frontend/src/lib/api/employer-jobs.ts` | Job API wrapper |
| `apps/frontend/src/lib/api/matching.ts` | Matching/search/saved-candidate API wrapper |

## Access Rules

Company membership controls job actions:

| Role | Create | Edit Own Managed Jobs | Edit Company Jobs | Publish |
|------|--------|----------------------|-------------------|---------|
| `ADMIN` | yes | yes | yes | yes, if company verified |
| `MEMBER` | yes | yes | no | yes for managed jobs, if company verified |
| `VIEWER` | no | no | no | no |

Publishing requires:

- verified company
- title
- description
- employment type
- location or remote allowed
- at least one required skill

Matching requires:

- employer has a verified, manageable company context
- job is `PUBLISHED`
- current employer can manage the job
- candidate is currently discoverable and not private

## Saved Candidates

Saved candidates are job-scoped:

```text
employer_user_id + job_id + candidate_user_id
```

Persistence lives in the `matching` service because it crosses employer jobs and candidate profiles.

Important behavior:

- save is idempotent
- unsave is idempotent
- saved-only search still rechecks candidate visibility
- stale saved records must not leak private or non-discoverable candidates

## Common Changes

When adding a job lifecycle action:

1. Add backend service rule in employer.
2. Add public endpoint in `EmployerJobController`.
3. Add route security and CSRF ignore if state-changing.
4. Add OpenAPI annotations.
5. Regenerate web clients.
6. Add/update frontend wrapper in `employer-jobs.ts`.
7. Add UI action with confirmation if destructive or lifecycle-changing.
8. Run targeted backend check and `pnpm.cmd check`.

When changing what jobs are searchable:

1. Update `EmployerMatchingContextService`.
2. Check matching service assumptions.
3. Update `/employer` and `/employer/search` if states or labels changed.
4. Update this doc if the lifecycle or access model changed.
