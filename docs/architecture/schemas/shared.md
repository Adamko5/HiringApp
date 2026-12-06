# shared Schema

> **Owning service:** `candidate` (shared catalog data)
> **Database schema:** `shared`
> **Flyway location:** `apps/backend/candidate/src/main/resources/db/migration/`

## Tables

- `skills`

## ER Diagram

```mermaid
erDiagram
    skills {
        uuid id PK
        varchar(120) name              "NOT NULL, UNIQUE, trimmed not blank"
        timestamptz created_at         "NOT NULL, default CURRENT_TIMESTAMP"
    }
```

## Table Details

### skills

| Column | Type | Constraints | Notes |
|--------|------|-------------|-------|
| `id` | `UUID` | `PK` | |
| `name` | `VARCHAR(120)` | `NOT NULL`, `UNIQUE`, `CHECK (LENGTH(BTRIM(name)) > 0)` | e.g. `JavaScript`, `Python`, `Project Management` |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | |
