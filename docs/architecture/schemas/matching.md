# matching Schema

> **Owning service:** `matching`
> **Database schema:** `matching`
> **Flyway location:** `apps/backend/matching/src/main/resources/db/migration/`

## Tables

| Table | Purpose |
|-------|---------|
| `saved_candidates` | Employer job-specific candidate shortlist |

## ER Diagram

```mermaid
erDiagram
    saved_candidates {
        uuid employer_user_id PK
        uuid job_id PK
        uuid candidate_user_id PK
        timestamptz created_at
    }
```

## Table Details

### `saved_candidates`

Stores the first-slice employer shortlist workflow: "this employer saved this candidate for this job".

| Column | Type | Nullable | Notes |
|--------|------|----------|-------|
| `employer_user_id` | `UUID` | No | Auth/employer user ID for the employer who saved the candidate |
| `job_id` | `UUID` | No | Employer-service job ID; saved state is intentionally job-scoped |
| `candidate_user_id` | `UUID` | No | Candidate-service profile/user ID |
| `created_at` | `TIMESTAMPTZ` | No | Defaults to `now()` |

Primary key:
- `(employer_user_id, job_id, candidate_user_id)`

Indexes:
- `idx_saved_candidates_employer_job` on `(employer_user_id, job_id, created_at DESC)`
- `idx_saved_candidates_candidate` on `(candidate_user_id)`

Saved candidates are validated against current employer access, selected job context, and candidate discoverability at write/read time. If a candidate later becomes private or non-discoverable, saved-only results should hide the stale saved entry instead of leaking candidate details.

---

## Future Tables (Proposed Landing Zones)

| Table | Purpose | Notes |
|-------|---------|-------|
| `applications` | Candidate applies to a job | Core product feature; joins `candidate` and `employer` domains |
| `application_status_history` | Status timeline per application | Applied to under review to interviewing to offer to hired/rejected |
| `application_notes` | Employer's private notes on an application | Internal only |
| `saved_jobs` | Candidate bookmarks a job | Candidate-to-job bookmark workflow |
| `conversations` | Thread between candidate and employer | |
| `conversation_participants` | Who is in a conversation | |
| `messages` | Individual messages | |

### Cross-Schema References

| Source Table | Column | Target |
|-------------|--------|--------|
| `saved_candidates` | `employer_user_id` | `employer.employer_profiles(user_id)` |
| `saved_candidates` | `job_id` | `employer.jobs(id)` |
| `saved_candidates` | `candidate_user_id` | `candidate.candidate_profiles(user_id)` |
| `applications` | `candidate_user_id` | `candidate.candidate_profiles(user_id)` |
| `applications` | `job_id` | `employer.jobs(id)` |
| `saved_jobs` | `candidate_user_id` | `candidate.candidate_profiles(user_id)` |
| `saved_jobs` | `job_id` | `employer.jobs(id)` |
| `conversations` | `job_id` | `employer.jobs(id)` |
