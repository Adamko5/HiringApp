-- Add a unique partial index on dedupe_key for atomic deduplication at the database level.
-- This prevents race conditions where two concurrent requests could create duplicate
-- notifications with the same dedupe_key for the same user after the app-level check.
CREATE UNIQUE INDEX idx_notifications_recipient_dedupe_unique
    ON notifications (recipient_user_id, dedupe_key)
    WHERE dedupe_key IS NOT NULL;
