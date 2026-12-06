# AI Onboarding

This folder is the fast path for AI coding agents. Keep it short, practical, and linked to deeper docs instead of copying everything.

## Read Order

1. `AI_Instructions.md` at the repo root for non-negotiable rules.
2. `AGENTS.md` for the agent setup entrypoint.
3. `docs/ai/RepoMap.md` for the codebase map.
4. The relevant skill in `.agents/skills/` when your agent supports skill-style loading.
5. The relevant flow doc in `docs/ai/flows/` when touching a feature.
6. The relevant playbook in `docs/ai/playbooks/` when adding or changing code.
7. Only then open detailed architecture docs, schema docs, or source files.

## High-Signal Docs

| Need | Read |
|------|------|
| Repository orientation | `docs/ai/RepoMap.md` |
| Job lifecycle and employer job tracking | `docs/ai/flows/jobTracking.md` |
| Common implementation steps | `docs/ai/playbooks/commonChanges.md` |
| Task-focused agent skills | `.agents/skills` |
| Backend structure rules | `.agents/skills/backend/SKILL.md` |
| Frontend structure rules | `.agents/skills/frontend/SKILL.md` |
| Database schemas | `docs/architecture/schemas/` |
| Completed feature history | `docs/product/workHistory/` |

## Maintenance Rule

When a change alters a core route, service boundary, persistence owner, generated-client flow, or feature lifecycle, update the smallest relevant AI doc in the same pass.

Do not turn these docs into transcripts. Prefer compact maps, ownership rules, and exact file paths.
