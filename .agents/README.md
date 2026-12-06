# Agent Skills

This folder contains task-focused AI skills for HiringApp. Backend and frontend conventions live directly in their matching skills so agents can load the relevant operating guide without also opening service-local READMEs.

Each `SKILL.md` starts with YAML frontmatter containing `name` and `description`. Codex uses those fields to decide when to load the skill, so the description must include the concrete trigger contexts. UI-facing metadata lives in `agents/openai.yaml`.

## Skills

| Skill | Use When |
|------|----------|
| `backend` | Changing Kotlin/Spring services, persistence, APIs, internal clients, or backend tests |
| `frontend` | Changing SvelteKit routes, shared UI, API wrappers, auth/routing, or generated client usage |
| `devops` | Changing local setup, Docker, Terraform, environment variables, service wiring, or generated-client workflows |

## Maintenance

- Update a skill when a repeated implementation convention changes.
- Prefer exact paths and actionable rules over broad narrative.
- Keep product history in `docs/product/workHistory`, not in skills.
- Keep cross-cutting architecture in `docs/architecture`, not in skills.
- Keep frontmatter limited to `name` and `description`.
