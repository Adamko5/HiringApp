# Refactor services

## Currently there are god services that do a lot of stuff. The files are large and could have helpers or smaller services.

## For example CandidateReviewService

---

# Email delivery

- Configure a verified sender domain for sending mail to test inboxes.
- Verify the registration email using the local test recipient.

---

# Improve UI

- Refine the language switcher and notifications screen.
- Fix the untranslated navigation keys `nav.employer` and `nav.employerDescription`.

---

# Employer Dashboard Evolution

Status: active follow-up after the refactor / AI setup work. The Step 1-14 `Employer Candidate Management Actions` plan [`(012_employerCandidateManagementActions.md)`](./docs/product/workHistory/012_employerCandidateManagementActions.md) remains the technical source of truth, but this section captures the product-critical business behavior that still needs to be finished.

The authenticated `/employer` page should be the employer's daily overview, not the full candidate search workspace. Candidate search now belongs at `/employer/search` because it has its own filters, scoring state, and job-scoped result list.

The current implementation mostly gives employers workflow tools on the candidate detail page. It does not yet complete the business loop.

## Decisions

1. `/employer` should answer "what should I do next?" for the employer.
2. `/employer/search` should answer "who fits this job?"
3. `/employer/jobs` remains the editing/management workspace for job CRUD.
4. Candidate detail pages remain linkable at `/employer/candidates/{candidateUserId}?jobId=...`.
5. Dashboard cards can link into search and job management, but should not duplicate the full search UI.

## Product-critical remaining behavior

1. Candidate-facing invitation inbox and responses `[todo]`
   - Add candidate UI for received job invitations.
   - Let candidates accept or decline invitations.
   - Wire candidate accept/decline to the existing invitation service safely.
   - Require expected invitation version.
   - Make accepted invitations create durable candidate-interest workflow state.

2. Employer dashboard summaries and next actions `[todo]`
   - Make `/employer` answer "who needs attention today?"
   - Show workflow-backed summaries for shortlisted candidates, active reviews, pending invitations, accepted interest, assigned-to-me reviews, and recent activity.
   - Show published jobs, draft jobs needing completion, closed/archived jobs, and jobs with recent candidate activity.
   - Do not scan candidate discovery for dashboard widgets.
   - Keep `/employer/search` as the candidate discovery workspace.

3. Candidate pipeline and shortlist summaries `[todo]`
   - Show saved/shortlist counts separately from internal pipeline counts such as reviewing, contacting, interviewing, offer, hired, and rejected.
   - Show saved candidates across jobs with quick links back to their job-scoped detail pages.
   - Use the team-visible shortlist source of truth.

4. Real team assignment `[todo]`
   - Add bounded assignable-member context from employer/company/job ownership.
   - Validate assignee eligibility in the backend.
   - Add a real frontend member picker instead of only displaying/clearing a raw user ID.
   - Assignment must not grant access by itself.

5. Production notification and email flows `[todo]`
   - Add typed matching notification publishers and payload builders.
   - Add outbox before candidate-visible or product-critical sends.
   - Wire invitation and candidate-interest notification CTAs only after routes exist.
   - Finish candidate-interest digest claiming/sending with notification/email preferences and unsubscribe behavior.

6. Polished dashboard read surface `[todo]`
   - Split dashboard overview from search context.
   - Add dedicated dashboard components.
   - Add empty, setup, unavailable-candidate, loading, and error states.
   - Keep the UI dense, operational, and suitable for repeated daily employer use.

7. Tooltips and dashboard terminology `[todo]`
   - Use the shared tooltip primitive for unclear terms such as discoverable, shortlist, pipeline, and invitation.
   - Keep tooltip text short and operational, not documentation-heavy.

---

# Future notification infrastructure

## Browser push

1. Browser push notifications `[todo]`
   - Add browser push subscription storage.
   - Decide VAPID key management and unsubscribe behavior.
   - Add Web Push delivery and retry tracking.

## Scaling

1. Multi-instance SSE fan-out `[todo]`
   - Replace the single-instance in-memory emitter registry with Redis pub/sub, database polling, or a broker when notification service replicas are introduced.

---

# Password reset email `[todo]`
   - Auth service generates reset token, calls email service.
   - Template `password_reset` with reset link.

---

# Marketing emails `[todo]`
   - Separate category with its own unsubscribe mechanism (legally required to be distinct from transactional).
   - May use a different provider or sending domain.

---

# Email open/click tracking (optional) `[todo]`
   - Provider webhooks already deliver open/click events if configured.
   - Decide whether to surface these metrics anywhere in the app.

---

# Actual diagrams of the DB models

The goal is to make a professional DB design using some standard program, with some standard annotation or whatever.
I want to practice a professional approach.

## Find some free, modern tool for DB design

## Figure out how to store it and where

## Rewrite the entire DB model into diagrams

## Refactor the DB model / look for mistakes or improvements

---

# Mobile app

## Mobile app itself

## Notifications for mobile

1. Mobile push notifications `[todo]`
   - Add FCM/APNs device-token registration once a mobile app exists.
   - Decide foreground/background notification copy and deep-link behavior.
