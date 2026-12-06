INSERT INTO employer_profiles (
    user_id,
    company_name,
    recruiter_name,
    job_title,
    department,
    phone,
    location
)
VALUES
    (
        '22222222-2222-4222-8222-222222222222',
        'TechHire Solutions',
        'Jane Smith',
        'VP of Engineering',
        'Engineering',
        '+12025550146',
        'San Francisco, CA'
    )
ON CONFLICT (user_id) DO UPDATE
SET
    company_name = EXCLUDED.company_name,
    recruiter_name = EXCLUDED.recruiter_name,
    job_title = EXCLUDED.job_title,
    department = EXCLUDED.department,
    phone = EXCLUDED.phone,
    location = EXCLUDED.location,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO employer_profile_settings (
    employer_user_id,
    profile_visibility,
    discoverable,
    allow_direct_messages,
    candidate_interest_alerts,
    new_match_alerts,
    weekly_digest_enabled,
    marketing_emails_enabled
)
VALUES
    (
        '22222222-2222-4222-8222-222222222222',
        'PUBLIC',
        TRUE,
        TRUE,
        TRUE,
        TRUE,
        TRUE,
        FALSE
    )
ON CONFLICT (employer_user_id) DO UPDATE
SET
    profile_visibility = EXCLUDED.profile_visibility,
    discoverable = EXCLUDED.discoverable,
    allow_direct_messages = EXCLUDED.allow_direct_messages,
    candidate_interest_alerts = EXCLUDED.candidate_interest_alerts,
    new_match_alerts = EXCLUDED.new_match_alerts,
    weekly_digest_enabled = EXCLUDED.weekly_digest_enabled,
    marketing_emails_enabled = EXCLUDED.marketing_emails_enabled,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO jobs (
    id,
    company_id,
    title,
    description,
    requirements,
    responsibilities,
    employment_type,
    location,
    country_code,
    remote_allowed,
    salary_currency,
    salary_min,
    salary_max,
    salary_period,
    status,
    published_at,
    closed_at
)
VALUES
    (
        'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbd1',
        'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa',
        'Draft Product Engineer',
        'Draft fixture for verifying that unpublished jobs are not selectable for candidate matching.',
        '- Product engineering experience',
        '- Build product workflows',
        'FULL_TIME',
        'San Francisco, CA',
        'US',
        TRUE,
        'USD',
        130000,
        170000,
        'YEARLY',
        'DRAFT',
        NULL,
        NULL
    ),
    (
        'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbc1',
        'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa',
        'Closed Backend Engineer',
        'Closed fixture for verifying that closed jobs are not selectable for candidate matching.',
        '- Backend engineering experience',
        '- Maintain service APIs',
        'FULL_TIME',
        'San Francisco, CA',
        'US',
        TRUE,
        'USD',
        130000,
        170000,
        'YEARLY',
        'CLOSED',
        NOW() - INTERVAL '30 days',
        NOW()
    )
ON CONFLICT (id) DO UPDATE
SET
    title = EXCLUDED.title,
    description = EXCLUDED.description,
    requirements = EXCLUDED.requirements,
    responsibilities = EXCLUDED.responsibilities,
    employment_type = EXCLUDED.employment_type,
    location = EXCLUDED.location,
    country_code = EXCLUDED.country_code,
    remote_allowed = EXCLUDED.remote_allowed,
    salary_currency = EXCLUDED.salary_currency,
    salary_min = EXCLUDED.salary_min,
    salary_max = EXCLUDED.salary_max,
    salary_period = EXCLUDED.salary_period,
    status = EXCLUDED.status,
    published_at = EXCLUDED.published_at,
    closed_at = EXCLUDED.closed_at,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO job_skills (job_id, skill_id, requirement_level)
SELECT 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbd1', id, 'REQUIRED'
FROM shared.skills
WHERE name IN ('TypeScript', 'REST API Design')
ON CONFLICT DO NOTHING;

INSERT INTO job_skills (job_id, skill_id, requirement_level)
SELECT 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbc1', id, 'REQUIRED'
FROM shared.skills
WHERE name IN ('Java', 'PostgreSQL')
ON CONFLICT DO NOTHING;

INSERT INTO job_managers (job_id, employer_user_id)
VALUES
    ('bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbd1', '22222222-2222-4222-8222-222222222222'),
    ('bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbc1', '22222222-2222-4222-8222-222222222222')
ON CONFLICT DO NOTHING;
