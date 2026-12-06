CREATE TABLE employer_profiles (
    user_id UUID PRIMARY KEY,
    company_name VARCHAR(200) NOT NULL,
    recruiter_name VARCHAR(150) NOT NULL,
    job_title VARCHAR(160),
    department VARCHAR(120),
    phone VARCHAR(30),
    location VARCHAR(120),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ,
    CONSTRAINT employer_profiles_company_name_not_blank_check CHECK (LENGTH(BTRIM(company_name)) > 0),
    CONSTRAINT employer_profiles_recruiter_name_not_blank_check CHECK (LENGTH(BTRIM(recruiter_name)) > 0)
);

CREATE INDEX employer_profiles_company_name_idx ON employer_profiles (company_name);
