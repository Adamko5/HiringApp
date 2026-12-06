# candidate Schema

> **Owning service:** `candidate`
> **Database schema:** `candidate`
> **Flyway location:** `apps/backend/candidate/src/main/resources/db/migration/`

## Tables

- `candidate_profiles`
- `candidate_profile_settings`
- `candidate_previous_roles`
- `candidate_skills`
- `candidate_previous_role_skills`

## ER Diagram

```mermaid
erDiagram
    candidate_profiles {
        uuid user_id PK                   "same value as auth.users(id)"
        varchar(150) full_name            "NOT NULL, trimmed not blank"
        varchar(160) headline             "nullable"
        text summary                      "nullable"
        varchar(120) city                 "nullable"
        varchar(2) country_code           "nullable, uppercase"
        varchar(120) primary_role_title   "nullable"
        int years_of_experience           "nullable, 0..60"
        varchar(40) availability_status   "NOT NULL, IN('ACTIVELY_LOOKING','OPEN_TO_OFFERS','NOT_LOOKING')"
        timestamptz created_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz updated_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz deleted_at            "nullable, soft delete"
    }

    candidate_profile_settings {
        uuid candidate_user_id PK         "FK to candidate_profiles(user_id)"
        boolean is_anonymous              "NOT NULL, default FALSE"
        varchar(40) profile_visibility    "NOT NULL, IN('PUBLIC','LIMITED','PRIVATE')"
        boolean discoverable              "NOT NULL, default TRUE"
        boolean allow_direct_messages     "NOT NULL, default TRUE"
        boolean job_alerts_enabled        "NOT NULL, default TRUE"
        boolean weekly_summary_enabled    "NOT NULL, default TRUE"
        boolean marketing_emails_enabled  "NOT NULL, default FALSE"
        timestamptz created_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz updated_at            "NOT NULL, default CURRENT_TIMESTAMP"
    }

    candidate_previous_roles {
        uuid id PK
        uuid candidate_user_id            "FK to candidate_profiles(user_id)"
        varchar(150) company_name         "NOT NULL, trimmed not blank"
        varchar(120) job_title            "NOT NULL, trimmed not blank"
        varchar(40) employment_type       "NOT NULL, IN('FULL_TIME','PART_TIME','CONTRACT','INTERN','FREELANCE')"
        date start_date                   "NOT NULL"
        date end_date                     "nullable, >= start_date"
        text description                  "nullable"
        int sort_order                    "NOT NULL, default 0, >= 0"
        timestamptz created_at            "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz updated_at            "NOT NULL, default CURRENT_TIMESTAMP"
    }

    candidate_skills {
        uuid candidate_user_id PK         "FK to candidate_profiles(user_id)"
        uuid skill_id PK                  "FK to shared.skills(id) [cross-schema]"
        timestamptz created_at            "NOT NULL, default CURRENT_TIMESTAMP"
    }

    candidate_previous_role_skills {
        uuid previous_role_id PK          "FK to candidate_previous_roles(id)"
        uuid skill_id PK                  "FK to shared.skills(id) [cross-schema]"
        timestamptz created_at            "NOT NULL, default CURRENT_TIMESTAMP"
    }

    candidate_profiles ||--o| candidate_profile_settings : "1:1"
    candidate_profiles ||--o{ candidate_previous_roles : "has history of"
    candidate_profiles ||--o{ candidate_skills : "tagged with"
    candidate_previous_roles ||--o{ candidate_previous_role_skills : "used skills"
```

## Cross-Schema References

| Source Table | Column | Target | Notes |
|-------------|--------|--------|-------|
| `candidate_skills` | `skill_id` | `shared.skills(id)` | `ON DELETE RESTRICT` |
| `candidate_previous_role_skills` | `skill_id` | `shared.skills(id)` | `ON DELETE RESTRICT` |
| `candidate_profiles` | `user_id` | `auth.users(id)` | No DB FK — linked by application logic |

## Table Details

### candidate_profiles

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `user_id` | `UUID` | `PK` | Matches `auth.users.id` |
| `full_name` | `VARCHAR(150)` | `NOT NULL`, `CHECK (LENGTH(BTRIM(full_name)) > 0)` | |
| `headline` | `VARCHAR(160)` | | e.g. "Senior Frontend Engineer at Acme" |
| `summary` | `TEXT` | | Free-form professional summary |
| `city` | `VARCHAR(120)` | | |
| `country_code` | `VARCHAR(2)` | `CHECK (UPPER(country_code))` | ISO 3166-1 alpha-2 |
| `primary_role_title` | `VARCHAR(120)` | | Current or most recent role title |
| `years_of_experience` | `INTEGER` | `CHECK (0..60)` | |
| `availability_status` | `VARCHAR(40)` | `NOT NULL`, `CHECK IN ('ACTIVELY_LOOKING', 'OPEN_TO_OFFERS', 'NOT_LOOKING')` | |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `deleted_at` | `TIMESTAMPTZ` | | Soft-delete timestamp |

### candidate_profile_settings

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `candidate_user_id` | `UUID` | `PK`, `FK → candidate_profiles(user_id) ON DELETE CASCADE` | 1:1 with profile |
| `is_anonymous` | `BOOLEAN` | `NOT NULL DEFAULT FALSE` | Anonymous mode hides identity |
| `profile_visibility` | `VARCHAR(40)` | `NOT NULL`, `CHECK IN ('PUBLIC', 'LIMITED', 'PRIVATE')` | |
| `discoverable` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | Can be found in search |
| `allow_direct_messages` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | |
| `job_alerts_enabled` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | |
| `weekly_summary_enabled` | `BOOLEAN` | `NOT NULL DEFAULT TRUE` | |
| `marketing_emails_enabled` | `BOOLEAN` | `NOT NULL DEFAULT FALSE` | |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |

### candidate_previous_roles

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `id` | `UUID` | `PK` | |
| `candidate_user_id` | `UUID` | `FK → candidate_profiles(user_id) ON DELETE CASCADE` | |
| `company_name` | `VARCHAR(150)` | `NOT NULL`, `CHECK (LENGTH(BTRIM(company_name)) > 0)` | Stored as string — not a FK to companies |
| `job_title` | `VARCHAR(120)` | `NOT NULL`, `CHECK (LENGTH(BTRIM(job_title)) > 0)` | |
| `employment_type` | `VARCHAR(40)` | `NOT NULL`, `CHECK IN ('FULL_TIME', 'PART_TIME', 'CONTRACT', 'INTERN', 'FREELANCE')` | |
| `start_date` | `DATE` | `NOT NULL` | |
| `end_date` | `DATE` | `CHECK (end_date >= start_date)` | `NULL` = currently employed here |
| `description` | `TEXT` | | |
| `sort_order` | `INTEGER` | `NOT NULL DEFAULT 0`, `CHECK (>= 0)` | Display order |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |

### candidate_skills

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `candidate_user_id` | `UUID` | `PK`, `FK → candidate_profiles(user_id) ON DELETE CASCADE` | |
| `skill_id` | `UUID` | `PK`, `FK → shared.skills(id) ON DELETE RESTRICT` | Cross-schema reference |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |

### candidate_previous_role_skills

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `previous_role_id` | `UUID` | `PK`, `FK → candidate_previous_roles(id) ON DELETE CASCADE` | |
| `skill_id` | `UUID` | `PK`, `FK → shared.skills(id) ON DELETE RESTRICT` | Cross-schema reference |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
