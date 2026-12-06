rfe# DB Model Analysis — Refine Before Moving Forward

> **Goal:** Think hard about the relational models before we invest in more
> features. Fixing models later is expensive. Getting them right now is cheap.

---

## Diagram Format: Mermaid ER Diagrams

All database schema documentation uses **Mermaid.js ER diagrams** stored in
`docs/architecture/schemas/`.

### Why Mermaid?

| Requirement | Mermaid |
|-------------|---------|
| **Editable in any text editor** | ✅ Pure text, just markdown |
| **Renders automatically on GitHub** | ✅ Native GitHub markdown support |
| **Diff-able in pull requests** | ✅ Text changes = clear diffs |
| **No external tools to install** | ✅ No binary files, no plugins |
| **Expressive for relational models** | ✅ Native ER diagram syntax |
| **Can be embedded in docs** | ✅ Fenced code blocks in .md files |

### Example Syntax

````markdown
```mermaid
erDiagram
    companies ||--o{ jobs : "has"
    jobs ||--o{ applications : "receives"
```
````

### Schema File Layout

```
docs/architecture/schemas/
├── auth.md         — auth schema (roles, users, user_roles)
├── shared.md       — shared schema (skills, …)
├── candidate.md    — candidate schema (profiles, settings, roles, skills, …)
├── employer.md     — employer schema (profiles, settings, companies, jobs, …)
└── matching.md     — matching schema (applications, saved items, messaging, …)
```

Each file documents **one database schema** owned by **one backend service**.
Every table in that schema is represented as a Mermaid ER entity with columns,
types, constraints, and relationships to other tables in the same or foreign
schemas.

### Workflow for Model Changes

1. Edit the Mermaid diagram(s) in the `.md` file inside `docs/architecture/schemas/`
2. Write the Flyway migration SQL
3. Update the backend JPA entities
4. Commit everything together — diagram + code change in the same PR
5. Reviewers can see the diagram rendering on GitHub

### Cross-Schema References

When a table references a table in another service's schema (e.g.,
`candidate_skills.skill_id → shared.skills(id)`), the relationship is
documented in the **owning service's** file with a clear notation like
`FK → shared.skills(id)`.
