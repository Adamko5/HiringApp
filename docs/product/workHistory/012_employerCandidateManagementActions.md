# Employer Candidate Management Actions

The employer dashboard now has a reusable candidate action bar on candidate cards and the candidate detail page. Save/unsave, employer notes, internal status, employer-side invitations, activity, and assignment scaffolding exist, but the larger dashboard/workflow feature is not release-complete yet.

Planning status:

- The Step 1-14 concrete plan below is the current source of truth for the employer candidate-management/dashboard feature.
- Status labels must describe shipped behavior, not aspiration. Anything marked partial still needs implementation review before handoff.
- Implement remaining work in independently compilable slices; each slice must keep backend tests green and add the usual work-history entry when code lands.
- The older `Employer Dashboard Evolution` section near the end of this file is preserved as historical seed context, but Steps 1-14 supersede it wherever the two differ.

## Planned implementation sequence

1. Foundation and ownership decisions `[accepted]`
   - Treat this as the employer-candidate management layer, not just a dashboard UI refresh.
   - Decide the owner for job-scoped employer-candidate workflow data: current likely candidates are `matching` for now or a future dedicated recruiting/workflow service.
   - Define whether notes, statuses, assignments, and shortlists are personal to one employer user or shared across the company/job team.
   - Keep candidate privacy, employer company membership, matching/search, notifications, and email as separate owned concerns that integrate through explicit contracts.

2. Backend workflow model before frontend UI `[locked]`
   - Design real backend models for candidate review records per job/candidate/employer or job/candidate/company scope.
   - Model saved/shortlisted state, pipeline status, notes, assignments, and activity events explicitly.
   - Do not add UI-only labels or overload the existing saved-candidates table with unrelated workflow state.
   - Plan migrations, repository boundaries, service APIs, DTOs, Mappie-backed mappers, and tests before adding the main UI.

3. Scalability and search/read-model strategy `[locked]`
   - Review the current matching implementation, which scores/filter candidates in memory after fetching discovery snapshots.
   - Decide what must change now versus what can remain demo-scale for one more iteration.
   - Plan a path toward indexed, paginated, privacy-safe candidate discovery or a matching read projection before dashboard data needs grow too large.
   - Avoid adding dashboard summaries that require repeated full candidate scans.

4. Domain events, notifications, and email behavior `[accepted]`
   - Define domain events first, then decide notification/email consumers.
   - Candidate showed interest -> notify employer.
   - Employer saved/shortlisted candidate -> notify candidate only if product/privacy rules allow it.
   - Pipeline/status changes -> notify candidate only for candidate-visible statuses.
   - Assignments and internal notes should usually stay employer-internal unless explicitly designed otherwise.
   - For each event, define producer service, recipient, notification type, email eligibility, dedupe key, payload, and privacy constraints.

5. Frontend architecture/refactor before feature pile-on `[partial]`
   - Extract the current large employer dashboard/search/detail pages into deliberate components before adding more workflow features.
   - Candidate cards, candidate detail, action bar, status controls, notes, activity timeline, shortlist summary, job activity overview, loading states, and empty states should each have clear component ownership.
   - Route files should orchestrate data loading and page composition, not accumulate business logic.
   - Use existing generic UI primitives and add new employer-specific primitives only when they clarify the structure.

6. Candidate notes for employers `[done]`
   - Let an employer write private notes about a candidate in the context of a job.
   - Decide whether notes are personal to the employer user or shared across the company/job team.
   - Notes should feed an internal activity timeline but should not automatically become candidate-visible notifications.

7. Pipeline/status management `[done]`
   - Add a simple employer-side candidate pipeline for a job.
   - Keep saved/shortlist separate from pipeline status; `SAVED` must not become a user-selectable status.
   - First internal statuses should be reviewed around `REVIEWING`, contact planning/contacted, interviewing, offer planning, rejected-internal, and hired-internal semantics.
   - This should become a real model with audit/activity history, not just a UI label on saved candidates.

8. Candidate messaging/contact/invitation flow `[partial]`
   - Decide when an employer can message, contact, or invite a candidate.
   - Respect candidate privacy, anonymous mode, direct-message preferences, and future consent rules.
   - Notify the candidate only when a real candidate-visible workflow exists and preferences allow it.

9. Team handoff and assignment `[partial]`
   - Allow a recruiter/hiring manager to assign a candidate review to another employer user.
   - This depends on company invitations/team management and role-based access rules.
   - Assignment changes should appear in employer-internal activity and may notify the assigned employer.

10. Activity timeline `[partial]`
   - Show shortlist, note, status-change, invitation/interest, and assignment events on the candidate detail page.
   - Keep employer-private activity separate from candidate-visible events.
   - Use activity events as notification producers only after the underlying workflow is real.

11. Candidate/employer notification producers `[partial]`
   - Candidate shows interest -> notify employer.
   - Employer saves/shortlists candidate -> keep candidate notifications disabled unless an explicit product/privacy decision later enables `CANDIDATE_SAVED_YOU`.
   - Application or pipeline status changes -> notify candidate only for visible statuses.
   - Matching events -> notify relevant users only when a real product event exists.
   - Keep producers scoped to the feature that owns the domain event.

12. Candidate interest alert emails `[partial]`
   - Batch/digest pattern: aggregate interest alerts per employer and send a single daily email instead of one per candidate.
   - May need a separate scheduled job in the relevant service.
   - Respect notification EMAIL preferences and unsubscribe behavior from the email infrastructure.

13. Dashboard/read surface evolution `[partial]`
   - The dashboard should become a read surface over well-owned workflow state, not the place where the workflow is invented.
   - Show job activity, pipeline summaries, shortlist summaries, assignments, and urgent next actions after the backend workflow model exists.
   - Keep `/employer/search` focused on "who fits this job?" and `/employer` focused on "what should I do next?"

14. Verification and manual QA plan `[pending]`
   - Treat backend tests as the hard release gate for every implemented workflow rule and cross-service boundary.
   - Keep frontend/manual checks short and targeted to changed dashboard/search/detail paths.
   - Include only the privacy, employer access, notification/email preference, empty-state, and stale hidden-candidate checks that apply to the shipped slice.
   - End with a concise work-history entry and a short "what to try in the app" handoff.

## Concrete implementation steps

1. Lock the accepted decisions `[done]`
   - Owner: first workflow slice lives in `matching`.
   - Aggregate: `CandidateReview`.
   - Scope: one active review per `(company_id, job_id, candidate_user_id)`.
   - Shortlist: team-visible, stored on `candidate_reviews.shortlisted`.
   - `saved_candidates`: temporary compatibility mirror only.
   - Notes/status/activity/assignment: employer-internal.
   - Viewer: no first-slice access to internal workflow data.
   - Candidate notifications: none for save, shortlist, notes, or internal statuses.
   - Assignment: not an access grant; defer until employer exposes assignable-member context.

2. Finish the Step 2 backend model `[done]`
   - Normalize the current partial implementation before adding more behavior.
   - Migration:
     - Use `matching.candidate_reviews`.
     - Use `matching.candidate_review_notes`.
     - Use `matching.candidate_review_activities`.
     - If the current partial migration uses shorter names such as `review_notes` or `review_activities`, rename them before building more code.
     - `candidate_reviews` columns:
       - `id`, `company_id`, `job_id`, `candidate_user_id`
       - `shortlisted boolean not null default false`
       - `status varchar not null default 'REVIEWING'`
       - `assigned_employer_user_id uuid null` only when Step 9 lands
       - `version`, `last_activity_at`, `created_at`, `updated_at`, `deleted_at`
     - `candidate_review_notes` columns:
       - `id`, `review_id`, `author_employer_user_id`, `updated_by_employer_user_id`
       - `body`, `visibility`, `client_request_id`, `version`, timestamps, `deleted_at`
     - `candidate_review_activities` columns:
       - `id`, `review_id`, `company_id`, `job_id`, `candidate_user_id`
       - `actor_type`, `actor_user_id`, `activity_type`
       - `payload_version`, `payload jsonb`, `occurred_at`, `created_at`
     - Use partial unique index for one active review per `(company_id, job_id, candidate_user_id)` where `deleted_at is null`.
     - Add indexes for job reviews, shortlisted reviews, status counts, notes by review, and activities by review.
     - Keep note body max length at 3000 characters.
   - Persistence:
     - `CandidateReviewDbo` with `@Version`, `shortlisted`, `status`, `lastActivityAt`, timestamps, `deletedAt`.
     - `CandidateReviewNoteDbo` with `@Version`, author/updater IDs, `TEAM_INTERNAL`, client request id, soft delete.
     - `CandidateReviewActivityDbo` append-only with actor type, activity type, `payloadVersion`, JSON payload, and `occurredAt`.
     - Repositories for review, note, and activity reads used by the first slice.
     - Enums:
       - `CandidateReviewStatus`: `REVIEWING`, `CONTACT_PLANNED`, `CONTACTED_INTERNAL`, `INTERVIEWING`, `OFFER_PLANNED`, `REJECTED_INTERNAL`, `HIRED_INTERNAL`
       - `NoteVisibility`: `TEAM_INTERNAL`
       - `ActorType`: `EMPLOYER_USER`, `CANDIDATE_USER`, `SYSTEM`
       - `ReviewActivityType`: `REVIEW_CREATED`, `SHORTLIST_CHANGED`, `STATUS_CHANGED`, `NOTE_ADDED`, `NOTE_EDITED`, `NOTE_DELETED`, later invitation/assignment types
   - Service:
     - Keep `CandidateReviewService` focused; split helpers if it grows further.
     - Validate employer company/job access before every read or mutation.
     - Use employer review/job context for workflow writes once available; until then, document published/matching-eligible job restriction.
     - Validate candidate discoverability only when creating a new review.
     - Existing reviews may remain readable when the candidate becomes hidden, but must not return stale candidate profile fields.
     - Reject `VIEWER` mutations.
     - Create review from shortlist with `REVIEWING`, `shortlisted = true`, `REVIEW_CREATED` source `SHORTLIST`.
     - Create review from first note with `REVIEWING`, `shortlisted = false`, `REVIEW_CREATED` source `NOTE`.
     - Write `SHORTLIST_CHANGED` only when shortlist value changes.
     - Activity payloads must be tiny and safe:
       - review created: `{ "source": "SHORTLIST" | "NOTE" | "EXPLICIT_REVIEW" }`
       - shortlist changed: `{ "shortlisted": true | false }`
       - status changed: `{ "fromStatus": "...", "toStatus": "..." }`
       - note events: `{ "noteId": "..." }`
     - Never store candidate profile fields, note bodies, invitation messages, emails, phone numbers, file IDs, or localized labels in activity payloads.
     - Do not implement assignment until assignable-member context exists.
   - Compatibility:
     - Existing saved-candidate endpoints delegate to review shortlist behavior.
     - Old personal saved rows must not override `candidate_reviews.shortlisted`.
     - Unshortlist reconciles compatibility rows for the job/candidate pair.
   - API:
     - Expose only endpoints needed by the implemented slice.
     - Do not expose notes/status/activity endpoints until Steps 6, 7, and 10 respectively.
     - Use Mappie-backed mappers for DTO mapping.
     - Controllers stay thin.
     - Planned route ownership:
       - `GET /api/matching/employer/jobs/{jobId}/reviews`
       - `GET /api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}`
       - `PUT /api/matching/employer/jobs/{jobId}/reviews/{candidateUserId}/shortlist`
       - `GET /api/matching/employer/review-summary`
       - Step 6 adds note endpoints.
       - Step 7 adds status endpoints.
       - Step 10 adds activity endpoint.
     - Mutation DTOs for existing reviews carry expected `version`, except old saved-candidate compatibility endpoints.
     - Use ProblemDetail-style errors:
       - `400` invalid body/query/version/status/cursor
       - `403` authenticated user lacks company/job permission
       - `404` inaccessible job/review/note/candidate
       - `409` stale version or invalid state transition
       - `502` downstream employer/candidate dependency failure
   - Tests:
     - Migration applies.
     - Partial unique active-review index works.
     - Concurrent get-or-create resolves to one review.
     - Save/unsave compatibility stays consistent with team shortlist.
     - Viewer cannot mutate.
     - Member can mutate only managed jobs.
     - Admin can mutate company jobs.
     - Hidden candidate cannot create a new review.
     - Existing hidden candidate review returns metadata only.
     - Activity payload does not contain note bodies or candidate private fields.
     - No notifications/emails are produced.

3. Remove the dashboard full candidate scan `[partial]`
   - Done:
     - Add candidate internal count endpoint: `GET /api/internal/candidate/discovery/profiles/count`.
     - Count discoverable, non-private, non-deleted profiles without loading full profile graphs.
     - Matching dashboard calls the count endpoint instead of full profile discovery when discovery is `READY` and job context is `HAS_JOBS`.
     - `/employer` no longer needs the full candidate discovery list for the discoverable-candidate count.
   - Remaining:
     - Add a backend test proving dashboard count does not call the full candidate list.
     - Split `/employer/dashboard` and `/employer/search-context` once Step 13 resumes.
   - Keep full in-memory scoring only for `/employer/search` until a projection trigger fires.
   - Projection triggers:
     - discoverable candidate count above 500
     - search p95 above 800ms
     - candidate discovery payload above 1 MB
     - deep pagination, saved-only pagination, or multi-job summaries are needed
     - dashboard tries to show candidate lists from discovery/search instead of workflow IDs
   - Future scale path:
     - `matching.candidate_discovery_projection`
     - `matching.candidate_discovery_projection_skills`
     - no hidden names, hidden company names, raw CV text, file IDs, contact details, or private content
     - candidate service remains final authority for detail/profile visibility
   - Enforce search limits:
     - `limit <= 100`, otherwise `400`.
     - `offset <= 2000`, otherwise `400`.
     - query length `<= 500`, otherwise `400`.
     - distinct skill filters `<= 50`, otherwise `400`.
   - Search `total` must mean exact total for the current mode; approximate totals need a separate name or must be omitted.
   - Dashboard counts come from workflow aggregates, not candidate search results.

4. Keep notification/email behavior activity-only for the first slice `[done]`
   - Review created: activity only.
   - Shortlist changed: activity only.
   - Note events: activity only, no note body in activity payload.
   - Internal status changes: activity only when Step 7 ships.
   - Assignment notification: Step 9 only, in-app only unless email is explicitly approved later.
   - No candidate notification for save/shortlist.
   - No direct calls from matching to email service.
   - No notification outbox until candidate-visible or product-critical producers ship.
   - Payload rules for future notifications:
     - `payloadVersion` is integer `1`.
     - Payload includes stable IDs only: `companyId`, `jobId`, `candidateUserId`, `reviewId`, `activityId`, etc.
     - Payload never includes note bodies, private candidate fields, file IDs, direct contact details, or internal status names in candidate-visible notifications.
   - Dedupe key shape:
     - `matching:{eventName}:{recipientUserId}:{companyId}:{jobId}:{candidateUserId}:{eventId}`
   - Outbox escalation:
     - Add `matching.workflow_notification_outbox` before candidate-visible invitation, candidate interest, or application-status producers become production-critical.
     - Outbox statuses: `PENDING`, `SENDING`, `SENT`, `SUPPRESSED`, `FAILED`, `DEAD`.

5. Refactor current frontend structure before adding workflow UI `[partial]`
   - Extract shared candidate helpers in `apps/frontend/src/lib/ui/employer/candidates/candidate-view-models.ts`.
   - Extract search components under `apps/frontend/src/lib/ui/employer/search`.
   - Extract candidate detail components under `apps/frontend/src/lib/ui/employer/candidates`.
   - Extract dashboard components under `apps/frontend/src/lib/ui/employer/dashboard`.
   - Keep route files as orchestrators only.
   - Keep API calls inside `$lib/api` wrappers.
   - Do not create placeholder workflow components before backend data exists.
   - Keep current behavior stable while extracting.
   - Concrete components:
     - search: `CandidateSearchPage`, `CandidateSearchFilters`, `CandidateSearchSummary`, `CandidateSearchResults`, `CandidateResultCard`, `CandidateSearchEmptyState`, `CandidateSearchState`
     - detail: `CandidateDetailPage`, `CandidateDetailHeader`, `CandidateSummaryPanel`, `CandidatePreviousRolesPanel`, `CandidateScorePanel`, `CandidateSkillsPanel`, `CandidateAccessPanel`
     - dashboard: `EmployerDashboardPage`, `EmployerDashboardState`, `EmployerReadinessSummary`, `EmployerJobActivityList`, `EmployerJobActivityCard`, `EmployerTodayPanel`, `EmployerShortlistSummary`
   - View models must not preserve whole raw DTOs by default.
   - Preserve `jobId` in candidate detail links.
   - Unknown enum values render safe fallback labels.
   - Anonymous/unavailable candidates must not leak hidden identity fields.
   - Current state:
     - Candidate detail now composes workflow panels, but the planned search/detail/dashboard component extraction has not landed.
     - Route files still contain substantial layout and business composition.
   - Remaining:
     - Complete the component extraction before adding more dashboard widgets.
     - Move enum label/fallback logic out of route markup and panel-local ad hoc helpers.

6. Implement employer notes `[done]`
   - Backend:
     - Add note list/add/update/delete endpoints.
     - Add request/response DTOs and Mappie mapper.
     - Add `clientRequestId` idempotency for create.
     - Require expected note version for update/delete.
     - Soft-delete notes.
     - Write note activities without note bodies.
     - Endpoints:
       - `GET /jobs/{jobId}/reviews/{candidateUserId}/notes`
       - `POST /jobs/{jobId}/reviews/{candidateUserId}/notes`
       - `PATCH /review-notes/{noteId}`
       - `DELETE /review-notes/{noteId}?expectedVersion=...`
     - List is keyset-ready: newest first, default limit 20, max 50.
     - Adding the first note may create a review but must not shortlist.
     - Same-body edit is a no-op and writes no activity.
   - Frontend:
     - Add `CandidateNotesPanel`, composer, list, item, editor.
     - Wire the candidate action bar note action to candidate detail `#notes`.
     - Do not load notes per search card.
     - Use `RichTextarea` and `RichTextareaDisplay`.
     - Do not put note body in URL, toast dedupe keys, console logs, analytics, notification payloads, or activity payloads.
   - Tests:
     - Validation, idempotency, optimistic locking, permissions, soft delete, no notifications.

7. Implement internal pipeline status `[done]`
   - Backend:
     - Add explicit start-review endpoint if needed.
     - Add status change endpoint with expected review version.
     - Keep statuses internal-only.
     - Do not add `SAVED` as a status.
     - Same-status update is a no-op.
     - Write `STATUS_CHANGED` activity only for real changes.
     - Endpoints:
       - `POST /jobs/{jobId}/reviews/{candidateUserId}/start`
       - `PATCH /jobs/{jobId}/reviews/{candidateUserId}/status`
       - `GET /jobs/{jobId}/reviews`
     - Response includes `reviewId`, `status`, `shortlisted`, `version`, `canChangeStatus`, `allowedNextStatuses`.
     - First slice may allow permissive internal transitions, but backend owns the transition rule.
     - Candidate-hidden existing review status may remain readable; creating/changing unavailable candidate reviews needs explicit policy.
   - Frontend:
     - Add status panel/control/badge on candidate detail.
     - Search cards may show status only if returned cheaply.
     - Do not fetch status per card.
   - Tests:
     - Transitions, conflicts, permissions, no candidate notifications, no profile leakage.

8. Implement job invitation workflow `[partial]`
   - Backend:
     - Add invitation table and endpoints only after candidate eligibility is defined.
     - Keep invitation separate from chat and direct contact.
     - Candidate can accept, decline, or leave pending.
     - Acceptance creates candidate-interest workflow state.
     - Table: `matching.candidate_review_invitations`.
     - Statuses: `PENDING`, `ACCEPTED`, `DECLINED`, `EXPIRED`, `CANCELLED`.
     - One pending invitation per company/job/candidate.
     - Message max length 1200 characters, optional but non-blank if present.
     - Candidate response uses expected version.
     - Candidate direct contact details are never exposed.
   - Notification:
     - Add `JOB_INVITATION_RECEIVED` only when invitation routes exist.
     - Prefer outbox before production candidate-visible sends.
   - Frontend:
     - Employer invitation panel on candidate detail.
     - Candidate invitation list/detail surface.
   - Tests:
     - Eligibility, duplicate pending invitation, candidate ownership, notification payload privacy.
   - Current state:
     - Employer can create/cancel invitations and see employer-side invitation history.
     - Candidate accept/decline service methods exist, but candidate-facing controller/routes are not wired.
     - Candidate notification sending is intentionally disabled until a candidate route and notification CTA exist.
   - Remaining:
     - Add candidate-facing list/accept/decline endpoints and frontend surface.
     - Require expected invitation version for candidate responses.
     - Add notification/outbox only after the route/CTA exists.
     - Add tests for duplicate pending invitations, candidate ownership, and payload privacy.

9. Implement assignment `[partial]`
   - Wait for employer assignable-member context.
   - Backend:
     - Store assignment on `candidate_reviews.assigned_employer_user_id`.
     - Validate target is already eligible for the job.
     - Require expected review version.
     - Assignment does not grant access.
     - Write `ASSIGNMENT_CHANGED` activity.
     - Employer context endpoint should be bounded/searchable and must not return unbounded company member lists.
     - Eligible targets: company admins and members who already manage the job.
     - Assigning same user and clearing empty assignment are no-ops.
     - Stale assignee display degrades safely.
   - Notification:
     - Optional in-app `CANDIDATE_REVIEW_ASSIGNED` to the new assignee.
     - No assignment email in first slice.
   - Frontend:
     - Candidate detail assignment panel/control.
     - No assignment options per search card.
   - Current state:
     - Review has `assigned_employer_user_id`.
     - Backend can set/clear assignment by raw user ID.
     - Frontend currently displays and clears assignment only.
   - Remaining:
     - Add bounded employer assignable-member context.
     - Validate assignee eligibility before accepting assignment.
     - Add real assignment picker UI.
     - Add optional in-app assignee notification after routing is stable.

10. Implement activity timeline `[partial]`
   - Backend:
     - Read from `candidate_review_activities` only.
     - Add keyset pagination by `occurred_at desc, id desc`.
     - Enrich actor labels safely.
     - Never include note bodies, invitation messages, private candidate fields, emails, phone numbers, or file IDs.
   - Frontend:
     - Add `CandidateActivityTimeline` and type-specific renderers.
     - Unknown activity types render a safe fallback.
     - Refresh timeline after successful workflow mutations.
     - Activity copy is generated from activity type and payload codes, never raw JSON.
     - Candidate actor label stays generic unless visible candidate projection is already available.
   - Tests:
     - Ordering, pagination, permissions, payload privacy, unknown-type fallback.
   - Current state:
     - Employer candidate detail reads and renders recent activity.
     - Backend returns the latest activity list ordered by `occurred_at`.
   - Remaining:
     - Add keyset cursor support instead of `take(limit)` in the controller.
     - Add actor-label enrichment with safe fallbacks.
     - Add payload privacy/order/pagination tests.

11. Implement notification producers `[partial]`
   - Add matching notification client only when the first real producer ships.
   - Add typed publisher methods; do not scatter raw notification strings.
   - Add payload/dedupe builders.
   - Add frontend notification links and labels for every new user-facing type.
   - Add notification preferences entries only when the type exists.
   - Use outbox before candidate-visible or product-critical producers.
   - Types:
     - `JOB_INVITATION_RECEIVED`: candidate invitation route, in-app + optional email.
     - `CANDIDATE_SHOWED_INTEREST`: employer review/detail route, immediate in-app, digest email preferred.
     - `CANDIDATE_REVIEW_ASSIGNED`: employer candidate detail with `jobId` and `#assignment`, in-app only first.
   - Do not use `MESSAGE_RECEIVED` for invitations.
   - Do not use `APPLICATION_STATUS_CHANGE` for internal statuses.
   - Do not enable `CANDIDATE_SAVED_YOU` from shortlist without explicit product approval.
   - Current state:
     - Notification enum/types are scaffolded.
     - Matching has a notification client, but candidate-visible invitation notification is disabled until candidate routes/CTAs exist.
   - Remaining:
     - Add typed publisher methods and payload builders.
     - Add outbox before candidate-visible or product-critical sends.
     - Wire frontend notification links only after the destination routes exist.

12. Implement candidate interest digest email `[partial]`
   - Add `candidate_interest_digest_items` only after a real candidate-interest source exists.
   - One item per recipient per interest event.
   - Daily digest by recipient/window.
   - Send through notification service with `CANDIDATE_INTEREST_DIGEST`.
   - Respect notification email preference and unsubscribe.
   - No per-interest immediate email unless explicitly approved later.
   - Digest email must not include hidden candidate identity, notes, invitation messages, internal statuses, direct contact details, or file IDs.
   - Digest item fields:
     - `interest_event_id`, `recipient_user_id`, `company_id`, `job_id`, `candidate_user_id`, `review_id`, `source`, `occurred_at`, `status`, digest window fields, claim fields.
   - Statuses: `PENDING`, `CLAIMED`, `SENT`, `SKIPPED`, `FAILED`.
   - One digest per recipient/window.
   - Claim pending rows transactionally so concurrent jobs cannot send duplicates.
   - If notification service returns `204`, distinguish dedupe from preference suppression when possible.
   - Current state:
     - Digest item persistence exists.
     - Invitation acceptance records an interest digest item.
   - Remaining:
     - Add claim/send job.
     - Integrate notification/email preference and unsubscribe behavior.
     - Add suppression/dedupe semantics and tests.

13. Implement dashboard/read surface `[partial]`
   - Split dashboard overview from search context.
   - `/employer` reads cheap workflow/job aggregates.
   - `/employer/search` remains candidate discovery.
   - Dashboard widgets appear only after backend aggregate exists.
   - Dashboard lists start from review IDs, then batch hydrate visible candidate rows.
   - No dashboard widget may scan candidate discovery.
   - Keep unavailable candidate rows safe and explicit.
   - Work-history must state that `/employer` no longer scans candidate discovery.
   - Prefer endpoints:
     - `GET /api/matching/employer/dashboard`
     - `GET /api/matching/employer/search-context`
   - Search context contains only employer access/readiness, company summary, manageable/searchable jobs, default job ID, and optional cheap count.
   - Dashboard response sections should expose availability rather than fake zeroes when a widget is not backed by an aggregate yet.
   - First safe dashboard slice:
     - setup/readiness state
     - job activity shell
     - no full candidate discovery count
     - search/manage/company CTAs
     - explicit empty workflow state
   - Current state:
     - Existing `/employer/dashboard` is still the original overview shape.
     - The dashboard discoverable count no longer needs a full candidate list.
   - Remaining:
     - Add `/api/matching/employer/search-context`.
     - Add workflow aggregate dashboard sections backed by review queries.
     - Refactor `/employer` into dashboard components.
     - Keep `/employer/search` as the only candidate discovery workspace.

14. Final verification and handoff `[pending]`
   - Run backend tests for every touched module.
   - Minimum expected commands by touched area:
     - `.\gradlew.bat :matching:test`
     - `.\gradlew.bat :notification:test` when notification code changes.
     - `.\gradlew.bat :email:test` when email templates/contracts change.
     - `.\gradlew.bat test` for broad cross-service changes.
   - Run frontend checks only when frontend code changes:
     - `pnpm --dir apps/frontend check`
     - `pnpm --dir apps/frontend lint` if repo state allows it.
     - `pnpm --dir apps/frontend test` when tests exist for changed helpers/components.
   - Manual app tryout stays short:
     - `/employer`
     - `/employer/search`
     - candidate detail with `jobId`
     - changed workflow action only
     - one desktop and one mobile layout pass if dashboard UI changed.
   - Add the usual work-history file for the implemented slice.
   - Final summary must include:
     - what changed
     - what to try
     - tests run
     - known deferrals

---