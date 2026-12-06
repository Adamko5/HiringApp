CREATE TABLE candidate_previous_roles (
    id UUID PRIMARY KEY,
    candidate_user_id UUID NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    job_title VARCHAR(120) NOT NULL,
    employment_type VARCHAR(40) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    description TEXT,
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT candidate_previous_roles_candidate_fk FOREIGN KEY (candidate_user_id) REFERENCES candidate_profiles(user_id) ON DELETE CASCADE,
    CONSTRAINT candidate_previous_roles_company_name_not_blank_check CHECK (LENGTH(BTRIM(company_name)) > 0),
    CONSTRAINT candidate_previous_roles_job_title_not_blank_check CHECK (LENGTH(BTRIM(job_title)) > 0),
    CONSTRAINT candidate_previous_roles_employment_type_check CHECK (
        employment_type IN ('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERN', 'FREELANCE')
    ),
    CONSTRAINT candidate_previous_roles_date_range_check CHECK (end_date IS NULL OR end_date >= start_date),
    CONSTRAINT candidate_previous_roles_sort_order_check CHECK (sort_order >= 0)
);

CREATE INDEX candidate_previous_roles_candidate_sort_idx
    ON candidate_previous_roles (candidate_user_id, sort_order);
