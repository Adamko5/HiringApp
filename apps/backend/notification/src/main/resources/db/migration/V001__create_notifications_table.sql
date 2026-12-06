CREATE TABLE notifications (
    id              uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_user_id   uuid        NOT NULL,
    type            varchar(100) NOT NULL,
    title           varchar(255) NOT NULL,
    body            text         NULL,
    payload         jsonb       NOT NULL DEFAULT '{}'::jsonb,
    dedupe_key      varchar(255) NULL,
    read_at         timestamptz NULL,
    created_at      timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX idx_notifications_recipient_recent
    ON notifications (recipient_user_id, created_at DESC);

CREATE INDEX idx_notifications_recipient_unread
    ON notifications (recipient_user_id)
    WHERE read_at IS NULL;

CREATE INDEX idx_notifications_cleanup_read
    ON notifications (read_at);

CREATE INDEX idx_notifications_cleanup_created
    ON notifications (created_at);

CREATE INDEX idx_notifications_dedupe
    ON notifications (dedupe_key)
    WHERE dedupe_key IS NOT NULL;
