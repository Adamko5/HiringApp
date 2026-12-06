CREATE TABLE candidate_profile_settings (
    candidate_user_id UUID PRIMARY KEY,
    is_anonymous BOOLEAN NOT NULL DEFAULT FALSE,
    profile_visibility VARCHAR(40) NOT NULL,
    discoverable BOOLEAN NOT NULL DEFAULT TRUE,
    allow_direct_messages BOOLEAN NOT NULL DEFAULT TRUE,
    job_alerts_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    weekly_summary_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    marketing_emails_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT candidate_profile_settings_candidate_fk FOREIGN KEY (candidate_user_id) REFERENCES candidate_profiles(user_id) ON DELETE CASCADE,
    CONSTRAINT candidate_profile_settings_profile_visibility_check CHECK (
        profile_visibility IN ('PUBLIC', 'LIMITED', 'PRIVATE')
    )
);

CREATE INDEX candidate_profile_settings_discoverability_idx
    ON candidate_profile_settings (discoverable, is_anonymous, profile_visibility);
