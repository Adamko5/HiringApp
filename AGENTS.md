# Agent Entry Point

This repository keeps its durable AI guidance in two layers:

1. `AI_Instructions.md` for repository-wide rules and non-negotiables.
2. `.agents/skills/*/SKILL.md` for task-focused skills that an AI agent can load only when relevant.

Start with:

- `AI_Instructions.md`
- `docs/ai/README.md`
- `docs/ai/RepoMap.md`

Then load the smallest relevant skill:

- `.agents/skills/backend/SKILL.md`
- `.agents/skills/frontend/SKILL.md`
- `.agents/skills/devops/SKILL.md`

Keep future agent instructions compact and path-based. Do not copy full architecture docs into this file.
