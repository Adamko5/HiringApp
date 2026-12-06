# auth Schema

> **Owning service:** `auth`
> **Database schema:** `auth`
> **Flyway location:** `apps/backend/auth/src/main/resources/db/migration/`

## Tables

- `roles`
- `users`
- `user_roles`

## ER Diagram

```mermaid
erDiagram
    roles {
        varchar(50) code PK           "e.g. 'CANDIDATE', 'EMPLOYER', 'ADMINISTRATOR'"
        varchar(100) display_name     "NOT NULL"
        varchar(255) description      "nullable"
        timestamptz created_at        "NOT NULL, default CURRENT_TIMESTAMP"
    }

    users {
        uuid id PK
        varchar(320) email            "NOT NULL, UNIQUE, lowercase"
        varchar(150) display_name     "NOT NULL"
        varchar(255) password_hash    "NOT NULL"
        varchar(20) status            "NOT NULL, IN('ACTIVE','DISABLED')"
        timestamptz created_at        "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz updated_at        "NOT NULL, default CURRENT_TIMESTAMP"
        timestamptz last_login_at     "nullable"
    }

    user_roles {
        uuid user_id PK               "FK reference to users(id)"
        varchar(50) role_code PK      "FK reference to roles(code)"
        timestamptz granted_at        "NOT NULL, default CURRENT_TIMESTAMP"
    }

    roles ||--o{ user_roles : "assigned to"
    users ||--o{ user_roles : "has"
```

## Table Details

### roles

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `code` | `VARCHAR(50)` | `PK` | e.g. `CANDIDATE`, `EMPLOYER`, `ADMINISTRATOR` |
| `display_name` | `VARCHAR(100)` | `NOT NULL` | Human-readable label |
| `description` | `VARCHAR(255)` | | |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |

### users

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `id` | `UUID` | `PK` | |
| `email` | `VARCHAR(320)` | `NOT NULL`, `UNIQUE`, `CHECK (LOWER(email))` | Always stored lowercase |
| `display_name` | `VARCHAR(150)` | `NOT NULL` | |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` | BCrypt hash |
| `status` | `VARCHAR(20)` | `NOT NULL`, `CHECK IN ('ACTIVE', 'DISABLED')` | Account state |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
| `last_login_at` | `TIMESTAMPTZ` | | `NULL` until first login |

### user_roles

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `user_id` | `UUID` | `PK`, `FK → users(id) ON DELETE CASCADE` | |
| `role_code` | `VARCHAR(50)` | `PK`, `FK → roles(code) ON DELETE RESTRICT` | |
| `granted_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
