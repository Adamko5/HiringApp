# App-wide error handling

Goal: make frontend success, warning, and error feedback consistent across the whole app. The current inline "Job updated successfully" surface should become a toast, but this should be solved as a core app pattern rather than as a one-off job-page tweak.

Important product decision: **not every message should become a toast**. Toasts are for transient action feedback and recoverable async failures. Field validation stays next to the field. Blocking page-load failures stay in the page. Confirmation decisions stay in `Dialog`/`ConfirmDialog`.

This should be implemented before the employer dashboard grows, because dashboard search, save/unsave, matching-service failures, and partial unavailable states will otherwise create many more one-off error surfaces.

## Plan decisions

1. **Build a first-party toast system instead of adding a library.**
    - The app already has a custom design language and shared primitives.
    - A local implementation keeps the visuals, timers, and error policy under our control.
    - Use existing shared UI conventions: `UiColor`, `Button`, `IconButton`, Tabler icons, rounded app surfaces, and the current navy/sky/success/danger palette.

2. **Use a layered error UX.**
    - Field validation errors:
        - stay inline near the input
        - are used for missing title, missing description, invalid salary, invalid skill selection, etc.
    - Form-level blocking errors:
        - stay inside the form when the user must fix the current form before continuing
        - examples: invalid credentials on sign-in, registration validation, publish-readiness blockers
    - Page-level blocking errors:
        - stay in the page layout when the main data cannot load
        - examples: job detail not found, profile load failed, no access, service unavailable for the primary page query
    - Toasts:
        - show successful saves and lifecycle actions
        - show recoverable async failures from buttons/mutations
        - show background or secondary-query failures
        - show upload failures that are not tied to a single inline field
    - Dialogs:
        - remain the right UI for destructive or lifecycle decisions such as close job, archive job, discard changes, and future delete/deactivate actions.

3. **Centralize error normalization before centralizing display.**
    - The UI should not show raw JSON, backend exception text, generated-client strings, or handwritten `response.text()` payloads.
    - Expand the current `$api/problem.ts` into the single place that converts unknown thrown values into a user-safe frontend error shape.
    - Preserve developer details for `console.error`/debugging, but keep toast copy calm and user-readable.

4. **Low-level API wrappers should throw typed errors, not show UI.**
    - Generated clients and handwritten wrappers should return data or throw a normalized/normalizable error.
    - Route components, mutations, or action helpers decide whether to show a toast, an inline form error, or a page-level error.
    - This avoids duplicate toasts when one failed request is handled in multiple layers.

5. **Toasts need real lifecycle behavior.**
    - Auto-dismiss after a duration.
    - Show a visible expiration timer/progress indicator.
    - Pause the timer while hovered or keyboard-focused.
    - Resume when hover/focus leaves.
    - Include an `X` close button.
    - Keep urgent/persistent errors dismissible but not auto-dismissed too quickly.

6. **Prevent notification spam.**
    - Limit the number of visible toasts.
    - Queue or drop older low-priority toasts when needed.
    - Deduplicate repeated identical failures within a short time window.
    - Avoid showing both an inline error and a toast for the same validation failure.

7. **Accessibility is part of the feature, not polish.**
    - Success/info toasts should use polite live-region behavior.
    - Error/warning toasts should be announced assertively when appropriate.
    - Toasts should not steal focus.
    - Close buttons need accessible labels.
    - Motion should respect reduced-motion preferences.

## Implementation steps

1. **Audit existing frontend feedback surfaces** `[DONE]`
    - Inventory all places that currently render local success/error messages:
        - job detail `actionMessage`
        - job create/detail `formError`
        - sign-in and register `formError`
        - candidate profile save/update errors
        - employer profile save/update errors
        - photo/CV upload errors
        - render boundary fallback in root layout
        - any TanStack query or mutation error handling
    - Classify each surface as:
        - field validation
        - form-level blocker
        - page-level blocker
        - transient action toast
        - background/service toast
    - Do not migrate blindly. Some existing inline errors are correct and should stay inline.

2. **Define the frontend error model** `[DONE]`
    - Expand `apps/frontend/src/lib/api/problem.ts` or add a nearby module such as `frontend-error.ts`.
    - Suggested normalized shape:
        - `kind`: `validation`, `auth`, `forbidden`, `not_found`, `conflict`, `network`, `service_unavailable`, `unexpected`
        - `status`
        - `title`
        - `message`
        - `fieldErrors` when the backend eventually returns structured validation fields
        - `requestId` or `traceId` if present in problem details/headers
        - `cause` for logging only
    - Parse RFC 7807/problem-detail responses from both generated clients and handwritten fetch wrappers.
    - Safely handle:
        - plain strings
        - thrown `Error`
        - failed JSON parsing
        - network `TypeError`
        - aborted requests
        - unknown values
    - Add status-based fallback copy:
        - `400`: "Some information needs to be corrected."
        - `401`: "Please sign in again."
        - `403`: "You do not have access to do that."
        - `404`: "That item could not be found."
        - `409`: conflict/status-transition copy from problem detail when available
        - `5xx`: "The service is unavailable right now. Please try again."

3. **Clean up API wrappers around the normalized error model** `[DONE]`
    - Replace raw `response.text()` throwing in `employer-jobs.ts` with a shared response parser.
    - Prefer one helper for handwritten wrappers:
        - `requestJson<T>(url, options)`
        - parses success JSON
        - parses problem JSON on failure
        - throws a typed `ApiError` with status, headers, problem detail, and request ID
    - Keep generated-client quirks isolated, but adapt them into the same normalized error shape before UI code sees them.
    - Do not show toasts from this layer.

4. **Add the toast domain API** `[DONE]`
    - Suggested files:
        - `apps/frontend/src/lib/ui/generic/toast/toast.ts`
        - `apps/frontend/src/lib/ui/generic/toast/ToastViewport.svelte`
        - `apps/frontend/src/lib/ui/generic/toast/ToastItem.svelte`
    - Suggested toast model:
        - `id`
        - `type`: `success`, `error`, `warning`, `info`
        - `title`
        - `message`
        - `durationMs`
        - `createdAt`
        - `remainingMs`
        - `dismissible`
        - `persistent`
        - optional action `{ label, run }`
        - optional `dedupeKey`
    - Suggested API:
        - `toast.success(title, options)`
        - `toast.error(errorOrMessage, options)`
        - `toast.warning(title, options)`
        - `toast.info(title, options)`
        - `toast.dismiss(id)`
        - `toast.clear()`
        - `toast.fromError(error, fallback, options)`
    - Keep the store/app state independent from route components so any page can trigger a toast.

5. **Build the toast viewport and visual system** `[DONE]`
    - Mount `ToastViewport` once in `apps/frontend/src/routes/+layout.svelte`, inside the shared app shell so it works on public and authenticated pages.
    - Positioning:
        - desktop: fixed top-right, below the header area
        - mobile: fixed bottom area or top area with enough safe spacing from the header
    - Z-index policy:
        - above page content, cards, dropdowns, and sticky action rows
        - below modal dialogs if a dialog is open
    - Visual treatment:
        - compact app-styled surface, not a browser-default alert
        - icon per type
        - title and optional message
        - close `X`
        - visible timer/progress bar or ring
        - success uses the new success/green theme
        - error uses danger/red
        - warning uses a clear amber tone
        - info uses the app primary/sky tone
    - Support stacked toasts without layout shift or text overflow.

6. **Implement timer, pause, and queue behavior** `[DONE]`
    - Default durations:
        - success: around 4 seconds
        - info: around 5 seconds
        - warning: around 7 seconds
        - error: around 8 seconds
        - persistent: no auto-dismiss
    - Pause countdown on:
        - mouse hover
        - focus within the toast
        - document hidden, if practical
    - Resume countdown when interaction ends.
    - Keep at most 3-4 visible toasts.
    - Queue additional toasts or replace older low-priority ones.
    - Deduplicate repeated identical toasts for the same `dedupeKey` within a short cooldown.

7. **Add action helpers so pages stay clean** `[DONE]`
    - Add a helper for common mutation flows, for example:
        - `runWithToast`
        - `showMutationError`
        - `showMutationSuccess`
    - The helper should support:
        - success toast title/message
        - fallback error message
        - optional dedupe key
        - optional callback after success
        - optional query invalidation handled by caller
    - Keep lifecycle confirmation dialogs separate:
        - dialog asks "Are you sure?"
        - action helper runs the confirmed mutation
        - toast reports the result

8. **Migrate the employer job pages first** `[DONE]`
    - Replace job detail `actionMessage` with success toasts:
        - saved changes
        - published job
        - closed job
        - archived job
    - Replace mutation failure banners with error toasts when the failure is not field validation.
    - Keep create/edit validation inline:
        - missing title
        - missing description
        - missing employment type
        - publish readiness blockers
    - Keep job detail page-load failures as page-level errors, not toasts.
    - This should remove the current green inline "Job updated successfully" surface.

9. **Migrate profile, auth, and upload flows deliberately** `[DONE]`
    - Candidate/employer profile save:
        - success toast
        - mutation failure toast unless specific field errors exist
    - Photo/CV uploads:
        - success toast only when useful
        - upload failure toast plus inline field state if the failed upload leaves the form in a confusing state
    - Sign-in/register:
        - keep invalid credentials and form submission blockers inline
        - use toasts only for unexpected service/network failures or session-expired events
    - Future employer dashboard:
        - save/unsave candidate success can be quiet or low-key depending on UX
        - save/unsave failures should toast
        - matching-service partial failures should use page/section states plus a toast only when the user can continue elsewhere

10. **Add global unexpected-error handling** `[DONE]`
    - Keep the existing Svelte render boundary for component render failures.
    - Consider `hooks.client.ts` or root-level listeners for:
        - unhandled promise rejection
        - uncaught browser errors
    - Log full details to console.
    - Show a generic deduped error toast only when the app can continue.
    - Do not replace real page error views with a toast when the page is unusable.

11. **Add reusable page/form error primitives only where needed** `[DONE]`
    - If the audit shows repeated page-level error markup, extract a shared component such as:
        - `ErrorState.svelte`
        - `UnavailableState.svelte`
        - `FormError.svelte`
    - Keep this separate from toast work.
    - The purpose is consistency, not forcing every error through the same visual component.

12. **Testing and verification** `[DONE]`
    - Unit-test the error normalizer:
        - problem detail
        - raw string
        - `Error`
        - network failure
        - 401/403/404/409/5xx fallbacks
        - malformed response body
    - Unit-test toast state:
        - add
        - dismiss
        - clear
        - max visible
        - dedupe
        - timer expiration
        - pause/resume
    - Component or Playwright test:
        - success toast renders and expires
        - hover pauses timer
        - close button removes toast
        - stacked toasts do not overlap
        - mobile viewport remains usable
    - Run `pnpm.cmd check` from `apps/frontend`.
    - Run frontend tests if the implementation adds/updates test coverage.

13. **Documentation and usage rules** `[DONE]`
    - Add a short frontend README note or local docs near the toast module:
        - when to use toast
        - when to use inline form errors
        - when to use page-level errors
        - how to avoid duplicate toasts
        - examples for save mutation and failed mutation
    - Add a short manual QA checklist:
        - job save success
        - job publish/close/archive failure
        - profile save failure
        - network/service unavailable
        - hover pause
        - mobile layout

## Acceptance criteria

1. The job detail page no longer renders inline success banners for save/publish/close/archive actions.
2. Transient action feedback uses one shared toast system across the app.
3. API failures are normalized before being shown to users.
4. Toasts auto-dismiss with a visible timer and pause on hover/focus.
5. Toasts can be manually dismissed with an accessible close button.
6. Field validation and page-blocking errors remain inline/page-level where that is the better UX.
7. The implementation prevents duplicate toasts for the same failure path.
8. The toast UI works on desktop and mobile without overlapping dropdowns, dialogs, headers, or form controls.
