-- Seed shared skills catalog
INSERT INTO shared.skills (id, name) VALUES
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1', 'JavaScript'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2', 'TypeScript'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa3', 'React'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa4', 'Svelte'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa5', 'Node.js'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa6', 'Python'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa7', 'Java'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa8', 'PostgreSQL'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa9', 'Docker'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab1', 'Kubernetes'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab2', 'AWS'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab3', 'Git'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab4', 'Agile/Scrum'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab5', 'REST API Design'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab6', 'GraphQL'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab7', 'CSS/Sass'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab8', 'HTML'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaab9', 'Project Management'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaac1', 'Data Analysis'),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaac2', 'Machine Learning')
ON CONFLICT (name) DO NOTHING;

-- Seed demo candidate profile for the demo candidate user
-- The demo candidate user_id matches the convention: 11111111-1111-4111-8111-111111111111
INSERT INTO candidate_profiles (user_id, full_name, headline, summary, city, country_code, primary_role_title, years_of_experience, availability_status)
VALUES (
    '11111111-1111-4111-8111-111111111111',
    'Alice Johnson',
    'Senior Frontend Engineer | Svelte & TypeScript Enthusiast',
    'Experienced frontend engineer with 7+ years building scalable web applications. Passionate about developer experience, component design systems, and accessible UI. Currently exploring opportunities in remote-first teams.',
    'Budapest',
    'HU',
    'Senior Frontend Engineer',
    7,
    'ACTIVELY_LOOKING'
)
ON CONFLICT (user_id) DO NOTHING;

-- Seed candidate profile settings
INSERT INTO candidate_profile_settings (candidate_user_id, is_anonymous, profile_visibility, discoverable, allow_direct_messages, job_alerts_enabled, weekly_summary_enabled, marketing_emails_enabled)
VALUES (
    '11111111-1111-4111-8111-111111111111',
    FALSE,
    'PUBLIC',
    TRUE,
    TRUE,
    TRUE,
    TRUE,
    FALSE
)
ON CONFLICT (candidate_user_id) DO NOTHING;

-- Seed candidate skills
INSERT INTO candidate_skills (candidate_user_id, skill_id)
SELECT '11111111-1111-4111-8111-111111111111', id FROM shared.skills WHERE name IN (
    'JavaScript', 'TypeScript', 'React', 'Svelte', 'Node.js', 'PostgreSQL', 'Docker', 'Git', 'CSS/Sass', 'HTML', 'REST API Design'
)
ON CONFLICT DO NOTHING;

-- Seed previous roles
INSERT INTO candidate_previous_roles (id, candidate_user_id, company_name, job_title, employment_type, start_date, end_date, description, sort_order)
VALUES
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaad01', '11111111-1111-4111-8111-111111111111', 'TechCorp Global', 'Senior Frontend Engineer', 'FULL_TIME', '2021-03-01', NULL, 'Leading frontend architecture for the core product. Migrated legacy jQuery codebase to Svelte. Established component library and design system used across 3 product teams.', 0),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaad02', '11111111-1111-4111-8111-111111111111', 'WebStudio Digital', 'Frontend Engineer', 'FULL_TIME', '2018-06-01', '2021-02-28', 'Built responsive web applications for diverse clients. Introduced TypeScript to the team. Reduced bundle size by 40% through code splitting and lazy loading.', 1),
    ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaad03', '11111111-1111-4111-8111-111111111111', 'StartupXYZ', 'Junior Developer', 'FULL_TIME', '2016-09-01', '2018-05-31', 'Full-stack development role working with React, Node.js, and MongoDB. Implemented CI/CD pipelines and automated testing.', 2)
ON CONFLICT (id) DO NOTHING;

-- Seed skills for previous roles
-- Senior Frontend Engineer at TechCorp skills
INSERT INTO candidate_previous_role_skills (previous_role_id, skill_id)
SELECT 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaad01', id FROM shared.skills WHERE name IN ('Svelte', 'TypeScript', 'JavaScript', 'CSS/Sass', 'HTML', 'Docker', 'REST API Design', 'Git')
ON CONFLICT DO NOTHING;

-- Frontend Engineer at WebStudio skills
INSERT INTO candidate_previous_role_skills (previous_role_id, skill_id)
SELECT 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaad02', id FROM shared.skills WHERE name IN ('React', 'JavaScript', 'TypeScript', 'CSS/Sass', 'HTML', 'Git')
ON CONFLICT DO NOTHING;

-- Junior Developer at StartupXYZ skills
INSERT INTO candidate_previous_role_skills (previous_role_id, skill_id)
SELECT 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaad03', id FROM shared.skills WHERE name IN ('React', 'JavaScript', 'Node.js', 'Git')
ON CONFLICT DO NOTHING;
