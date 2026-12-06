CREATE TABLE candidate_interest_digest_items (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    interest_event_id UUID NOT NULL,
    recipient_user_id UUID NOT NULL,
    company_id UUID NOT NULL,
    job_id UUID NOT NULL,
    candidate_user_id UUID NOT NULL,
    review_id UUID NOT NULL,
    source VARCHAR(32) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    digest_window_start TIMESTAMPTZ,
    digest_window_end TIMESTAMPTZ,
    claimed_at TIMESTAMPTZ,
    sent_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (id),
    CONSTRAINT chk_candidate_interest_digest_status CHECK (status IN ('PENDING', 'CLAIMED', 'SENT', 'SKIPPED', 'FAILED'))
);

CREATE UNIQUE INDEX uq_digest_items_interest_event
    ON candidate_interest_digest_items (interest_event_id);

CREATE INDEX idx_digest_items_pending_by_recipient
    ON candidate_interest_digest_items (recipient_user_id, status, occurred_at)
    WHERE status = 'PENDING';