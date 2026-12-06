CREATE TABLE companies (
    id UUID PRIMARY KEY,
    company_name VARCHAR(200) NOT NULL,
    description TEXT,
    website VARCHAR(120),
    industry VARCHAR(120),
    size_range VARCHAR(40),
    location VARCHAR(120),
    country_code VARCHAR(2),
    logo_url VARCHAR(120),
    phone VARCHAR(30),
    verification_status VARCHAR(50) NOT NULL DEFAULT 'UNVERIFIED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ,
    CONSTRAINT companies_company_name_not_blank_check CHECK (LENGTH(BTRIM(company_name)) > 0),
    CONSTRAINT companies_country_code_uppercase_check CHECK (
        country_code IS NULL OR country_code = UPPER(country_code)
    ),
    CONSTRAINT companies_verification_status_check CHECK (
        verification_status IN ('UNVERIFIED', 'PENDING', 'VERIFIED', 'REJECTED')
    )
);

CREATE INDEX companies_company_name_idx ON companies (company_name);
CREATE INDEX companies_industry_idx ON companies (industry);
CREATE INDEX companies_verification_status_idx ON companies (verification_status);
