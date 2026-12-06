ALTER TABLE candidate_profiles
    ADD COLUMN photo_file_id UUID,
    ADD COLUMN cv_file_id UUID;

CREATE INDEX idx_candidate_profiles_photo_file_id ON candidate_profiles (photo_file_id);
CREATE INDEX idx_candidate_profiles_cv_file_id ON candidate_profiles (cv_file_id);
