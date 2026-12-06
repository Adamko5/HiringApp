# Notification Schema

## Overview

The `notification` schema is owned by the `notification` backend service. It stores in-app notifications and user notification preferences.

## Tables

### notifications

Stores individual notification records for all users (both candidates and employers). Polymorphic by `recipient_user_id`.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `uuid` | `PK`, `default gen_random_uuid()` | Unique notification identifier |
| `recipient_user_id` | `uuid` | `NOT NULL` | The user who receives this notification |
| `type` | `varchar(100)` | `NOT NULL` | Notification type identifier (e.g. `COMPANY_INVITE_ACCEPTED`) |
| `title` | `varchar(255)` | `NOT NULL` | Short notification title |
| `body` | `text` | `NULL` | Optional longer notification body |
| `payload` | `jsonb` | `NOT NULL DEFAULT '{}'` | Structured data for UI links and context |
| `dedupe_key` | `varchar(255)` | `NULL` | Optional deduplication key for idempotent creation |
| `read_at` | `timestamptz` | `NULL` | When the notification was read; `NULL` means unread |
| `created_at` | `timestamptz` | `NOT NULL DEFAULT now()` | When the notification was created |

**Indexes:**

| Name | Columns | Purpose |
|---|---|---|
| `idx_notifications_recipient_recent` | `(recipient_user_id, created_at DESC)` | Recent notifications per recipient |
| `idx_notifications_recipient_unread` | `(recipient_user_id) WHERE read_at IS NULL` | Unread count per recipient |
| `idx_notifications_cleanup_read` | `(read_at)` | Cleanup of old read notifications |
| `idx_notifications_cleanup_created` | `(created_at)` | Cleanup of old unread notifications |
| `idx_notifications_dedupe` | `(dedupe_key)` WHERE `dedupe_key IS NOT NULL` | Optional deduplication lookup |
| `idx_notifications_recipient_dedupe_unique` | `(recipient_user_id, dedupe_key)` WHERE `dedupe_key IS NOT NULL` | Idempotent creation per recipient |

### notification_preferences

Stores opt-in/opt-out preferences per user, notification type, and channel. Missing rows use default behavior from application code.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `user_id` | `uuid` | `PK` | The user who owns this preference |
| `notification_type` | `varchar(100)` | `PK` | Notification type identifier |
| `channel` | `varchar(50)` | `PK` | Delivery channel (`IN_APP`, `EMAIL`, `PUSH`, `SMS`) |
| `enabled` | `boolean` | `NOT NULL` | Whether this channel is enabled for this type |
| `updated_at` | `timestamptz` | `NOT NULL DEFAULT now()` | When the preference was last updated |

**Primary Key:** `(user_id, notification_type, channel)`
