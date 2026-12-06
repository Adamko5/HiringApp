-- ============================================================================
-- Service-specific database roles for the HiringApp platform.
--
-- Each backend service gets its own PostgreSQL login role with the minimum
-- privileges it needs to operate.  The shared `hiringapp` role is kept for
-- schema migrations (Flyway) and admin actions.
--
-- Usage (docker):
--   1. Mount this file (or the whole `init-db/` directory) into the
--      postgres container's `/docker-entrypoint-initdb.d/` directory.
--      It will run once when the database volume is first created.
--   2. Set corresponding SPRING_DATASOURCE_USERNAME/SPRING_DATASOURCE_PASSWORD
--      environment variables in each service's docker-compose block.
--
-- Local development:
--   The default `application.yaml` for each service still uses the shared
--   `hiringapp` user, so `./gradlew bootRun` works without extra setup.
-- ============================================================================

CREATE SCHEMA IF NOT EXISTS auth;
CREATE SCHEMA IF NOT EXISTS candidate;
CREATE SCHEMA IF NOT EXISTS employer;
CREATE SCHEMA IF NOT EXISTS matching;
CREATE SCHEMA IF NOT EXISTS notification;
CREATE SCHEMA IF NOT EXISTS email;
CREATE SCHEMA IF NOT EXISTS shared;
CREATE SCHEMA IF NOT EXISTS storage;

-- ----------
-- Auth service
-- ----------
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'auth_service') THEN
        CREATE ROLE auth_service WITH LOGIN PASSWORD 'auth_service_dev' INHERIT;
    END IF;
END
$$;

GRANT CONNECT ON DATABASE hiringapp TO auth_service;
GRANT USAGE, CREATE ON SCHEMA auth TO auth_service;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA auth TO auth_service;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA auth TO auth_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA auth GRANT ALL ON TABLES TO auth_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA auth GRANT ALL ON SEQUENCES TO auth_service;

-- ----------
-- Candidate service
-- ----------
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'candidate_service') THEN
        CREATE ROLE candidate_service WITH LOGIN PASSWORD 'candidate_service_dev' INHERIT;
    END IF;
END
$$;

GRANT CONNECT ON DATABASE hiringapp TO candidate_service;
GRANT USAGE, CREATE ON SCHEMA candidate TO candidate_service;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA candidate TO candidate_service;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA candidate TO candidate_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA candidate GRANT ALL ON TABLES TO candidate_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA candidate GRANT ALL ON SEQUENCES TO candidate_service;

-- Candidate also needs write access to the shared schema (skills)
GRANT USAGE ON SCHEMA shared TO candidate_service;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA shared TO candidate_service;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA shared TO candidate_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA shared GRANT ALL ON TABLES TO candidate_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA shared GRANT ALL ON SEQUENCES TO candidate_service;

-- ----------
-- Employer service
-- ----------
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'employer_service') THEN
        CREATE ROLE employer_service WITH LOGIN PASSWORD 'employer_service_dev' INHERIT;
    END IF;
END
$$;

GRANT CONNECT ON DATABASE hiringapp TO employer_service;
GRANT USAGE, CREATE ON SCHEMA employer TO employer_service;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA employer TO employer_service;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA employer TO employer_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA employer GRANT ALL ON TABLES TO employer_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA employer GRANT ALL ON SEQUENCES TO employer_service;

-- Employer only needs read-only access to shared.skills
GRANT USAGE ON SCHEMA shared TO employer_service;
GRANT SELECT ON ALL TABLES IN SCHEMA shared TO employer_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA shared GRANT SELECT ON TABLES TO employer_service;

-- ----------
-- Matching service (future use)
-- ----------
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'matching_service') THEN
        CREATE ROLE matching_service WITH LOGIN PASSWORD 'matching_service_dev' INHERIT;
    END IF;
END
$$;

GRANT CONNECT ON DATABASE hiringapp TO matching_service;
GRANT USAGE, CREATE ON SCHEMA matching TO matching_service;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA matching TO matching_service;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA matching TO matching_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA matching GRANT ALL ON TABLES TO matching_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA matching GRANT ALL ON SEQUENCES TO matching_service;

-- Matching also needs read on both shared.skills and candidate/candidate_profiles
GRANT USAGE ON SCHEMA shared TO matching_service;
GRANT SELECT ON ALL TABLES IN SCHEMA shared TO matching_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA shared GRANT SELECT ON TABLES TO matching_service;

GRANT USAGE ON SCHEMA candidate TO matching_service;
GRANT SELECT ON ALL TABLES IN SCHEMA candidate TO matching_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA candidate GRANT SELECT ON TABLES TO matching_service;

GRANT USAGE ON SCHEMA employer TO matching_service;
GRANT SELECT ON ALL TABLES IN SCHEMA employer TO matching_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA employer GRANT SELECT ON TABLES TO matching_service;

-- ----------
-- Notification service
-- ----------
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'notification_service') THEN
        CREATE ROLE notification_service WITH LOGIN PASSWORD 'notification_service_dev' INHERIT;
    END IF;
END
$$;

GRANT CONNECT ON DATABASE hiringapp TO notification_service;
GRANT USAGE, CREATE ON SCHEMA notification TO notification_service;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA notification TO notification_service;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA notification TO notification_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA notification GRANT ALL ON TABLES TO notification_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA notification GRANT ALL ON SEQUENCES TO notification_service;

-- ----------
-- Email service
-- ----------
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'email_service') THEN
        CREATE ROLE email_service WITH LOGIN PASSWORD 'email_service_dev' INHERIT;
    END IF;
END
$$;

GRANT CONNECT ON DATABASE hiringapp TO email_service;
GRANT USAGE, CREATE ON SCHEMA email TO email_service;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA email TO email_service;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA email TO email_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA email GRANT ALL ON TABLES TO email_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA email GRANT ALL ON SEQUENCES TO email_service;

-- ----------
-- Storage service
-- ----------
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'storage_service') THEN
        CREATE ROLE storage_service WITH LOGIN PASSWORD 'storage_service_dev' INHERIT;
    END IF;
END
$$;

GRANT CONNECT ON DATABASE hiringapp TO storage_service;
GRANT USAGE, CREATE ON SCHEMA storage TO storage_service;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA storage TO storage_service;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA storage TO storage_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA storage GRANT ALL ON TABLES TO storage_service;
ALTER DEFAULT PRIVILEGES IN SCHEMA storage GRANT ALL ON SEQUENCES TO storage_service;
