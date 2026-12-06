CREATE TABLE saved_candidates (
    employer_user_id UUID NOT NULL,
    job_id UUID NOT NULL,
    candidate_user_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (employer_user_id, job_id, candidate_user_id)
);

CREATE INDEX idx_saved_candidates_employer_job
    ON saved_candidates (employer_user_id, job_id, created_at DESC);

CREATE INDEX idx_saved_candidates_candidate
    ON saved_candidates (candidate_user_id);
