-- Seed additional shared skills not in V7 (Kotlin, Spring Boot)
INSERT INTO shared.skills (id, name)
VALUES
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad1', 'Kotlin'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad2', 'Spring Boot')
ON CONFLICT (name) DO NOTHING;

INSERT INTO candidate_profiles (
    user_id,
    full_name,
    headline,
    summary,
    city,
    country_code,
    primary_role_title,
    years_of_experience,
    availability_status
)
VALUES
    (
        '11111111-1111-4111-8111-111111111111',
        'Demo Candidate',
        'Senior full-stack engineer focused on TypeScript and Kotlin products',
        'Builds polished candidate-facing experiences and reliable backend APIs, with a strong bias for clean product thinking and maintainable implementation details.',
        'Budapest',
        'HU',
        'Full-stack Engineer',
        7,
        'OPEN_TO_OFFERS'
    )
ON CONFLICT (user_id) DO UPDATE
SET
    full_name = EXCLUDED.full_name,
    headline = EXCLUDED.headline,
    summary = EXCLUDED.summary,
    city = EXCLUDED.city,
    country_code = EXCLUDED.country_code,
    primary_role_title = EXCLUDED.primary_role_title,
    years_of_experience = EXCLUDED.years_of_experience,
    availability_status = EXCLUDED.availability_status,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO candidate_profile_settings (
    candidate_user_id,
    is_anonymous,
    profile_visibility,
    discoverable,
    allow_direct_messages,
    job_alerts_enabled,
    weekly_summary_enabled,
    marketing_emails_enabled
)
VALUES
    (
        '11111111-1111-4111-8111-111111111111',
        TRUE,
        'LIMITED',
        TRUE,
        TRUE,
        TRUE,
        TRUE,
        FALSE
    )
ON CONFLICT (candidate_user_id) DO UPDATE
SET
    is_anonymous = EXCLUDED.is_anonymous,
    profile_visibility = EXCLUDED.profile_visibility,
    discoverable = EXCLUDED.discoverable,
    allow_direct_messages = EXCLUDED.allow_direct_messages,
    job_alerts_enabled = EXCLUDED.job_alerts_enabled,
    weekly_summary_enabled = EXCLUDED.weekly_summary_enabled,
    marketing_emails_enabled = EXCLUDED.marketing_emails_enabled,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO candidate_previous_roles (
    id,
    candidate_user_id,
    company_name,
    job_title,
    employment_type,
    start_date,
    end_date,
    description,
    sort_order
)
VALUES
    (
        '44444444-4444-4444-8444-444444444441',
        '11111111-1111-4111-8111-111111111111',
        'BrightForge',
        'Senior Frontend Engineer',
        'FULL_TIME',
        DATE '2022-04-01',
        NULL,
        'Owns candidate-facing workflows, design-system adoption, and high-trust product delivery across the hiring funnel.',
        0
    ),
    (
        '44444444-4444-4444-8444-444444444442',
        '11111111-1111-4111-8111-111111111111',
        'CloudAnchor',
        'Software Engineer',
        'FULL_TIME',
        DATE '2018-01-08',
        DATE '2022-03-31',
        'Worked across Kotlin services and data flows, shipping backend capabilities and internal tooling for platform teams.',
        1
    )
ON CONFLICT (id) DO UPDATE
SET
    candidate_user_id = EXCLUDED.candidate_user_id,
    company_name = EXCLUDED.company_name,
    job_title = EXCLUDED.job_title,
    employment_type = EXCLUDED.employment_type,
    start_date = EXCLUDED.start_date,
    end_date = EXCLUDED.end_date,
    description = EXCLUDED.description,
    sort_order = EXCLUDED.sort_order,
    updated_at = CURRENT_TIMESTAMP;

-- V7 skill IDs: aaa1=JavaScript, aaa2=TypeScript, aaa3=React, aaa4=Svelte, aaa5=Node.js, aaa6=Python, aaa7=Java,
-- aaa8=PostgreSQL, aaa9=Docker, aab1=Kubernetes, aab2=AWS, aab3=Git, aab4=Agile/Scrum, aab5=REST API Design,
-- aab6=GraphQL, aab7=CSS/Sass, aab8=HTML, aab9=Project Management, aac1=Data Analysis, aac2=Machine Learning
INSERT INTO candidate_skills (candidate_user_id, skill_id)
VALUES
    ('11111111-1111-4111-8111-111111111111', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2'), -- TypeScript
    ('11111111-1111-4111-8111-111111111111', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa4'), -- Svelte
    ('11111111-1111-4111-8111-111111111111', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad1'), -- Kotlin (dev-seed only)
    ('11111111-1111-4111-8111-111111111111', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad2'), -- Spring Boot (dev-seed only)
    ('11111111-1111-4111-8111-111111111111', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa8'), -- PostgreSQL
    ('11111111-1111-4111-8111-111111111111', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa9'), -- Docker
    ('11111111-1111-4111-8111-111111111111', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab5')  -- REST API Design
ON CONFLICT (candidate_user_id, skill_id) DO NOTHING;

INSERT INTO candidate_previous_role_skills (previous_role_id, skill_id)
VALUES
    ('44444444-4444-4444-8444-444444444441', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2'), -- TypeScript
    ('44444444-4444-4444-8444-444444444441', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1'), -- JavaScript
    ('44444444-4444-4444-8444-444444444441', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa4'), -- Svelte
    ('44444444-4444-4444-8444-444444444441', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab5'), -- REST API Design
    ('44444444-4444-4444-8444-444444444442', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad1'), -- Kotlin
    ('44444444-4444-4444-8444-444444444442', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad2'), -- Spring Boot
    ('44444444-4444-4444-8444-444444444442', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa8'), -- PostgreSQL
    ('44444444-4444-4444-8444-444444444442', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa9')  -- Docker
ON CONFLICT (previous_role_id, skill_id) DO NOTHING;

-- Additional dashboard demo candidates for employer matching QA.
INSERT INTO candidate_profiles (
    user_id,
    full_name,
    headline,
    summary,
    city,
    country_code,
    primary_role_title,
    years_of_experience,
    availability_status
)
VALUES
    (
        '12121212-1212-4212-8212-121212121212',
        'Maya Novak',
        'Backend platform engineer building Kotlin services and resilient APIs',
        'Designs Spring Boot services, PostgreSQL schemas, and operational API foundations for product teams that need reliable platform capabilities.',
        'Bratislava',
        'SK',
        'Backend Engineer',
        6,
        'ACTIVELY_LOOKING'
    ),
    (
        '13131313-1313-4313-8313-131313131313',
        'Leo Carter',
        'DevOps engineer focused on AWS, Kubernetes, and delivery automation',
        'Improves deployment reliability, observability, and cloud infrastructure with a practical bias toward repeatable delivery workflows.',
        'Austin',
        'US',
        'DevOps Engineer',
        5,
        'OPEN_TO_OFFERS'
    ),
    (
        '14141414-1414-4414-8414-141414141414',
        'Hidden Name',
        'Senior backend engineer open to remote platform roles',
        'Builds JVM services, REST APIs, and database-backed product capabilities while preferring anonymous discovery until mutual interest is clear.',
        'Prague',
        'CZ',
        'Senior Backend Engineer',
        8,
        'ACTIVELY_LOOKING'
    ),
    (
        '15151515-1515-4515-8515-151515151515',
        'Priya Shah',
        'Private profile that must never appear in employer discovery',
        'This seeded profile exists to verify that PRIVATE candidates are excluded from dashboard results and saved-only discovery.',
        'London',
        'GB',
        'Machine Learning Engineer',
        9,
        'OPEN_TO_OFFERS'
    ),
    (
        '16161616-1616-4616-8616-161616161616',
        'Jonas Weber',
        'Non-discoverable profile that must never appear in employer discovery',
        'This seeded profile exists to verify that discoverable=false candidates are excluded even when skills match a job.',
        'Berlin',
        'DE',
        'Backend Engineer',
        4,
        'ACTIVELY_LOOKING'
    )
ON CONFLICT (user_id) DO UPDATE
SET
    full_name = EXCLUDED.full_name,
    headline = EXCLUDED.headline,
    summary = EXCLUDED.summary,
    city = EXCLUDED.city,
    country_code = EXCLUDED.country_code,
    primary_role_title = EXCLUDED.primary_role_title,
    years_of_experience = EXCLUDED.years_of_experience,
    availability_status = EXCLUDED.availability_status,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO candidate_profile_settings (
    candidate_user_id,
    is_anonymous,
    profile_visibility,
    discoverable,
    allow_direct_messages,
    job_alerts_enabled,
    weekly_summary_enabled,
    marketing_emails_enabled
)
VALUES
    ('12121212-1212-4212-8212-121212121212', FALSE, 'PUBLIC', TRUE, TRUE, TRUE, TRUE, FALSE),
    ('13131313-1313-4313-8313-131313131313', FALSE, 'PUBLIC', TRUE, TRUE, TRUE, TRUE, FALSE),
    ('14141414-1414-4414-8414-141414141414', TRUE, 'LIMITED', TRUE, TRUE, TRUE, TRUE, FALSE),
    ('15151515-1515-4515-8515-151515151515', FALSE, 'PRIVATE', TRUE, TRUE, TRUE, TRUE, FALSE),
    ('16161616-1616-4616-8616-161616161616', FALSE, 'PUBLIC', FALSE, TRUE, TRUE, TRUE, FALSE)
ON CONFLICT (candidate_user_id) DO UPDATE
SET
    is_anonymous = EXCLUDED.is_anonymous,
    profile_visibility = EXCLUDED.profile_visibility,
    discoverable = EXCLUDED.discoverable,
    allow_direct_messages = EXCLUDED.allow_direct_messages,
    job_alerts_enabled = EXCLUDED.job_alerts_enabled,
    weekly_summary_enabled = EXCLUDED.weekly_summary_enabled,
    marketing_emails_enabled = EXCLUDED.marketing_emails_enabled,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO candidate_skills (candidate_user_id, skill_id)
VALUES
    ('12121212-1212-4212-8212-121212121212', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad1'),
    ('12121212-1212-4212-8212-121212121212', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad2'),
    ('12121212-1212-4212-8212-121212121212', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa8'),
    ('12121212-1212-4212-8212-121212121212', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa9'),
    ('12121212-1212-4212-8212-121212121212', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab5'),
    ('13131313-1313-4313-8313-131313131313', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab2'),
    ('13131313-1313-4313-8313-131313131313', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab1'),
    ('13131313-1313-4313-8313-131313131313', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa9'),
    ('13131313-1313-4313-8313-131313131313', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa6'),
    ('14141414-1414-4414-8414-141414141414', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa7'),
    ('14141414-1414-4414-8414-141414141414', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa8'),
    ('14141414-1414-4414-8414-141414141414', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab5'),
    ('15151515-1515-4515-8515-151515151515', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaac2'),
    ('15151515-1515-4515-8515-151515151515', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa6'),
    ('16161616-1616-4616-8616-161616161616', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad1'),
    ('16161616-1616-4616-8616-161616161616', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad2'),
    ('16161616-1616-4616-8616-161616161616', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab5')
ON CONFLICT (candidate_user_id, skill_id) DO NOTHING;

INSERT INTO candidate_previous_roles (
    id,
    candidate_user_id,
    company_name,
    job_title,
    employment_type,
    start_date,
    end_date,
    description,
    sort_order
)
VALUES
    ('55555555-5555-4555-8555-555555555551', '12121212-1212-4212-8212-121212121212', 'PlatformWorks', 'Backend Engineer', 'FULL_TIME', DATE '2020-02-01', NULL, 'Built Kotlin services, PostgreSQL-backed workflows, and REST APIs for internal platform teams.', 0),
    ('55555555-5555-4555-8555-555555555552', '13131313-1313-4313-8313-131313131313', 'CloudOps Lab', 'DevOps Engineer', 'FULL_TIME', DATE '2021-05-01', NULL, 'Owned AWS infrastructure, Kubernetes delivery, and Docker-based deployment pipelines.', 0),
    ('55555555-5555-4555-8555-555555555553', '14141414-1414-4414-8414-141414141414', 'Stealth Systems', 'Senior Backend Engineer', 'FULL_TIME', DATE '2018-09-01', NULL, 'Delivered Java APIs and database-heavy product capabilities for distributed teams.', 0),
    ('55555555-5555-4555-8555-555555555554', '15151515-1515-4515-8515-151515151515', 'DataSphere', 'Machine Learning Engineer', 'FULL_TIME', DATE '2017-01-01', NULL, 'Created model-serving tools and data pipelines for analytics teams.', 0),
    ('55555555-5555-4555-8555-555555555555', '16161616-1616-4616-8616-161616161616', 'Hidden Platform Co', 'Backend Engineer', 'FULL_TIME', DATE '2022-01-01', NULL, 'Built backend services for a non-discoverable profile fixture.', 0)
ON CONFLICT (id) DO UPDATE
SET
    candidate_user_id = EXCLUDED.candidate_user_id,
    company_name = EXCLUDED.company_name,
    job_title = EXCLUDED.job_title,
    employment_type = EXCLUDED.employment_type,
    start_date = EXCLUDED.start_date,
    end_date = EXCLUDED.end_date,
    description = EXCLUDED.description,
    sort_order = EXCLUDED.sort_order,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO candidate_previous_role_skills (previous_role_id, skill_id)
VALUES
    ('55555555-5555-4555-8555-555555555551', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad1'),
    ('55555555-5555-4555-8555-555555555551', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad2'),
    ('55555555-5555-4555-8555-555555555551', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa8'),
    ('55555555-5555-4555-8555-555555555552', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab2'),
    ('55555555-5555-4555-8555-555555555552', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab1'),
    ('55555555-5555-4555-8555-555555555552', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa9'),
    ('55555555-5555-4555-8555-555555555553', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa7'),
    ('55555555-5555-4555-8555-555555555553', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa8'),
    ('55555555-5555-4555-8555-555555555553', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab5'),
    ('55555555-5555-4555-8555-555555555554', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaac2'),
    ('55555555-5555-4555-8555-555555555555', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaad1')
ON CONFLICT (previous_role_id, skill_id) DO NOTHING;
