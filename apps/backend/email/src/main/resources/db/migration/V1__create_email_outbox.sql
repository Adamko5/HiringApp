CREATE TABLE email_outbox (
    id                  UUID            NOT NULL DEFAULT gen_random_uuid(),
    to_email            VARCHAR(320)    NOT NULL,
    to_user_id          UUID            NULL,
    subject             VARCHAR(400)    NOT NULL,
    template_name       VARCHAR(200)    NOT NULL,
    template_variables  JSONB           NOT NULL DEFAULT '{}',
    status              VARCHAR(30)     NOT NULL DEFAULT 'PENDING',
    provider_message_id VARCHAR(500)    NULL,
    sent_at             TIMESTAMPTZ     NULL,
    delivered_at        TIMESTAMPTZ     NULL,
    bounced_at          TIMESTAMPTZ     NULL,
    complaint_at        TIMESTAMPTZ     NULL,
    retry_count         INT             NOT NULL DEFAULT 0,
    last_error          TEXT            NULL,
    dedupe_key          VARCHAR(300)    NULL,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_email_outbox PRIMARY KEY (id),
    CONSTRAINT ck_email_outbox_status CHECK (status IN (
        'PENDING', 'SENDING', 'SENT', 'FAILED',
        'DELIVERED', 'BOUNCED', 'COMPLAINED'
    ))
);

CREATE INDEX ix_email_outbox_status_created ON email_outbox (status, created_at);
CREATE INDEX ix_email_outbox_user_id ON email_outbox (to_user_id);
CREATE INDEX ix_email_outbox_dedupe_key ON email_outbox (dedupe_key) WHERE dedupe_key IS NOT NULL;