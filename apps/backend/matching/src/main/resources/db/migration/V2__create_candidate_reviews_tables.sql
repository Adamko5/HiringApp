CREATE TABLE candidate_reviews (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    job_id UUID NOT NULL,
    candidate_user_id UUID NOT NULL,
    shortlisted BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(32) NOT NULL DEFAULT 'REVIEWING',
    version BIGINT NOT NULL DEFAULT 1,
    last_activity_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    PRIMARY KEY (id),
    CONSTRAINT chk_candidate_reviews_status CHECK (status IN (
        'REVIEWING',
        'CONTACT_PLANNED',
        'CONTACTED_INTERNAL',
        'INTERVIEWING',
        'OFFER_PLANNED',
        'REJECTED_INTERNAL',
        'HIRED_INTERNAL'
    ))
);

CREATE UNIQUE INDEX uq_candidate_reviews_active_job_candidate
    ON candidate_reviews (company_id, job_id, candidate_user_id)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_candidate_reviews_company_job
    ON candidate_reviews (company_id, job_id)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_candidate_reviews_company_job_last_activity
    ON candidate_reviews (company_id, job_id, last_activity_at DESC, id DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_candidate_reviews_candidate
    ON candidate_reviews (candidate_user_id)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_candidate_reviews_shortlisted
    ON candidate_reviews (company_id, job_id, last_activity_at DESC, id DESC)
    WHERE shortlisted = TRUE AND deleted_at IS NULL;

CREATE INDEX idx_candidate_reviews_status
    ON candidate_reviews (company_id, job_id, status, last_activity_at DESC, id DESC)
    WHERE deleted_at IS NULL;

CREATE TABLE candidate_review_notes (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    review_id UUID NOT NULL,
    author_employer_user_id UUID NOT NULL,
    updated_by_employer_user_id UUID NOT NULL,
    body TEXT NOT NULL,
    visibility VARCHAR(40) NOT NULL DEFAULT 'TEAM_INTERNAL',
    client_request_id UUID,
    version BIGINT NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    PRIMARY KEY (id),
    CONSTRAINT fk_candidate_review_notes_review FOREIGN KEY (review_id) REFERENCES candidate_reviews (id),
    CONSTRAINT chk_candidate_review_notes_body CHECK (TRIM(body) <> '' AND char_length(body) <= 3000),
    CONSTRAINT chk_candidate_review_notes_visibility CHECK (visibility IN ('TEAM_INTERNAL'))
);

CREATE INDEX idx_candidate_review_notes_review
    ON candidate_review_notes (review_id, created_at DESC, id DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_candidate_review_notes_author
    ON candidate_review_notes (author_employer_user_id, created_at DESC)
    WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX uq_candidate_review_notes_client_request
    ON candidate_review_notes (review_id, author_employer_user_id, client_request_id)
    WHERE client_request_id IS NOT NULL AND deleted_at IS NULL;

CREATE TABLE candidate_review_activities (
    id UUID NOT NULL DEFAULT gen_random_uuid(),
    review_id UUID NOT NULL,
    company_id UUID NOT NULL,
    job_id UUID NOT NULL,
    candidate_user_id UUID NOT NULL,
    actor_type VARCHAR(20) NOT NULL,
    actor_user_id UUID,
    activity_type VARCHAR(32) NOT NULL,
    payload_version INTEGER NOT NULL DEFAULT 1,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (id),
    CONSTRAINT fk_candidate_review_activities_review FOREIGN KEY (review_id) REFERENCES candidate_reviews (id),
    CONSTRAINT chk_candidate_review_activities_actor_type CHECK (actor_type IN ('EMPLOYER_USER', 'CANDIDATE_USER', 'SYSTEM')),
    CONSTRAINT chk_candidate_review_activities_type CHECK (activity_type IN (
        'SHORTLIST_CHANGED',
        'STATUS_CHANGED',
        'NOTE_ADDED',
        'NOTE_EDITED',
        'NOTE_DELETED',
        'REVIEW_CREATED'
    )),
    CONSTRAINT chk_candidate_review_activities_payload_object CHECK (jsonb_typeof(payload) = 'object')
);

CREATE INDEX idx_candidate_review_activities_review
    ON candidate_review_activities (review_id, occurred_at DESC, id DESC);

CREATE INDEX idx_candidate_review_activities_company_job
    ON candidate_review_activities (company_id, job_id, occurred_at DESC, id DESC);

CREATE INDEX idx_candidate_review_activities_candidate
    ON candidate_review_activities (candidate_user_id, occurred_at DESC, id DESC);
