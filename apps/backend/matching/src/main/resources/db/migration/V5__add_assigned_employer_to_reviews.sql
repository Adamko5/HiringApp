ALTER TABLE candidate_reviews
    ADD COLUMN IF NOT EXISTS assigned_employer_user_id UUID;

ALTER TABLE candidate_review_activities DROP CONSTRAINT IF EXISTS chk_candidate_review_activities_type;

ALTER TABLE candidate_review_activities
    ADD CONSTRAINT chk_candidate_review_activities_type
    CHECK (activity_type IN (
        'SHORTLIST_CHANGED',
        'STATUS_CHANGED',
        'NOTE_ADDED',
        'NOTE_EDITED',
        'NOTE_DELETED',
        'REVIEW_CREATED',
        'REVIEW_INVITED',
        'REVIEW_INVITATION_ACCEPTED',
        'REVIEW_INVITATION_DECLINED',
        'ASSIGNMENT_CHANGED'
    ));

CREATE INDEX IF NOT EXISTS idx_candidate_reviews_assigned_employer
    ON candidate_reviews (assigned_employer_user_id)
    WHERE assigned_employer_user_id IS NOT NULL AND deleted_at IS NULL;