# Add standard AI agent setup and skills

Goal: upgrade the AI-facing repository setup without duplicating the existing docs. The repo already had `AI_Instructions.md` and `docs/ai`; this pass adds standard agent entry files and focused skills that route future AI sessions to the right conventions quickly.

## Decisions

1. Keep `AI_Instructions.md` as the repository-wide rules file.
2. Add `AGENTS.md` as the standard root entrypoint for agents that look for it.
3. Add `.agents/skills` for task-focused backend, frontend, and DevOps guidance.
4. Keep skills path-based and actionable instead of copying full architecture docs.
5. Put detailed backend and frontend conventions directly in the matching `.agents` skills.
6. Use Codex-compatible skill metadata: YAML frontmatter with `name` and `description`; keep UI metadata in `agents/openai.yaml`.

## Implemented

1. Created `AGENTS.md`.
   - Points agents to `AI_Instructions.md`, `docs/ai`, and `.agents/skills`.

2. Created `.agents/README.md`.
   - Explains the skill set and maintenance rules.

3. Created `.agents/skills/backend/SKILL.md`.
   - Captures backend read order, service shape, file structure, mapper rules, endpoint checklist, internal HTTP rules, gateway routing, and verification.
   - Adds explicit guidance for splitting god services into feature-local helpers.
   - Defines when `/util` is appropriate.

4. Created `.agents/skills/frontend/SKILL.md`.
   - Captures frontend read order, commands, visual direction, structure, placement rules, shared UI rules, route/API rules, and verification.
   - Lists the shared generic components that should be checked before adding new UI primitives.

5. Created `.agents/skills/devops/SKILL.md`.
   - Captures setup, Docker, Terraform, environment, and generated-client conventions.

6. Updated `AI_Instructions.md`, `README.md`, `docs/ai/README.md`, and `docs/ai/RepoMap.md`.
   - Added the new agent entrypoint and skill locations to the existing AI onboarding path.

7. Later folded the old backend and frontend READMEs into the matching `.agents` skills and removed those READMEs.
   - Backend service decomposition and utility placement conventions now live in `.agents/skills/backend/SKILL.md`.
   - Frontend structure, visual direction, shared UI, header, and footer conventions now live in `.agents/skills/frontend/SKILL.md`.

8. Added Codex-compatible skill metadata.
   - Each `SKILL.md` now has `name` and trigger-focused `description` frontmatter.
   - Each skill has an `agents/openai.yaml` file with UI-facing display metadata.

## Maintenance rule

When a repeated agent workflow or backend/frontend convention changes, update the smallest relevant `.agents/skills/*/SKILL.md` file.
