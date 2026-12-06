# Dashboard for Employers

Goal: get the app to the first real demo state where a candidate can build a profile and an employer can discover that profile for a specific job from an employer workspace.

Important product decision: this phase should **not** become the full company-registration, ATS, application pipeline, messaging, or AI-matching product. The demo target is narrower and stronger:
- Employers with a verified company context can select one of their published jobs.
- Employers can search/filter discoverable candidate profiles for that selected job.
- Employers can open a polished, privacy-safe candidate detail view in the context of that job.
- Employers can save/unsave candidates to a job-specific shortlist for later review.
- Matching provides a deterministic, explainable relevance score based primarily on the selected job's skills, role text, location/remote context, availability, experience, and profile completeness.

Prerequisite: the `# Employer job creation` feature should land first. This dashboard should consume the employer job/workspace model and matching-ready job context from that feature; it should not recreate job CRUD or company onboarding.

The matching service should own the employer-facing discovery workflow because it is the natural bridge between `employer.jobs` and `candidate.candidate_profiles`. The candidate service remains the source of truth for candidate visibility, anonymous mode, file references, and candidate profile snapshots. The employer service remains the source of truth for employer profile, company membership, company verification, jobs, job managers, and job skills. The storage service remains the source of truth for private file access; the dashboard must not expose candidate photo/CV downloads unless there is an explicit backend access path that re-checks candidate privacy.

## Plan review decisions

1. **Gate discovery behind employer trust and job context.**
    - A user with the `EMPLOYER` role is not enough by itself to browse candidates.
    - For this first demo, candidate discovery/save actions should require at least one non-deleted company membership with `VERIFIED` status.
    - Candidate discovery/save actions should also require a selected `PUBLISHED` job that the current employer can manage.
    - `NO_MANAGED_JOBS` is a dashboard-blocking state now that job creation exists; show a clear create/publish-job CTA instead of generic candidate browsing.
    - The seeded demo employer can satisfy this after the job-creation slice exists. A newly registered employer without a company or job should see setup/empty states, not candidate results.

2. **Keep saved candidates job-scoped in the first slice.**
    - Saving means "this employer saved this candidate for this job".
    - Store `job_id` as a required field, not nullable metadata.
    - Use a unique key on `(employer_user_id, job_id, candidate_user_id)`.
    - If team-wide or global saved-candidate lists are introduced later, add those deliberately with a separate model.

3. **Prevent privacy side channels.**
    - Search, filtering, scoring explanations, and result snippets must use the candidate-service privacy projection.
    - Hidden values such as anonymous full names, hidden company names, photos, or CV file IDs must not influence search matches in ways an employer can probe.

4. **Do not leak private file access by accident.**
    - Candidate cards/details may show `hasPhoto` or `hasCv`.
    - Return a photo/CV file ID or download URL only if this slice also adds a matching/storage access path that revalidates employer access and candidate visibility at request time.
    - Safe default for this dashboard slice: render initials for photos when no access path exists, and do not show a CV download action yet.

5. **Document the route-security reality while implementing.**
    - Existing code lists internal endpoints in each service route policy even though the backend README says internal routes should not be listed.
    - For this feature, add explicit route-security entries for new internal endpoints and update the docs in the implementation pass so future work does not copy the wrong rule.

## Steps

1. **Backend contract design and OpenAPI shape** `[DONE]`
    - Define the public employer dashboard API surface before implementation.
    - Public matching endpoints:
        - `GET /api/matching/employer/dashboard`
        - `GET /api/matching/employer/jobs/{jobId}/candidates`
        - `GET /api/matching/employer/jobs/{jobId}/candidates/{candidateUserId}`
        - `POST /api/matching/employer/jobs/{jobId}/saved-candidates/{candidateUserId}`
        - `DELETE /api/matching/employer/jobs/{jobId}/saved-candidates/{candidateUserId}`
    - Public matching endpoints require the `EMPLOYER` role.
    - Dashboard should return a useful state even when discovery is unavailable:
        - employer user ID
        - discovery access state, e.g. `READY`, `NO_COMPANY`, `UNVERIFIED_COMPANY`
        - job context state, e.g. `HAS_JOBS`, `NO_MANAGED_JOBS`
        - company summary when available
        - published jobs available for matching
        - default/selected job ID when one can be inferred safely
        - saved candidate count for the selected/default job
        - total discoverable candidate count only when discovery and job context are allowed
    - `NO_MANAGED_JOBS` means candidate discovery is unavailable until the employer creates/publishes a job.
    - Candidate list filters should support:
        - free-text query against privacy-safe fields only
        - skill IDs
        - availability status
        - country code
        - minimum years of experience
        - saved-only for the selected job
        - `limit` and `offset`, with a conservative max limit such as 100
    - Candidate cards should include only employer-safe fields:
        - candidate user ID
        - identity mode, e.g. `NAMED` or `ANONYMOUS`
        - display label or anonymous label
        - headline
        - primary role title
        - city/country
        - years of experience
        - availability status
        - top skills
        - job-specific relevance score
        - 2-3 score factors
        - saved state for the selected job
        - profile completeness signal
        - photo availability, not a raw file ID unless a backend access path exists
    - Candidate detail should include richer but still privacy-aware data:
        - summary
        - previous roles with anonymous-safe company projection
        - skills
        - availability and location
        - job-specific score factors
        - saved state for the selected job
        - `hasCv`, not a raw CV file ID unless a backend access path exists
    - Keep the first contract deterministic and boring. AI scoring can be layered on later.

2. **Matching service gateway, security, and downstream-client plumbing** `[DONE]`
    - Add `app.services.matching.base-url` to the gateway config.
    - Route `/api/matching/**` through the gateway to the matching service.
    - Add/update gateway routing tests for `/api/matching/**`.
    - Add matching route-security rules:
        - `GET /api/matching/status` remains public.
        - employer dashboard/candidate endpoints require `EMPLOYER`.
        - CSRF should ignore matching `POST`/`DELETE` endpoints to match the current SPA API pattern: the browser calls the gateway with the session cookie, the gateway relays a short-lived internal token downstream, and there is no CSRF-token form mechanism.
    - Add matching service config for downstream service base URLs:
        - `app.services.candidate.base-url`
        - `app.services.employer.base-url`
        - `app.services.storage.base-url` only if this slice implements file proxy/download access
    - Matching must create downstream internal tokens from the **current employer principal** received from the gateway, not from a generic system user, so employer/candidate internal services can authorize the real request.
    - Add request-id propagation and short, explicit downstream failure handling.

3. **Candidate service internal discovery snapshots** `[DONE]`
    - Add a read-only discovery feature under the candidate service.
    - Suggested endpoints:
        - `GET /api/internal/candidate/discovery/profiles`
        - `GET /api/internal/candidate/discovery/profiles/{candidateUserId}`
    - Add explicit route-security entries for these internal endpoints; require an authenticated internal principal with `EMPLOYER` or `ADMINISTRATOR`.
    - Enforce candidate visibility in the candidate service:
        - exclude soft-deleted profiles
        - exclude `discoverable = false`
        - exclude `profile_visibility = PRIVATE`
    - Define first-slice visibility semantics:
        - `PUBLIC`: named profile fields can be returned unless anonymous mode is enabled.
        - `LIMITED`: profile can appear in discovery, but contact/file access remains withheld.
        - `PRIVATE`: profile never appears in discovery.
    - Apply anonymous-mode projection at the source:
        - hide full name
        - hide photo file ID / photo access
        - hide or generalize previous-role company names
        - do not include hidden fields in search text or scoring explanations
    - Return skill IDs and names so matching can score without direct candidate DB access.
    - Return profile completeness inputs in a coarse, non-sensitive way, e.g. booleans/counts rather than raw hidden fields.
    - Add focused tests for visibility, anonymous projection, limited visibility, search-side-channel behavior, and detail access.

4. **Employer service internal company/job context** `[DONE]`
    - Reuse the employer job creation feature's company/job persistence, service rules, and matching-ready job model.
    - Do not add duplicate dashboard-only job persistence or public job CRUD in this slice.
    - Suggested endpoints consumed by matching:
        - `GET /api/internal/employer/context/me`
        - `GET /api/internal/employer/jobs`
        - `GET /api/internal/employer/jobs/{jobId}/matching-context`
    - Add explicit route-security entries for these internal endpoints; require an authenticated internal principal with `EMPLOYER` or `ADMINISTRATOR`.
    - Return:
        - employer user ID
        - discovery access state (`READY`, `NO_COMPANY`, `UNVERIFIED_COMPANY`, `PROFILE_MISSING`, etc.)
        - job context state (`HAS_JOBS`, `NO_MANAGED_JOBS`)
        - company ID/name/verification status
        - employer company role
        - managed `PUBLISHED` jobs for the selector
        - job skills with skill IDs, names, and requirement levels
        - job status, country code, location, and remote flag for scoring
    - Enforce that the current employer can only run matching for company jobs they are allowed to manage.
    - Enforce that candidate matching can only run for `PUBLISHED` jobs, not drafts/closed/archived jobs.
    - Enforce soft-delete and verification boundaries.
    - Add tests for company membership, job manager/admin access, unverified companies, missing company membership, job status boundaries, and job access boundaries.

5. **Matching service persistence for saved candidates** `[DONE]`
    - Add Flyway schema for `matching.saved_candidates`.
    - Update `docs/architecture/schemas/matching.md` in the same implementation pass.
    - Proposed first-slice columns:
        - `employer_user_id`
        - `job_id`
        - `candidate_user_id`
        - `created_at`
    - Use `PRIMARY KEY (employer_user_id, job_id, candidate_user_id)` or an equivalent unique constraint.
    - Add indexes for employer/job saved lists and candidate lookup.
    - Keep saved candidates in matching because it is an employer-job-to-candidate cross-domain workflow.
    - Make save idempotent and unsave idempotent.
    - Before saving, verify:
        - employer discovery access is currently allowed
        - `job_id` belongs to the employer context and is `PUBLISHED` for matching
        - candidate is currently discoverable to this employer
    - If a saved candidate later becomes private/non-discoverable, hide them from saved-only results rather than leaking stale details.
    - Add repository/service tests for save, unsave, duplicate save, saved state lookup by job, and saved-only filtering by job.

6. **Matching service deterministic search, scoring, and orchestration** `[DONE]`
    - Implement the public matching endpoints from step 1.
    - Matching should call candidate internal discovery endpoints and employer internal context endpoints with the existing internal token flow.
    - Dashboard flow:
        - get employer context first
        - if discovery access is not `READY`, return dashboard state without fetching candidates
        - if job context is `NO_MANAGED_JOBS`, return dashboard state with a create/publish-job CTA and do not fetch candidates
        - if discovery access is `READY` and job context is `HAS_JOBS`, return company/jobs/saved counts and lightweight discovery counts for the selected/default job
    - Candidate list flow:
        - require and validate `jobId` through employer context
        - fetch privacy-projected candidate snapshots
        - apply saved-only and remaining filters
        - score against the selected job
        - sort deterministically
        - paginate after sorting
    - Candidate detail flow:
        - require and validate `jobId` through employer context
        - fetch one privacy-projected candidate snapshot
        - re-check current employer access and selected job context
        - include saved state and score factors
    - First scoring model should produce a 0-100 relevance score:
        - required job skill matches weigh most
        - preferred/nice-to-have job skill matches weigh less
        - role/headline text match adds a small boost
        - matching country or remote-compatible location adds a small boost
        - `ACTIVELY_LOOKING` adds a boost
        - years-of-experience fit adds a small boost
        - profile completeness adds a small boost
    - Return explainable score factors in the response so the UI can show why someone matched.
    - Tie-breakers should be stable, e.g. score desc, saved desc, updated/profile completeness desc, candidate ID asc.
    - Add tests for scoring order, filter behavior, pagination, job access validation, and privacy-safe search.

7. **Generated clients and frontend API wrappers** `[DONE]`
    - Regenerate OpenAPI clients after backend endpoints exist with `./gradlew generateWebClients`.
    - Add handwritten wrappers under `apps/frontend/src/lib/api/matching.ts`.
    - Add a server-side wrapper only if the employer dashboard initial load is server-rendered.
    - Keep generated-client quirks isolated in wrappers, as with upload handling.
    - Add query keys/options for dashboard, candidate list, candidate detail, and saved candidate mutations.
    - Update route config only if new employer sub-routes are introduced. The first dashboard should probably replace `/employer`.

8. **Employer dashboard shell and navigation** `[DONE]`
    - Replace the current light employer home placeholder with the real dashboard surface.
    - `/employer` is now the daily overview for job activity and next actions.
    - `/employer/search` is the job-scoped candidate search workspace.
    - First screen should be a working job-centric overview, not a landing page.
    - Use existing frontend primitives and visual rules:
        - bright operational surfaces
        - deep navy for strong actions
        - sky blue as an accent
        - Tabler icons through the existing icon dependency
        - no marketing hero treatment for the authenticated dashboard
    - Suggested component home:
        - `apps/frontend/src/lib/ui/dashboard/employer/`
        - or another employer-specific folder that matches nearby profile structure
    - Layout:
        - compact dashboard summary band
        - company/access-state area
        - prominent job action cards
        - create/edit job link back to the employer job workspace
        - candidate search/filter rail on `/employer/search`
        - candidate results list/grid on `/employer/search`
        - saved-only toggle and saved count on `/employer/search`
        - linkable detail page under `/employer/candidates/{candidateUserId}`
    - Handle `NO_COMPANY` and `UNVERIFIED_COMPANY` as discovery-blocking dashboard states without building company registration.
    - Handle `NO_MANAGED_JOBS` as a discovery-blocking state with a clear route to create or publish the first job.

9. **Candidate search result cards** `[DONE]`
    - Build polished candidate cards for employer review.
    - Include:
        - avatar initials or privacy-safe photo when a backend access path exists
        - anonymous identity treatment when needed
        - headline and primary role
        - location and experience
        - availability badge
        - top skills
        - score and 2-3 score reasons
        - save/unsave action
        - open detail action
    - Respect privacy projection from the backend; do not reconstruct hidden fields in the UI.
    - Avoid layout shift from long names, long skill labels, or changing saved state.

10. **Candidate detail drawer/page for employers** `[DONE]`
    - Add an employer-facing candidate detail view.
    - Recommended first implementation: side drawer on desktop, full-page/modal-like sheet on mobile.
    - Show:
        - summary
        - skills
        - previous roles with privacy-safe company handling
        - availability and visibility context
        - score reasons
        - saved state and save/unsave action
        - CV availability only if allowed by backend contract
    - Show a CV download/open action only if the backend implements an employer-safe file access path in this same slice.
    - This is the main demo moment, so polish matters.

11. **Saved candidates workflow** `[DONE]`
    - Wire save/unsave mutations into cards and detail view.
    - Add saved-only filter for the selected job.
    - Add optimistic UI where it is safe.
    - Make failed optimistic saves roll back cleanly.
    - Show clear empty states:
        - no candidates match filters
        - no saved candidates yet for this job
        - no verified company context
        - no published jobs available for matching yet

12. **Demo data and local verification path** `[DONE]`
    - Expand seed data enough to make employer search feel real.
    - Add additional auth demo users for seeded candidates so IDs remain coherent across services.
    - Add several candidate profiles with different skills, experience levels, locations, availability, and privacy settings.
    - Reuse jobs created/seeded by the employer job creation feature, and add or adjust only the jobs needed to produce visibly different ranking results.
    - Keep new demo-only users/profiles in dev seed data unless a schema/catalog migration is truly required.
    - Ensure demo data includes:
        - at least one strong frontend match
        - one strong backend/platform match
        - one partial match
        - one different-country/remote-compatible match
        - one hidden/private candidate that should not appear
        - one non-discoverable candidate that should not appear
        - one anonymous candidate that appears with privacy-safe fields
        - one employer with a verified company
        - one published job available for matching for the happy path
        - one draft/closed/archived job that should not be selectable for matching
        - one employer without a valid company context, if useful for empty-state QA

13. **Documentation updates required by implementation** `[DONE]`
    - Update `docs/architecture/schemas/matching.md` when `matching.saved_candidates` is added.
    - Update `.agents/skills/backend/SKILL.md` gateway routing table to include `/api/matching/**`.
    - Reconcile the internal-endpoint security documentation with the current route-policy implementation.
    - Update `docs/architecture/schemas/employer.md` only if the implementation changes employer table shape.
    - Update storage docs only if this feature adds employer-safe photo/CV access.

14. **Polish, error states, and final demo pass** `[DONE]`
    - Add loading, unavailable, retry, and partial-empty states for dashboard queries.
    - Make all filters usable on mobile and desktop.
    - Ensure cards/detail text does not overflow.
    - Verify anonymous candidates never leak name/photo/company names/CV access.
    - Verify private and non-discoverable candidates never appear in normal or saved-only views.
    - Verify an unverified/no-company employer cannot browse candidates.
    - Run targeted backend compile/tests for touched modules.
    - Run `./gradlew generateWebClients` after OpenAPI changes.
    - Run frontend validation from `apps/frontend`, at minimum `pnpm.cmd check`.

15. **Manual QA guide for Adam** `[DONE]`
    - Document exactly what to test locally after implementation is complete.
    - Include the happy path:
        - sign in as a candidate
        - edit profile basics, skills, work history, photo, and CV
        - save candidate profile
        - sign in as the verified demo employer
        - create or open a published job from the job creation workflow
        - open employer dashboard
        - open candidate search from a job card
        - select the job
        - filter candidates by skills, availability, and country
        - open candidate detail
        - save and unsave a candidate for that job
    - Include privacy checks:
        - private candidates do not appear
        - non-discoverable candidates do not appear
        - anonymous candidates appear without name/photo/company leakage
        - CV download/open action appears only if the backend access path exists and allows it
    - Include trust/access checks:
        - employer without a verified company cannot browse candidates
        - employer with no published jobs available for matching cannot browse candidates and sees the job creation CTA
        - invalid job ID or job from another company cannot be used as matching context
        - draft/closed/archived jobs cannot be used as matching context
    - Include empty/error state checks:
        - no matching candidates
        - no saved candidates for the selected job
        - no published jobs available for matching yet
        - candidate service unavailable
        - employer service unavailable
        - matching service unavailable
        - storage unavailable, if photo/CV access is implemented
    - Include expected demo data accounts and which seeded candidates/jobs should produce strong or weak matches.

## Cleanup

1. **Unify employer candidate cards with candidate profile preview** `[todo]`
    - The candidate profile editor preview should eventually render the same candidate-facing card/detail components that employers actually see.
    - Do not block the first employer dashboard implementation on this.
    - After the employer candidate card/detail components are stable, extract reusable presentation components for:
        - candidate summary card
        - candidate detail/profile preview
        - skills and work-history display
        - avatar/anonymous identity rendering
    - Candidate profile edit can then use those components in preview mode so candidates see the real employer-facing representation of their profile.
    - Keep privacy behavior explicit: candidate self-preview may show "what employers see" and clearly respect anonymous/private/discoverable settings.

2. **Revisit company registration and employer onboarding** `[todo]`
    - This dashboard intentionally depends on seeded/verified company context and the employer job creation feature for the demo.
    - The real company creation, verification request, invitations, and support/admin review flow should be planned separately under "Register of the Company".
