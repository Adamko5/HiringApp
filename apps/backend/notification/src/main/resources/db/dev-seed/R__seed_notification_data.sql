INSERT INTO notifications (
    id,
    recipient_user_id,
    type,
    title,
    body,
    payload,
    dedupe_key,
    read_at,
    created_at
)
VALUES
    (
        '77777777-7777-4777-8777-777777777701',
        '22222222-2222-4222-8222-222222222222',
        'COMPANY_INVITE_ACCEPTED',
        'TechHire Solutions - new team member joined',
        'new.employer@example.com has accepted the invitation and joined the company.',
        '{"companyId":"aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa","companyName":"TechHire Solutions","email":"new.employer@example.com","acceptedEmployerUserId":"99999999-9999-4999-8999-999999999999"}'::jsonb,
        'dev-seed-invite-accepted',
        NULL,
        NOW() - INTERVAL '2 hours'
    ),
    (
        '77777777-7777-4777-8777-777777777702',
        '22222222-2222-4222-8222-222222222222',
        'NEW_MATCH',
        'New candidate match',
        'Demo Candidate is a strong match for your product engineering search.',
        '{"candidateUserId":"11111111-1111-4111-8111-111111111111","jobId":"bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbd1"}'::jsonb,
        'dev-seed-employer-new-match',
        NULL,
        NOW() - INTERVAL '1 day'
    ),
    (
        '77777777-7777-4777-8777-777777777703',
        '11111111-1111-4111-8111-111111111111',
        'APPLICATION_STATUS_CHANGE',
        'Application status changed',
        'Your application status was updated.',
        '{"jobId":"bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbd1","status":"REVIEWING"}'::jsonb,
        'dev-seed-candidate-status-change',
        NULL,
        NOW() - INTERVAL '3 hours'
    ),
    (
        '77777777-7777-4777-8777-777777777704',
        '11111111-1111-4111-8111-111111111111',
        'CANDIDATE_SAVED_YOU',
        'An employer saved your profile',
        'TechHire Solutions saved your profile for future review.',
        '{"companyId":"aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa","companyName":"TechHire Solutions"}'::jsonb,
        'dev-seed-candidate-saved',
        NOW() - INTERVAL '30 minutes',
        NOW() - INTERVAL '2 days'
    )
ON CONFLICT (id) DO UPDATE
SET
    recipient_user_id = EXCLUDED.recipient_user_id,
    type = EXCLUDED.type,
    title = EXCLUDED.title,
    body = EXCLUDED.body,
    payload = EXCLUDED.payload,
    dedupe_key = EXCLUDED.dedupe_key,
    read_at = EXCLUDED.read_at,
    created_at = EXCLUDED.created_at;

INSERT INTO notification_preferences (
    user_id,
    notification_type,
    channel,
    enabled,
    updated_at
)
VALUES
    ('11111111-1111-4111-8111-111111111111', 'CANDIDATE_SAVED_YOU', 'IN_APP', TRUE, NOW()),
    ('11111111-1111-4111-8111-111111111111', 'APPLICATION_STATUS_CHANGE', 'IN_APP', TRUE, NOW()),
    ('22222222-2222-4222-8222-222222222222', 'COMPANY_INVITE_ACCEPTED', 'IN_APP', TRUE, NOW()),
    ('22222222-2222-4222-8222-222222222222', 'NEW_MATCH', 'IN_APP', TRUE, NOW())
ON CONFLICT (user_id, notification_type, channel) DO UPDATE
SET
    enabled = EXCLUDED.enabled,
    updated_at = EXCLUDED.updated_at;
