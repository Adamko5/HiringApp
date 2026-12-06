CREATE TABLE company_employers (
    company_id UUID NOT NULL,
    employer_user_id UUID NOT NULL,
    role VARCHAR(40) NOT NULL,
    joined_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT company_employers_pkey PRIMARY KEY (company_id, employer_user_id),
    CONSTRAINT company_employers_company_fk FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    CONSTRAINT company_employers_role_check CHECK (
        role IN ('ADMIN', 'MEMBER', 'VIEWER')
    )
);

CREATE INDEX company_employers_employer_user_id_idx ON company_employers (employer_user_id);
