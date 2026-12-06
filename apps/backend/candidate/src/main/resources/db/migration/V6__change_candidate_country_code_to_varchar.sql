ALTER TABLE candidate_profiles
    ALTER COLUMN country_code TYPE VARCHAR(2)
    USING NULLIF(BTRIM(country_code), '');
