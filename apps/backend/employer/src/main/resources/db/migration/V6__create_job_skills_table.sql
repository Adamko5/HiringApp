CREATE TABLE job_skills (
    job_id UUID NOT NULL,
    skill_id UUID NOT NULL,
    requirement_level VARCHAR(40) NOT NULL DEFAULT 'PREFERRED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT job_skills_pkey PRIMARY KEY (job_id, skill_id),
    CONSTRAINT job_skills_job_fk FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    CONSTRAINT job_skills_requirement_level_check CHECK (
        requirement_level IN ('REQUIRED', 'PREFERRED', 'NICE_TO_HAVE')
    )
);

CREATE INDEX job_skills_skill_id_idx ON job_skills (skill_id);
