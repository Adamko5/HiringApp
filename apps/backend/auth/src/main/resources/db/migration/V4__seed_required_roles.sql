INSERT INTO roles (code, display_name, description)
VALUES
    ('CANDIDATE', 'Candidate', 'Candidate-facing role for job seekers.'),
    ('EMPLOYER', 'Employer', 'Employer-facing role for recruiters and hiring teams.')
ON CONFLICT (code) DO UPDATE
SET
    display_name = EXCLUDED.display_name,
    description = EXCLUDED.description;
