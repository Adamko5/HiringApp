CREATE TABLE candidate_skills (
    candidate_user_id UUID NOT NULL,
    skill_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT candidate_skills_pkey PRIMARY KEY (candidate_user_id, skill_id),
    CONSTRAINT candidate_skills_candidate_fk FOREIGN KEY (candidate_user_id) REFERENCES candidate_profiles(user_id) ON DELETE CASCADE,
    CONSTRAINT candidate_skills_skill_fk FOREIGN KEY (skill_id) REFERENCES shared.skills(id) ON DELETE RESTRICT
);

CREATE INDEX candidate_skills_skill_id_idx ON candidate_skills (skill_id);

CREATE TABLE candidate_previous_role_skills (
    previous_role_id UUID NOT NULL,
    skill_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT candidate_previous_role_skills_pkey PRIMARY KEY (previous_role_id, skill_id),
    CONSTRAINT candidate_previous_role_skills_previous_role_fk FOREIGN KEY (previous_role_id) REFERENCES candidate_previous_roles(id) ON DELETE CASCADE,
    CONSTRAINT candidate_previous_role_skills_skill_fk FOREIGN KEY (skill_id) REFERENCES shared.skills(id) ON DELETE RESTRICT
);

CREATE INDEX candidate_previous_role_skills_skill_id_idx ON candidate_previous_role_skills (skill_id);
