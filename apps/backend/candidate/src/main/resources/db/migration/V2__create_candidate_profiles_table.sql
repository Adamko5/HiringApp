CREATE TABLE candidate_profiles (
    user_id UUID PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    headline VARCHAR(160),
    summary TEXT,
    city VARCHAR(120),
    country_code CHAR(2),
    primary_role_title VARCHAR(120),
    years_of_experience INTEGER,
    availability_status VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ,
    CONSTRAINT candidate_profiles_full_name_not_blank_check CHECK (LENGTH(BTRIM(full_name)) > 0),
    CONSTRAINT candidate_profiles_country_code_uppercase_check CHECK (
        country_code IS NULL OR country_code = UPPER(country_code)
    ),
    CONSTRAINT candidate_profiles_years_of_experience_check CHECK (
        years_of_experience IS NULL OR years_of_experience BETWEEN 0 AND 60
    ),
    CONSTRAINT candidate_profiles_availability_status_check CHECK (
        availability_status IN ('ACTIVELY_LOOKING', 'OPEN_TO_OFFERS', 'NOT_LOOKING')
    )
);

CREATE INDEX candidate_profiles_availability_status_idx ON candidate_profiles (availability_status);
