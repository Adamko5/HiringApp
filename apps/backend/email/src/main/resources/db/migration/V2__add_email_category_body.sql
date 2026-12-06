ALTER TABLE email_outbox
    ADD COLUMN email_category VARCHAR(30) NOT NULL DEFAULT 'TRANSACTIONAL',
    ADD COLUMN html_body      TEXT    NULL,
    ADD COLUMN text_body      TEXT    NULL;

ALTER TABLE email_outbox
    ADD CONSTRAINT ck_email_outbox_category CHECK (email_category IN (
        'TRANSACTIONAL', 'NOTIFICATION'
    ));