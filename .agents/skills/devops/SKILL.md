---
name: devops
description: DevOps and setup conventions for HiringApp. Use when changing local setup, Docker, Terraform, environment variables, service ports, backend/frontend configuration wiring, Gradle dependency or generation workflows, OpenAPI client generation, or infrastructure documentation.
---

# DevOps Skill

Use this skill when changing setup, local infrastructure, environment variables, Docker, Terraform, service ports, or generated-client workflows.

## Read First

1. `AI_Instructions.md`
2. `docs/setup/Setup.md`
3. `docs/ai/RepoMap.md`
4. `infra/docker/README.md` or `infra/terraform/README.md` when touching those areas

## Main Paths

- `docs/setup/Setup.md` for local setup
- `infra/docker` for containerized local infrastructure
- `infra/terraform` for cloud/provider infrastructure experiments
- `apps/backend/*/src/main/resources` for backend service configuration
- `apps/frontend` for frontend package scripts and generated-client integration
- `.openapi` for generated OpenAPI specs
- `gradle/libs.versions.toml` and Gradle build files for dependency ownership

## Rules

- When updating `env.example`, also update `.env`.
- Do not commit secrets or real provider tokens.
- Keep service URLs, ports, and environment variable names consistent across docs, Docker, backend config, and frontend config.
- Prefer Gradle-owned generated-client commands from the repo root.
- If a setup change affects AI navigation, update the smallest relevant doc under `docs/ai` or `.agents`.

## Generated Clients

The preferred command is:

```powershell
.\gradlew.bat generateWebClients
```

Do not hand-edit `apps/frontend/src/lib/api/generated`.

## Verification

Use the narrowest check that proves the changed area:

- backend module checks for backend config
- `pnpm.cmd check` in `apps/frontend` for frontend config
- Docker compose startup for container wiring
- Terraform validate/plan only when provider credentials and state expectations are clear
