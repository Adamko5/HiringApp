CREATE TABLE candidate_review_invitations (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    review_id UUID NOT NULL,
    company_id UUID NOT NULL,
    job_id UUID NOT NULL,
    candidate_user_id UUID NOT NULL,
    employer_user_id UUID NOT NULL,
    message TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    version BIGINT NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (id),
    CONSTRAINT fk_candidate_review_invitations_review FOREIGN KEY (review_id) REFERENCES candidate_reviews (id),
    CONSTRAINT chk_candidate_review_invitations_status CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED', 'EXPIRED', 'CANCELLED')),
    CONSTRAINT chk_candidate_review_invitations_message CHECK (message IS NULL OR (TRIM(message) <> '' AND char_length(message) <= 1200))
);

CREATE UNIQUE INDEX uq_candidate_review_invitations_pending
    ON candidate_review_invitations (company_id, job_id, candidate_user_id)
    WHERE status = 'PENDING';

CREATE INDEX idx_candidate_review_invitations_review
    ON candidate_review_invitations (review_id, created_at DESC);