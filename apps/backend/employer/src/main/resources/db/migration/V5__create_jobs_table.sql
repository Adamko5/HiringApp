CREATE TABLE jobs (
    id UUID PRIMARY KEY,
    company_id UUID NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    requirements TEXT,
    responsibilities TEXT,
    employment_type VARCHAR(40) NOT NULL,
    location VARCHAR(120),
    country_code VARCHAR(2),
    remote_allowed BOOLEAN NOT NULL DEFAULT FALSE,
    salary_currency VARCHAR(40),
    salary_min INTEGER,
    salary_max INTEGER,
    salary_period VARCHAR(40),
    status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
    expires_at DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMPTZ,
    closed_at TIMESTAMPTZ,
    CONSTRAINT jobs_company_fk FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    CONSTRAINT jobs_title_not_blank_check CHECK (LENGTH(BTRIM(title)) > 0),
    CONSTRAINT jobs_description_not_blank_check CHECK (LENGTH(BTRIM(description)) > 0),
    CONSTRAINT jobs_employment_type_check CHECK (
        employment_type IN ('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERN', 'FREELANCE')
    ),
    CONSTRAINT jobs_country_code_uppercase_check CHECK (
        country_code IS NULL OR country_code = UPPER(country_code)
    ),
    CONSTRAINT jobs_salary_range_check CHECK (
        salary_min IS NULL OR salary_max IS NULL OR salary_max >= salary_min
    ),
    CONSTRAINT jobs_status_check CHECK (
        status IN ('DRAFT', 'PUBLISHED', 'FILLED', 'CLOSED', 'ARCHIVED')
    )
);

CREATE INDEX jobs_company_id_idx ON jobs (company_id);
CREATE INDEX jobs_status_idx ON jobs (status);
CREATE INDEX jobs_employment_type_idx ON jobs (employment_type);
