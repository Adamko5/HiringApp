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
        'REVIEW_INVITATION_DECLINED'
    ));