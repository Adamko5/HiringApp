INSERT INTO users (id, email, display_name, password_hash, status)
VALUES
    (
        '11111111-1111-4111-8111-111111111111',
        'candidate@example.com',
        'Demo Candidate',
        '{bcrypt}$2a$10$iNI7CkL8h0lri8HwRL4rde8Zh300J1zAB4uPbQ8xhFEYq5bUW8G0W',
        'ACTIVE'
    ),
    (
        '22222222-2222-4222-8222-222222222222',
        'employer@example.com',
        'Demo Employer',
        '{bcrypt}$2a$10$iNI7CkL8h0lri8HwRL4rde8Zh300J1zAB4uPbQ8xhFEYq5bUW8G0W',
        'ACTIVE'
    ),
    (
        '33333333-3333-4333-8333-333333333333',
        'admin@example.com',
        'Demo Administrator',
        '{bcrypt}$2a$10$iNI7CkL8h0lri8HwRL4rde8Zh300J1zAB4uPbQ8xhFEYq5bUW8G0W',
        'ACTIVE'
    ),
    (
        '12121212-1212-4212-8212-121212121212',
        'candidate.backend@example.com',
        'Demo Backend Candidate',
        '{bcrypt}$2a$10$iNI7CkL8h0lri8HwRL4rde8Zh300J1zAB4uPbQ8xhFEYq5bUW8G0W',
        'ACTIVE'
    ),
    (
        '13131313-1313-4313-8313-131313131313',
        'candidate.devops@example.com',
        'Demo DevOps Candidate',
        '{bcrypt}$2a$10$iNI7CkL8h0lri8HwRL4rde8Zh300J1zAB4uPbQ8xhFEYq5bUW8G0W',
        'ACTIVE'
    ),
    (
        '14141414-1414-4414-8414-141414141414',
        'candidate.anonymous@example.com',
        'Anonymous Demo Candidate',
        '{bcrypt}$2a$10$iNI7CkL8h0lri8HwRL4rde8Zh300J1zAB4uPbQ8xhFEYq5bUW8G0W',
        'ACTIVE'
    ),
    (
        '15151515-1515-4515-8515-151515151515',
        'candidate.private@example.com',
        'Private Demo Candidate',
        '{bcrypt}$2a$10$iNI7CkL8h0lri8HwRL4rde8Zh300J1zAB4uPbQ8xhFEYq5bUW8G0W',
        'ACTIVE'
    ),
    (
        '16161616-1616-4616-8616-161616161616',
        'candidate.hidden@example.com',
        'Hidden Demo Candidate',
        '{bcrypt}$2a$10$iNI7CkL8h0lri8HwRL4rde8Zh300J1zAB4uPbQ8xhFEYq5bUW8G0W',
        'ACTIVE'
    )
ON CONFLICT (email) DO UPDATE
SET
    display_name = EXCLUDED.display_name,
    password_hash = EXCLUDED.password_hash,
    status = EXCLUDED.status,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO user_roles (user_id, role_code)
VALUES
    ('11111111-1111-4111-8111-111111111111', 'CANDIDATE'),
    ('22222222-2222-4222-8222-222222222222', 'EMPLOYER'),
    ('33333333-3333-4333-8333-333333333333', 'ADMINISTRATOR'),
    ('12121212-1212-4212-8212-121212121212', 'CANDIDATE'),
    ('13131313-1313-4313-8313-131313131313', 'CANDIDATE'),
    ('14141414-1414-4414-8414-141414141414', 'CANDIDATE'),
    ('15151515-1515-4515-8515-151515151515', 'CANDIDATE'),
    ('16161616-1616-4616-8616-161616161616', 'CANDIDATE')
ON CONFLICT (user_id, role_code) DO NOTHING;
