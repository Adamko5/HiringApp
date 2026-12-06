-- Seed demo employer profile for the demo employer user
-- The demo employer user_id matches the convention: 22222222-2222-4222-8222-222222222222
INSERT INTO employer_profiles (user_id, company_name, recruiter_name, job_title, department, phone, location)
VALUES (
    '22222222-2222-4222-8222-222222222222',
    'TechCorp Global',
    'Bob Smith',
    'Engineering Manager',
    'Engineering',
    '+12025550146',
    'San Francisco, CA'
)
ON CONFLICT (user_id) DO NOTHING;

-- Seed employer profile settings
INSERT INTO employer_profile_settings (employer_user_id, profile_visibility, discoverable, allow_direct_messages, candidate_interest_alerts, new_match_alerts, weekly_digest_enabled, marketing_emails_enabled)
VALUES (
    '22222222-2222-4222-8222-222222222222',
    'PUBLIC',
    TRUE,
    TRUE,
    TRUE,
    TRUE,
    TRUE,
    FALSE
)
ON CONFLICT (employer_user_id) DO NOTHING;

-- Seed demo company
INSERT INTO companies (id, company_name, description, website, industry, size_range, location, country_code, verification_status)
VALUES (
    'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa',
    'TechCorp Global',
    'A leading technology company specializing in innovative software solutions and digital transformation. With offices across 12 countries, TechCorp serves millions of users worldwide.',
    'https://techcorp.example.com',
    'Information Technology',
    '1000+',
    'San Francisco, CA',
    'US',
    'VERIFIED'
)
ON CONFLICT (id) DO NOTHING;

-- Link the demo employer user to TechCorp as an ADMIN
INSERT INTO company_employers (company_id, employer_user_id, role)
VALUES (
    'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa',
    '22222222-2222-4222-8222-222222222222',
    'ADMIN'
)
ON CONFLICT (company_id, employer_user_id) DO NOTHING;

-- Seed demo jobs
INSERT INTO jobs (id, company_id, title, description, requirements, responsibilities, employment_type, location, country_code, remote_allowed, salary_currency, salary_min, salary_max, salary_period, status, published_at)
VALUES
    (
        'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb1',
        'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa',
        'Senior Frontend Engineer',
        'We are looking for an experienced Frontend Engineer to join our growing platform team. You will work on building and maintaining our core product suite using modern web technologies.',
        '- 5+ years of experience in frontend development\n- Strong proficiency in JavaScript/TypeScript\n- Experience with Svelte or React\n- Understanding of web performance optimization\n- Familiarity with modern CSS and responsive design\n- Experience with component library development',
        '- Build and maintain responsive user interfaces\n- Collaborate with backend engineers on API design\n- Participate in code reviews and mentoring\n- Contribute to our component library and design system\n- Drive frontend architecture decisions',
        'FULL_TIME',
        'San Francisco, CA',
        'US',
        TRUE,
        'USD',
        150000,
        200000,
        'YEARLY',
        'PUBLISHED',
        NOW()
    ),
    (
        'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb2',
        'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa',
        'Backend Engineer - Platform',
        'Join our platform engineering team to build scalable microservices powering our global platform. You will design and implement APIs, work with distributed systems, and shape our cloud infrastructure.',
        '- 4+ years of backend development experience\n- Strong proficiency in Java or Kotlin\n- Experience with Spring Boot\n- Familiarity with PostgreSQL and Redis\n- Understanding of microservices architecture\n- Experience with Docker and Kubernetes',
        '- Design and implement RESTful APIs\n- Build and maintain microservices\n- Optimize database queries and schema design\n- Participate in on-call rotation\n- Document architecture and APIs',
        'FULL_TIME',
        'San Francisco, CA',
        'US',
        TRUE,
        'USD',
        140000,
        190000,
        'YEARLY',
        'PUBLISHED',
        NOW()
    ),
    (
        'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb3',
        'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa',
        'DevOps Engineer',
        'We are seeking a DevOps Engineer to help us build and maintain our cloud infrastructure. You will work closely with development teams to ensure reliable, scalable, and secure deployments.',
        '- 3+ years of DevOps/SRE experience\n- Strong knowledge of AWS or GCP\n- Experience with Terraform or Pulumi\n- Proficiency in scripting with Python or Bash\n- Experience with CI/CD pipelines (GitHub Actions, GitLab CI)\n- Knowledge of monitoring and observability tools',
        '- Manage and improve cloud infrastructure\n- Automate deployment processes\n- Implement monitoring and alerting\n- Optimize cost and resource utilization\n- Document infrastructure architecture',
        'FULL_TIME',
        'Remote',
        NULL,
        TRUE,
        'USD',
        130000,
        175000,
        'YEARLY',
        'PUBLISHED',
        NOW()
    )
ON CONFLICT (id) DO NOTHING;

-- Link demo job skills to shared skills catalog
INSERT INTO job_skills (job_id, skill_id, requirement_level)
SELECT 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb1', id, 'REQUIRED' FROM shared.skills WHERE name IN ('JavaScript', 'TypeScript', 'React', 'Svelte', 'CSS/Sass', 'HTML')
ON CONFLICT DO NOTHING;

INSERT INTO job_skills (job_id, skill_id, requirement_level)
SELECT 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb2', id, 'REQUIRED' FROM shared.skills WHERE name IN ('Java', 'PostgreSQL', 'Docker', 'Git')
ON CONFLICT DO NOTHING;

INSERT INTO job_skills (job_id, skill_id, requirement_level)
SELECT 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb2', id, 'PREFERRED' FROM shared.skills WHERE name IN ('Kubernetes', 'AWS')
ON CONFLICT DO NOTHING;

INSERT INTO job_skills (job_id, skill_id, requirement_level)
SELECT 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb3', id, 'REQUIRED' FROM shared.skills WHERE name IN ('AWS', 'Docker')
ON CONFLICT DO NOTHING;

INSERT INTO job_skills (job_id, skill_id, requirement_level)
SELECT 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb3', id, 'PREFERRED' FROM shared.skills WHERE name IN ('Python', 'Kubernetes')
ON CONFLICT DO NOTHING;

-- Assign the demo employer user as manager of all demo jobs
INSERT INTO job_managers (job_id, employer_user_id)
SELECT id, '22222222-2222-4222-8222-222222222222' FROM jobs WHERE company_id = 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa'
ON CONFLICT DO NOTHING;
