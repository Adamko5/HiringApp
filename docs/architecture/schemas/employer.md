# employer Schema

> **Owning service:** `employer`
> **Database schema:** `employer`
> **Flyway location:** `apps/backend/employer/src/main/resources/db/migration/`

## Tables

- `employer_profiles`
- `employer_profile_settings`
- `companies`
- `company_employers`
- `jobs`
- `job_skills`
- `job_managers`

## ER Diagram

```mermaid
erDiagram
    employer_profiles {
        uuid user_id PK                   "same value as auth.users(id)"
        varchar(200) company_name         "NOT NULL, trimmed not blank"
        varchar(150) recruiter_name       "NOT NULL, trimmed not blank"
        varchar(160) job_title            "nullable"
        varchar(120) department           "nullable"
        varchar(30) phone                 "nullable"
        varchar(120) location             "nullable"
        timestamptz created_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz updated_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz deleted_at            "nullable, soft delete"
    }

    employer_profile_settings {
        uuid employer_user_id PK          "FK to employer_profiles(user_id)"
        varchar(40) profile_visibility    "NOT NULL, default TEAM_ONLY, IN('PUBLIC','TEAM_ONLY','PRIVATE')"
        boolean discoverable              "NOT NULL, default TRUE"
        boolean allow_direct_messages     "NOT NULL, default TRUE"
        boolean candidate_interest_alerts "NOT NULL, default TRUE"
        boolean new_match_alerts          "NOT NULL, default TRUE"
        boolean weekly_digest_enabled     "NOT NULL, default TRUE"
        boolean marketing_emails_enabled  "NOT NULL, default FALSE"
        timestamptz created_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz updated_at            "NOT NULL, default CURRENT_TIMESTAMP"
    }

    companies {
        uuid id PK
        varchar(200) company_name         "NOT NULL"
        text description                  "nullable"
        varchar(120) website              "nullable"
        varchar(120) industry             "nullable"
        varchar(40) size_range            "nullable, e.g. '1-10','11-50'"
        varchar(120) location             "nullable"
        varchar(2) country_code           "nullable, uppercase"
        varchar(120) logo_url             "nullable"
        varchar(30) phone                 "nullable"
        varchar(50) verification_status   "NOT NULL, default 'UNVERIFIED'"
        timestamptz created_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz updated_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz deleted_at            "nullable, soft delete"
    }

    company_employers {
        uuid company_id PK                "FK to companies(id)"
        uuid employer_user_id PK          "FK to employer_profiles(user_id)"
        varchar(40) role                  "NOT NULL, e.g. 'ADMIN','MEMBER'"
        timestamptz joined_at             "NOT NULL, default CURRENT_TIMESTAMP"
    }

    jobs {
        uuid id PK
        uuid company_id                   "FK to companies(id)"
        varchar(200) title                "NOT NULL"
        text description                  "NOT NULL"
        text requirements                 "nullable"
        text responsibilities             "nullable"
        varchar(40) employment_type       "NOT NULL, IN('FULL_TIME','PART_TIME','CONTRACT','INTERN','FREELANCE')"
        varchar(120) location             "nullable"
        varchar(2) country_code           "nullable, uppercase"
        boolean remote_allowed            "NOT NULL, default FALSE"
        varchar(40) salary_currency       "nullable, e.g. 'USD','EUR'"
        int salary_min                    "nullable"
        int salary_max                    "nullable"
        varchar(40) salary_period         "nullable, 'YEARLY','MONTHLY','HOURLY'"
        varchar(40) status                "NOT NULL, default 'DRAFT'"
        date expires_at                   "nullable, auto-close date"
        timestamptz created_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz updated_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz published_at          "nullable"
        timestamptz closed_at             "nullable"
    }

    job_skills {
        uuid job_id PK                    "FK to jobs(id)"
        uuid skill_id PK                  "FK to shared.skills(id) [cross-schema]"
        varchar(40) requirement_level     "NOT NULL, default 'PREFERRED'"
        timestamptz created_at            "NOT NULL, default CURRENT_TIMESTAMP"
    }

    job_managers {
        uuid job_id PK                    "FK to jobs(id)"
        uuid employer_user_id PK          "FK to employer_profiles(user_id)"
        timestamptz assigned_at           "NOT NULL, default CURRENT_TIMESTAMP"
    }

    employer_profiles ||--o| employer_profile_settings : "1:1"
    companies ||--o{ company_employers : "employs"
    companies ||--o{ jobs : "posts"
    employer_profiles ||--o{ company_employers : "works at"
    employer_profiles ||--o{ job_managers : "manages"
    jobs ||--o{ job_skills : "requires"
    jobs ||--o{ job_managers : "assigned to"
```

## Cross-Schema References

| Source Table | Column | Target | Notes |
|-------------|--------|--------|-------|
| `job_skills` | `skill_id` | `shared.skills(id)` | `ON DELETE RESTRICT` — cross-schema FK |
| `employer_profiles` | `user_id` | `auth.users(id)` | No DB FK — linked by application logic |

---

## Table Details

### employer_profiles

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `user_id` | `UUID` | `PK` | Matches `auth.users.id` |
| `company_name` | `VARCHAR(200)` | `NOT NULL`, `CHECK (LENGTH(BTRIM(company_name)) > 0)` | ⚠️ May move to `companies` table in future refactor |
| `recruiter_name` | `VARCHAR(150)` | `NOT NULL`, `CHECK (LENGTH(BTRIM(recruiter_name)) > 0)` | |
| `job_title` | `VARCHAR(160)` | | |
| `department` | `VARCHAR(120)` | | |
| `phone` | `VARCHAR(30)` | | |
| `location` | `VARCHAR(120)` | | |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `deleted_at` | `TIMESTAMPTZ` | | Soft-delete timestamp |

### employer_profile_settings

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `employer_user_id` | `UUID` | `PK`, `FK → employer_profiles(user_id) ON DELETE CASCADE` | 1:1 with profile |
| `profile_visibility` | `employer_profile_visibility` | `NOT NULL DEFAULT 'TEAM_ONLY'` | PostgreSQL ENUM: `PUBLIC`, `TEAM_ONLY`, `PRIVATE` |
| `discoverable` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | |
| `allow_direct_messages` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | |
| `candidate_interest_alerts` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | |
| `new_match_alerts` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | |
| `weekly_digest_enabled` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | |
| `marketing_emails_enabled` | `BOOLEAN` | `NOT NULL DEFAULT FALSE` | |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |

### companies

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `id` | `UUID` | `PK` | |
| `company_name` | `VARCHAR(200)` | `NOT NULL`, `CHECK (LENGTH(BTRIM(company_name)) > 0)` | |
| `description` | `TEXT` | | |
| `website` | `VARCHAR(120)` | | |
| `industry` | `VARCHAR(120)` | | |
| `size_range` | `VARCHAR(40)` | | e.g. `1-10`, `11-50`, `51-200`, `201-1000`, `1000+` |
| `location` | `VARCHAR(120)` | | |
| `country_code` | `VARCHAR(2)` | `CHECK (UPPER(country_code))` | ISO 3166-1 alpha-2 |
| `logo_url` | `VARCHAR(120)` | | |
| `phone` | `VARCHAR(30)` | | |
| `verification_status` | `VARCHAR(50)` | `NOT NULL DEFAULT 'UNVERIFIED'`, `CHECK IN ('UNVERIFIED', 'PENDING', 'VERIFIED', 'REJECTED')` | |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `deleted_at` | `TIMESTAMPTZ` | | Soft-delete timestamp |

### company_employers

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `company_id` | `UUID` | `PK`, `FK → companies(id) ON DELETE CASCADE` | |
| `employer_user_id` | `UUID` | `PK` | Matches `employer_profiles(user_id)` |
| `role` | `VARCHAR(40)` | `NOT NULL`, `CHECK IN ('ADMIN', 'MEMBER', 'VIEWER')` | |
| `joined_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |

### jobs

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `id` | `UUID` | `PK` | |
| `company_id` | `UUID` | `NOT NULL`, `FK → companies(id) ON DELETE CASCADE` | |
| `title` | `VARCHAR(200)` | `NOT NULL`, `CHECK (LENGTH(BTRIM(title)) > 0)` | |
| `description` | `TEXT` | `NOT NULL`, `CHECK (LENGTH(BTRIM(description)) > 0)` | |
| `requirements` | `TEXT` | | |
| `responsibilities` | `TEXT` | | |
| `employment_type` | `VARCHAR(40)` | `NOT NULL`, `CHECK IN ('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERN', 'FREELANCE')` | |
| `location` | `VARCHAR(120)` | | |
| `country_code` | `VARCHAR(2)` | `CHECK (UPPER(country_code))` | ISO 3166-1 alpha-2 |
| `remote_allowed` | `BOOLEAN` | `NOT NULL DEFAULT FALSE` | |
| `salary_currency` | `VARCHAR(40)` | | e.g. `USD`, `EUR`, `HUF` |
| `salary_min` | `INTEGER` | | |
| `salary_max` | `INTEGER` | `CHECK (max >= min)` | |
| `salary_period` | `VARCHAR(40)` | | `YEARLY`, `MONTHLY`, `HOURLY` |
| `status` | `VARCHAR(40)` | `NOT NULL DEFAULT 'DRAFT'`, `CHECK IN ('DRAFT', 'PUBLISHED', 'FILLED', 'CLOSED', 'ARCHIVED')` | |
| `expires_at` | `DATE` | | Auto-close date |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `published_at` | `TIMESTAMPTZ` | | |
| `closed_at` | `TIMESTAMPTZ` | | |

### job_skills

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `job_id` | `UUID` | `PK`, `FK → jobs(id) ON DELETE CASCADE` | |
| `skill_id` | `UUID` | `PK`, `FK → shared.skills(id) ON DELETE RESTRICT` | Cross-schema reference |
| `requirement_level` | `VARCHAR(40)` | `NOT NULL DEFAULT 'PREFERRED'`, `CHECK IN ('REQUIRED', 'PREFERRED', 'NICE_TO_HAVE')` | |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |

### job_managers

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `job_id` | `UUID` | `PK`, `FK → jobs(id) ON DELETE CASCADE` | |
| `employer_user_id` | `UUID` | `PK` | Matches `employer_profiles(user_id)` |
| `assigned_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
