CREATE TABLE user_roles (
    user_id UUID NOT NULL,
    role_code VARCHAR(50) NOT NULL,
    granted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT user_roles_pkey PRIMARY KEY (user_id, role_code),
    CONSTRAINT user_roles_user_fk FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT user_roles_role_fk FOREIGN KEY (role_code) REFERENCES roles(code) ON DELETE RESTRICT
);

CREATE INDEX user_roles_role_code_idx ON user_roles (role_code);
