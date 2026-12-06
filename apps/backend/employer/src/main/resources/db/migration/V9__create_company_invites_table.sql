CREATE TABLE company_invites (
    id UUID PRIMARY KEY,
    company_id UUID NOT NULL,
    invited_email VARCHAR(320) NOT NULL,
    invite_token VARCHAR(64) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL,
    invited_by_user_id UUID NOT NULL,
    accepted_by_user_id UUID,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accepted_at TIMESTAMPTZ,
    CONSTRAINT company_invites_company_fk FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    CONSTRAINT company_invites_email_not_blank_check CHECK (LENGTH(BTRIM(invited_email)) > 0),
    CONSTRAINT company_invites_status_check CHECK (
        status IN ('PENDING', 'ACCEPTED', 'EXPIRED', 'CANCELLED')
    )
);

CREATE INDEX company_invites_company_id_idx ON company_invites (company_id);
CREATE INDEX company_invites_status_idx ON company_invites (status);
CREATE UNIQUE INDEX company_invites_pending_email_idx
    ON company_invites (company_id, LOWER(invited_email))
    WHERE status = 'PENDING';
