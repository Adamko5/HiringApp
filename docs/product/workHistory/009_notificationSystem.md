# Notification System

Goal: add a dedicated notification slice for durable in-app notifications, live authenticated updates, user preferences, and the first real producer event without building email, browser push, or mobile push prematurely.

## Product Decisions

1. Notifications live in a dedicated `notification` backend service with its own `notification` database schema.
2. The first delivered channel is `IN_APP`.
3. The model reserves future channels: `EMAIL`, `PUSH`, and `SMS`.
4. REST remains the source of truth for notification history and unread state.
5. SSE provides live foreground updates for the web app.
6. Polling remains as a frontend fallback.
7. Native mobile push is deferred until the app has a mobile client and an FCM/APNs device-token story.
8. Retention cleanup belongs inside the notification service through environment-backed settings and a Spring scheduled job.

## Implemented

1. Backend notification service:
   - Added `:notification` to the Gradle workspace.
   - Added `apps/backend/notification` with Spring Boot, Kotlin, JPA, Flyway, OpenAPI, security, and local/openapi configuration.
   - Configured the service for port `8086` and schema `notification`.

2. Repo and infrastructure wiring:
   - Added notification OpenAPI generation.
   - Added frontend notification client generation.
   - Added Docker Compose notification service wiring.
   - Added gateway route `/api/notifications/**`.
   - Updated backend/repo architecture docs and AI repo map.

3. Persistence:
   - Added `notifications`.
   - Added `notification_preferences`.
   - Added indexes for recent notifications, unread lookups, cleanup, and recipient-scoped dedupe.
   - Kept notification payloads as JSON objects for UI links and domain context.

4. Public REST API:
   - `GET /api/notifications`
   - `GET /api/notifications/{id}`
   - `GET /api/notifications/unread-count`
   - `PATCH /api/notifications/{id}/read`
   - `PATCH /api/notifications/read-all`
   - `DELETE /api/notifications/{id}`
   - `GET /api/notifications/preferences`
   - `PUT /api/notifications/preferences`

5. Internal creation API:
   - Added `POST /api/internal/notification/notifications`.
   - Uses the shared internal token authentication flow.
   - Respects explicit `IN_APP` opt-outs.
   - Keeps mandatory `IN_APP` notification types enabled.
   - Validates known notification types, known channels, and JSON object payloads.
   - Supports idempotent recipient-scoped `dedupeKey`.

6. SSE:
   - Added `GET /api/notifications/stream`.
   - Registers active emitters per authenticated user.
   - Emits initial unread count on stream connect.
   - Emits new notification events.
   - Emits unread count changes after create/read/delete operations.
   - Emits periodic heartbeats.
   - Cleans up completed, timed-out, and failed emitters.

7. Cleanup:
   - Added scheduled cleanup controlled by `NOTIFICATION_CLEANUP_ENABLED`, `NOTIFICATION_CLEANUP_CRON`, `NOTIFICATION_READ_RETENTION_DAYS`, and `NOTIFICATION_UNREAD_RETENTION_DAYS`.
   - Deletes old read notifications by `read_at`.
   - Deletes old unread notifications by `created_at`.
   - Logs cleanup counts.

8. Frontend:
   - Added notification REST wrappers.
   - Added notification SSE client with reconnect behavior.
   - Added low-frequency polling fallback.
   - Added authenticated notification store.
   - Added header notification bell with unread badge.
   - Added `/notifications` history page.
   - Added `/notifications/preferences` for `IN_APP` preferences.
   - Locks mandatory notification preferences in the UI.
   - Added notification link mapping for known produced events.

9. First real producer:
   - Employer invite acceptance now creates `COMPANY_INVITE_ACCEPTED` notifications for company admins.
   - The producer uses the real actor identity in the internal token.
   - Notification creation failures are logged and do not fail invite acceptance.
   - Payload includes company id, company name, accepted email, and accepted employer user id.

10. Tests:
   - Added notification service tests for listing, unread count, read state, delete, creation, dedupe, preferences, validation, and SSE event publishing.
   - Added cleanup job tests for retention cutoffs.
   - Added SSE controller test for initial unread count publishing.
   - Added employer invite acceptance test for notification payload and recipient behavior.

## Deferred

1. Email delivery belongs to `# Email sending`.
2. Browser push subscription storage and Web Push delivery remain future work.
3. Mobile push through FCM/APNs remains future work.
4. Multi-instance SSE fan-out remains future work.
5. Additional producers from matching, messaging, applications, saves, and candidate interest remain future work.
6. Full manual vertical-slice verification with all local services and a browser session should be repeated when preparing a release.

## Validation

1. `.\gradlew.bat :notification:test`
2. `.\gradlew.bat :employer:test`
3. `.\gradlew.bat :notification:spotlessApply :employer:spotlessApply :notification:check :employer:test :gateway:check --continue`
4. `.\gradlew.bat :notification:generateOpenapi`
5. `.\gradlew.bat generateWebClients`
6. `pnpm.cmd check`
