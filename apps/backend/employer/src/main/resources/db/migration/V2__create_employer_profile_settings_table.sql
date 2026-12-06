CREATE TYPE employer_profile_visibility AS ENUM (
    'PUBLIC',
    'TEAM_ONLY',
    'PRIVATE'
);

CREATE TABLE employer_profile_settings (
    employer_user_id UUID PRIMARY KEY,
    profile_visibility employer_profile_visibility NOT NULL DEFAULT 'TEAM_ONLY',
    discoverable BOOLEAN NOT NULL DEFAULT TRUE,
    allow_direct_messages BOOLEAN NOT NULL DEFAULT TRUE,
    candidate_interest_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    new_match_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    weekly_digest_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    marketing_emails_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT employer_profile_settings_employer_fk FOREIGN KEY (employer_user_id) REFERENCES employer_profiles(user_id) ON DELETE CASCADE
);

CREATE INDEX employer_profile_settings_discoverability_idx
    ON employer_profile_settings (discoverable, profile_visibility);
