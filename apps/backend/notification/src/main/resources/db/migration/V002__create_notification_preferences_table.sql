CREATE TABLE notification_preferences (
    user_id             uuid        NOT NULL,
    notification_type   varchar(100) NOT NULL,
    channel             varchar(50) NOT NULL,
    enabled             boolean     NOT NULL,
    updated_at          timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, notification_type, channel)
);
