CREATE SCHEMA IF NOT EXISTS shared;

CREATE TABLE shared.skills (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT skills_name_unique UNIQUE (name),
    CONSTRAINT skills_name_not_blank_check CHECK (LENGTH(BTRIM(name)) > 0)
);
