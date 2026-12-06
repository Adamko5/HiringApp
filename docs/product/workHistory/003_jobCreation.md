# Employer job creation

Goal: give employers the first real hiring-intent workflow before the matching dashboard. A verified employer should be able to create a structured job under an existing company, define the role well enough for deterministic matching, and publish/close/archive that job without building the full company-registration, ATS, application, or public job-board product.

Important product decision: this feature takes precedence over the employer dashboard because candidate discovery should normally answer a concrete question: **who is a good fit for this job?** The dashboard can still support general browsing later, but the primary demo loop should be:
- employer belongs to a verified company
- employer creates or selects a job
- employer defines required/preferred skills and role context
- matching uses that job as the main scoring context

This slice should rely on the existing seeded verified company context. Do **not** build company registration, company verification review, employer invitations, applications, messaging, or candidate matching inside this feature. Those are separate phases.

## Plan review decisions

1. **Employer service owns job creation.**
    - The employer service already owns `companies`, `company_employers`, `jobs`, `job_skills`, and `job_managers`.
    - Add the missing employer-service read/write models, repositories, services, mappers, and public endpoints around those existing tables.
    - Avoid new database tables unless implementation uncovers a real schema gap.

2. **Verified company context is required for publishing.**
    - A job must belong to a non-deleted company.
    - Creating/editing jobs should require the current employer to belong to that company.
    - Publishing should require `companies.verification_status = VERIFIED`.
    - Employers at unverified companies may create/edit drafts so they can prepare work, but publish actions stay blocked until verification.
    - Employers with no company should see a blocked state and cannot create jobs in this slice.

3. **Use company role plus job manager boundaries.**
    - `ADMIN`: can create jobs and manage jobs for the company.
    - `MEMBER`: can create jobs and manage jobs where they are listed in `job_managers`.
    - `VIEWER`: can read company jobs but cannot create, edit, publish, close, or archive.
    - On job creation, automatically add the current employer to `job_managers`.
    - Do not build team-management UI in this slice.

4. **Drafts are allowed; publishing is stricter.**
    - Draft jobs can be missing matching-readiness details such as skills, salary, requirements, and responsibilities, but still must satisfy current database constraints for title, description, and employment type.
    - Because description is currently required by the DB even for drafts, the UI should make draft descriptions lightweight: short placeholder-friendly copy is acceptable, and the polished posting can come later.
    - Published jobs should have enough structured data to power matching:
        - title
        - description
        - employment type
        - location or remote flag
        - at least one `REQUIRED` skill
    - Publishing sets `published_at` the first time a job becomes `PUBLISHED`.
    - Closing sets `closed_at`; archiving hides the job from normal active lists without deleting data.

5. **Skill catalog remains shared and read-only here.**
    - Reuse `shared.skills` for job skills.
    - Add an employer-facing read-only skill search endpoint instead of making employer UI call `/api/candidate/skills`.
    - Do not add employer-side skill creation in this slice.

6. **No public job board yet.**
    - These jobs are internal employer workspace records for matching context.
    - They may become public postings later, but this feature should not expose unauthenticated job pages.

## Steps

1. **Backend contract design and OpenAPI shape** `[DONE]`
    - Define the first public employer job API before implementation.
    - Proposed public endpoints:
        - `GET /api/employer/job-workspace`
        - `GET /api/employer/jobs`
        - `POST /api/employer/jobs`
        - `GET /api/employer/jobs/{jobId}`
        - `PUT /api/employer/jobs/{jobId}`
        - `POST /api/employer/jobs/{jobId}/publish`
        - `POST /api/employer/jobs/{jobId}/close`
        - `POST /api/employer/jobs/{jobId}/archive`
        - `GET /api/employer/skills`
    - All job endpoints require the `EMPLOYER` role.
    - `GET /api/employer/job-workspace` should return:
        - current employer user ID
        - company access state, e.g. `READY`, `DRAFT_ONLY_UNVERIFIED_COMPANY`, `NO_COMPANY`, `VIEWER_ONLY`, `PROFILE_MISSING`
        - companies the employer belongs to
        - which companies can create/publish jobs
        - lightweight active job list/counts
    - Job responses should include:
        - job ID
        - company summary
        - title
        - description
        - requirements
        - responsibilities
        - employment type
        - location/country/remote flag
        - salary range fields
        - status
        - expires at
        - skills grouped or labeled by requirement level
        - manager summary sufficient for access hints
        - created/updated/published/closed timestamps
        - allowed actions for the current employer
    - Job create/update requests should include:
        - company ID
        - title
        - description
        - requirements
        - responsibilities
        - employment type
        - location
        - country code
        - remote allowed
        - salary currency/min/max/period
        - expires at
        - skill IDs with requirement levels
    - Keep status transitions out of generic `PUT`; use explicit publish/close/archive actions.

2. **Employer backend job persistence and domain model** `[DONE]`
    - Add employer persistence models/repositories for the existing company/job tables:
        - `CompanyDbo`
        - `CompanyEmployerDbo`
        - `JobDbo`
        - `JobSkillDbo`
        - `JobManagerDbo`
        - read-only `SkillDbo` mapped to `shared.skills`
    - Add enums/value types matching existing DB constraints:
        - company verification status
        - company employer role
        - job status
        - employment type
        - salary period
        - job skill requirement level
    - Add query methods that enforce the main access paths:
        - companies for employer
        - active jobs for employer
        - job by ID with company membership
        - job by ID where current employer can manage
        - shared skills by search query and by IDs
    - Avoid direct cross-service calls for skills if employer DB read access to `shared.skills` already exists; keep it read-only.

3. **Employer backend job service rules** `[DONE]`
    - Add a job feature package following the backend README conventions:
        - `controller/job`
        - `controller/request/job`
        - `controller/response/job`
        - `service/job`
        - `service/impl/job`
        - `persistence/model/job`
        - `persistence/repository/job`
        - `mapper/job`
        - `exception/job`
    - Implement service operations:
        - read job workspace
        - list jobs visible to current employer
        - create job
        - read job detail
        - update job draft/details
        - publish job
        - close job
        - archive job
        - search skills
    - Enforce access rules:
        - no company membership means no create/update/publish
        - `VIEWER` can read only
        - `MEMBER` can manage jobs they created/manage
        - `ADMIN` can manage company jobs
        - archived jobs should not appear in normal active lists unless requested
    - Enforce validation:
        - country code uppercase ISO alpha-2 when present
        - salary max >= salary min when both are present
        - skill IDs must exist in `shared.skills`
        - no duplicate skill IDs in one job request
        - each skill has exactly one requirement level
        - publish requires at least one `REQUIRED` skill
        - publish requires location or `remote_allowed = true`
        - closed/archived jobs cannot be published again in the first slice unless we explicitly support reopening
    - Keep operations transactional so job rows, job skills, and job manager links remain consistent.

4. **Employer backend controllers, route security, and OpenAPI** `[DONE]`
    - Add `EmployerJobController` for the public job endpoints.
    - Add an employer-facing skill search endpoint, either in the job controller or a small `EmployerSkillController`.
    - Update `EmployerRouteSecurityPolicy`:
        - `GET /api/employer/job-workspace`
        - `GET /api/employer/jobs`
        - `POST /api/employer/jobs`
        - `GET /api/employer/jobs/{jobId}`
        - `PUT /api/employer/jobs/{jobId}`
        - `POST /api/employer/jobs/{jobId}/publish`
        - `POST /api/employer/jobs/{jobId}/close`
        - `POST /api/employer/jobs/{jobId}/archive`
        - `GET /api/employer/skills`
    - Add CSRF ignores for state-changing job endpoints, matching current stateless downstream API patterns behind the gateway.
    - Add OpenAPI response annotations for success and common problem responses:
        - 400 validation error
        - 401/403 auth/access error
        - 404 job/company not found or inaccessible
        - 409 invalid status transition or publish blocked by company verification
    - Regenerate OpenAPI after implementation.

5. **Backend tests and seed data** `[DONE]`
    - Add focused employer backend tests for:
        - workspace state with verified company
        - workspace state with no company
        - workspace state with unverified company
        - create job as `ADMIN`
        - create job as `MEMBER`
        - reject create as `VIEWER`
        - automatic `job_managers` assignment on create
        - update only by company admin or job manager
        - publish requires verified company
        - publish requires at least one required skill
        - reject invalid skill IDs
        - close/archive status transitions
    - Keep the existing seeded demo employer as a verified company admin.
    - Add or adjust dev seed data only if needed for manual QA states:
        - one verified employer/company with jobs
        - one verified employer/company with no jobs
        - one unverified company employer
        - one viewer-only employer if useful
    - Avoid changing core migrations just for demo data unless table shape changes.

6. **Frontend generated clients and API wrappers** `[DONE]`
    - Regenerate OpenAPI clients with `./gradlew generateWebClients`.
    - Extend `apps/frontend/src/lib/api/employer.ts` with wrappers for:
        - read job workspace
        - list jobs
        - read job detail
        - create job
        - update job
        - publish job
        - close job
        - archive job
        - search employer skills
    - Export TanStack query options/keys and mutation helpers from the wrapper.
    - Keep generated-client quirks isolated in the handwritten wrapper.

7. **Frontend routes and navigation** `[DONE]`
    - Add job workspace routes under the authenticated employer area:
        - `/employer/jobs`
        - `/employer/jobs/new`
        - `/employer/jobs/[jobId]`
    - Update employer navigation/header config so jobs are easy to reach.
    - Keep `/employer/profile` focused on profile/settings.
    - Keep `/employer` lightweight for now:
        - either redirect/link to `/employer/jobs`
        - or render the job workspace as the main employer home until the matching dashboard replaces it
    - Do not redesign the dashboard plan in this step; revisit it after job creation is complete.

8. **Frontend job workspace UI** `[DONE]`
    - Build an operational job workspace, not a marketing page.
    - Suggested component home:
        - `apps/frontend/src/lib/ui/jobs/employer/`
        - or `apps/frontend/src/lib/ui/employer/jobs/` if that better matches implementation style
    - Workspace should show:
        - company/access state summary
        - create-job action when allowed
        - active jobs list
        - draft jobs list or status filter
        - empty state for no jobs
        - blocked state for no company/unverified company/viewer-only access
    - Job cards should show:
        - title/status/company
        - location/remote
        - employment type
        - top required skills
        - updated/published state
        - next action, e.g. edit, publish, view
    - Keep the UI dense, calm, and work-focused.

9. **Frontend job editor and publish flow** `[DONE]`
    - Build a job editor with clear sections:
        - basics
        - role description
        - requirements/responsibilities
        - skills by requirement level
        - location/remote
        - compensation
        - publish readiness
    - Reuse existing generic UI primitives and Tabler icons.
    - Add skill autocomplete using the employer skill search endpoint.
    - Support moving skills between `REQUIRED`, `PREFERRED`, and `NICE_TO_HAVE`.
    - Show validation inline and keep backend validation authoritative.
    - Make publish readiness a real checklist rather than a generic warning:
        - title present
        - description present
        - employment type selected
        - location present or remote enabled
        - at least one required skill
        - company verified for publish
    - Let drafts feel easy to save even when the job is not publish-ready yet.
    - Add save draft, publish, close, and archive actions where allowed.
    - Use optimistic UI only for low-risk state changes; otherwise prefer clear pending/success/error states.
    - Make mobile editing usable without horizontal overflow.

10. **Documentation updates required by implementation** `[DONE]`
    - Update `.agents/skills/frontend/SKILL.md` if new job route conventions or component folders are introduced.
    - Update `.agents/skills/backend/SKILL.md` only if job feature structure creates a new convention.
    - Update `docs/architecture/schemas/employer.md` only if the database schema changes.
    - Note in DONE/dashboard review that the dashboard should be revisited after this job creation feature lands.

11. **Manual QA guide for Adam** `[DONE]`
    - Document exactly what to test locally after implementation is complete.
    - Include the happy path:
        - sign in as the verified demo employer
        - open employer jobs workspace
        - create a draft job
        - add title, description, employment type, location/remote, and salary
        - add required and preferred skills
        - save draft
        - reopen the job
        - publish the job
        - edit a published job
        - close or archive the job
    - Include access checks:
        - no-company employer cannot create jobs
        - unverified-company employer can create/edit drafts, but cannot publish
        - viewer-only employer cannot create/edit/publish
        - member cannot edit another member's unmanaged job
        - admin can manage company jobs
    - Include validation checks:
        - publish without required skill
        - invalid salary range
        - invalid/missing location when remote is false
        - duplicate skill selection
        - invalid status transition
    - Include responsive/error checks:
        - empty jobs list
        - employer service unavailable
        - skill search unavailable
        - long job title/skill labels on mobile
