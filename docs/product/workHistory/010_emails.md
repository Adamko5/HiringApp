# Notification release follow-ups

The first notification slice is complete and documented in `docs/product/workHistory/009_notificationSystem.md`.

## Finalization

1. Release verification `[todo]`
   - Repeat a full manual vertical-slice pass with local services, gateway, frontend, real auth, SSE, and database migrations before release.
   - Confirm invite acceptance creates an admin notification through the gateway.
   - Confirm unread count, SSE update, polling fallback, mark-read, mark-all-read, delete, and preferences work in the browser.

---

# Email sending

Email sending is a cross-cutting concern that many features depend on (invites, notifications, password reset, email verification, etc.). It should be planned and built as a separate large feature with its own infrastructure.

Two distinct categories of emails exist, with different trigger mechanisms:

- **Transactional emails**: Invite to company, password reset, email verification. These are standalone actions triggered directly by the owning service (auth, employer). They always send regardless of notification preferences.
- **Notification-triggered emails**: "Employer saved your profile", "New match", "Application status changed". These are triggered when a notification is created and the user has EMAIL enabled for that notification type. The notification service orchestrates these.

Existing foundation: `NotificationChannel.EMAIL` already exists in the enum, `notification_preferences` already supports EMAIL toggles per notification type, and the preferences API/UI handle EMAIL as a known channel. The notification service currently throws for any channel other than IN_APP (see `preferencePolicy()` in NotificationService.kt line 262) — this is the extension point.

## Decisions

1. **Provider: Resend** — Free tier (100 emails/day) fits current scale. Modern REST API, good DX, and the provider adapter interface makes switching cheap. SES is the natural upgrade path at 10k+/month scale. Don't use internal SMTP — deliverability is a nightmare without a warm IP.

2. **Templates: MJML** — Compiles to responsive HTML at build time, no Node runtime dependency at send time. Store `.mjml` source files in the email service, compile to static HTML, substitute variables with simple string replacement. React-Email would require a Node rendering sidecar — unnecessary complexity for a Kotlin stack. Hand-coded HTML is too painful for email (table layouts, Outlook conditionals, inline styles).

3. **Heavy usage: Deferred** — The async outbox queue in the email service absorbs spikes (enqueue in <10ms, return 202, background worker sends). Revisit when metrics show sustained >1000 emails/day. At that point: consider digest batching (one email per day instead of one per event) and provider rate-limit tuning. Don't optimize for scale you don't have yet.

4. **Sync vs event-driven: Synchronous internal API call** — Notification service calls `POST /api/internal/email/send-template` via RestClient (same pattern as `NotificationInternalClient`). The email service persists to its outbox and returns 202 immediately — the HTTP caller is not blocked on SMTP. No message broker needed yet. Migrate to event-driven later if you add push/SMS/metrics consumers on the same events.

## Phase 1: Email infrastructure (shared `email` backend service)

 1. Create a new `email` backend service `[x]`
    - Add `:email` to Gradle workspace (`settings.gradle.kts`).
    - Add `apps/backend/email/` with `build.gradle.kts`, Spring Boot application class, `application.yaml`, `application-local.yaml`, and `application-openapi.yaml`.
    - Configure for dedicated port `8087` and schema `email`.
    - Add Flyway migration directory and initial migration for `email_outbox` table.
    - Wire into infrastructure:
      - Add email service entry to `infra/docker/compose.apps.yaml` (service block with healthcheck, port, depends_on).
      - Add `EMAIL_RESEND_API_KEY`, `EMAIL_FROM_ADDRESS`, `EMAIL_FROM_NAME` to `infra/docker/.env.example`.
      - Add email service user to `infra/docker/init-db/00-create-service-roles.sql`.
      - Add gateway route for `/api/internal/email/**` in gateway routing configuration.
      - Add email to gateway `depends_on` in `compose.apps.yaml`.
 2. Build provider adapter layer `[x]`
    - `EmailProvider` interface: `send(request)` → `SendResult`.
    - `ResendEmailProvider` implementation behind the interface.
    - Configuration through environment variables (`EMAIL_PROVIDER`, API keys, etc.).
 3. Build template renderer `[x]`
    - `EmailTemplateRenderer` interface with `render(templateName, variables)` → `RenderedEmail`.
    - `ThymeleafTemplateRenderer` resolves templates from classpath, produces HTML + optional plain-text fallback.
    - Subject extracted from template variable `subject`, defaults to "HiringApp".
 4. Build async send queue (outbox pattern) `[x]`
    - `EmailOutboxService.enqueue()` accepts `EmailRequest`, renders template, persists to `email_outbox`, returns immediately.
    - `EmailOutboxWorker` (scheduled, configurable interval) picks up PENDING rows and sends through the provider.
    - `EmailOutboxService.processBatch()` handles the PENDING → SENDING → SENT/FAILED lifecycle with retry (max 3 attempts).
    - Status lifecycle: `PENDING` → `SENDING` → `SENT` (provider accepted) → `DELIVERED`/`BOUNCED`/`COMPLAINED` (webhook).
    - Webhook endpoint for provider delivery events: `DELIVERED`, `BOUNCED`, `COMPLAINED` (stub — needs ngrok for local dev, deferred to Phase 2).
    - **Gap fix**: Rendered HTML/text body is now snapshotted into `html_body`/`text_body` columns at enqueue time. The worker uses the snapshot (falling back to re-render if null for existing rows). This prevents silent content changes if templates are modified between enqueue and send.
 5. Build email delivery tracking table `[x]`
    - `email_outbox` table (V1): id, to_email, to_user_id (nullable), subject, template_name, template_variables (jsonb), status, provider_message_id, sent_at, delivered_at, bounced_at, complaint_at, retry_count, last_error, dedupe_key, created_at, updated_at.
    - **Gap fix (V2 migration)**: Added `email_category` (TRANSACTIONAL | NOTIFICATION) with CHECK constraint, `html_body` (text), `text_body` (text) columns. Category is fundamental — transactional emails must bypass unsubscribe, notification emails must respect it.
    - `EmailCategory` enum: `TRANSACTIONAL` (always sends) vs `NOTIFICATION` (respects EMAIL preferences, unsubscribable).
    - Indexes for status-based worker polling, user-scoped lookups, and dedupe key.
 6. Build internal API for other services `[x]`
    - `POST /api/internal/email/send` — enqueue an email (used by auth, employer, notification service).
    - Request body: recipient email, toUserId (optional), template name, template variables, optional dedupe key, optional category (defaults to TRANSACTIONAL).
    - Authenticated via shared internal token (same pattern as `NotificationInternalClient`).
    - Returns 201 with `{ id, status, to }`.
 7. Add cleanup job for old email outbox rows `[x]`
     - `EmailCleanupJob` runs on configurable cron (`app.cleanup.cron`, default 4 AM).
     - Deletes SENT and DELIVERED rows older than `app.cleanup.retention-days` (default 90).
     - **Gap fix**: Fixed property paths to match `application.yaml` (`app.cleanup.cron` and `app.cleanup.retention-days`). Query now includes both SENT and DELIVERED statuses (previously only SENT).

## Phase 2: Transactional emails (standalone, not notification-driven)

9. Implement invite email `[done]`
    - Employer service calls `POST /api/internal/email/send-template` directly when an invite is created.
    - Email body contains the invite link, company name, inviter name.
    - Replace `// TODO: Send email` with actual enqueue call.
    - Template: `invite_to_company`.
 10. Implement email verification `[done]`
    - Auth service generates a verification token on registration (store in DB with expiry).
    - Auth service calls `POST /api/internal/email/send-template` with template `email_verification`.
    - Email contains verification link: `{frontend_url}/verify-email?token={token}`.
    - Auth service exposes `POST /api/auth/verify-email` to consume the token.
    - On successful verification, mark user email as verified in auth DB.
    - User cannot access certain features (or gets a banner) until email is verified — decide gating policy.
11. Document all email templates needed `[done]`
    - `invite_to_company` (now)
    - `email_verification` (now)
    - `password_reset` (future)
    - `candidate_interest_alert` (future)
    - `weekly_digest` (future)
    - `marketing` (future — separate category with stricter unsubscribe rules)

## Phase 3: Notification-triggered emails (connects notification → email)

12. Extend NotificationService to support EMAIL channel `[done]`
    - In `preferencePolicy()`, return policies for both IN_APP and EMAIL (currently hardcoded to IN_APP only).
    - Remove the `NotificationChannel.IN_APP` guard that rejects other channels.
    - In `createNotification()`: after creating IN_APP notification, also check EMAIL preferences for the notification type.
    - If EMAIL is enabled and the recipient has an email address (look up from auth service or pass in request), call the email service's internal API to enqueue a notification email.
    - Email sending failure should NOT fail notification creation — log and continue (same pattern as existing notification creation in employer service).
13. Add email notification templates `[done]`
     - `notification_company_invite_accepted` ✅ exists
     - `notification_candidate_saved_you` ✅ exists
     - `notification_new_match` ✅ exists
     - `notification_message_received` ✅ exists
     - `notification_application_status_change` ✅ exists
     - `notification_candidate_showed_interest` ✅ exists
     - Each template receives notification title, body, and payload as variables.
     - Include a link back to the app (from payload data).
14. Extend preferences UI for EMAIL toggles `[done]`
    - The preferences API already supports EMAIL channel. The frontend preferences page should show EMAIL toggles alongside IN_APP toggles.
    - Group by notification type, show both channel columns.
    - Lock mandatory types (APPLICATION_STATUS_CHANGE) for EMAIL if appropriate.

## Phase 4: Polish & Cleanup (non-blocking, can ship without)

19. Build one-click unsubscribe `[x]`
     - `GET /api/email/unsubscribe?userId=...&token=...` — signed token verification.
     - `POST /api/internal/email/unsubscribe-email` — notification-service internal endpoint to look up signed token for a user.
     - Signed token generation per user, token verification, unsubscribe preference persistence.
     - On un EMAIL for all notification types in `notification_preferences` (for notification-triggered emails). Transactional emails are unaffected.
     - `List-Unsubscribe` header and mailto: included in all outgoing emails per RFC 8058.
     - Unsubscribe footer added to all 6 notification HTML templates, shown when `unsubscribeUrl` is present.
20. Provider webhook endpoint (DELIVERED/BOUNCED/COMPLAINED/OPENED/CLICKED) `[x]`
     - `ResendWebhookController` handles `email.delivered`, `email.bounced`, `email.complained`, `email.opened`, `email.clicked` events.
     - Updates outbox status and timestamps accordingly.
     - `OutboxStatus.OPENED` and `CLICKED` added to the enum.
     - `findByProviderMessageId` added to `EmailOutboxRepository`.
21. Redirect local test mail to a configured demo recipient. `[x]`
     - The local Spring profile sets the recipient through `EMAIL_DEV_REDIRECT`.
     - The example environment uses a reserved address. Override it with your own test inbox to verify delivery.

---