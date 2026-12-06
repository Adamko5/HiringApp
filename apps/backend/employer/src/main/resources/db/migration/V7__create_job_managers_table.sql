CREATE TABLE job_managers (
    job_id UUID NOT NULL,
    employer_user_id UUID NOT NULL,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT job_managers_pkey PRIMARY KEY (job_id, employer_user_id),
    CONSTRAINT job_managers_job_fk FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);

CREATE INDEX job_managers_employer_user_id_idx ON job_managers (employer_user_id);
