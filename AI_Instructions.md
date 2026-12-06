# AI Instructions

These rules are for AI coding agents working in this repository.

Before doing broad exploration, read:

- `docs/ai/README.md`
- `docs/ai/RepoMap.md`
- the relevant flow/playbook under `docs/ai/`
- the relevant `.agents/skills/*/SKILL.md` file when your agent supports skill-style loading

The AI docs are the fast orientation layer. Backend and frontend conventions live in `.agents/skills`; detailed architecture and schemas remain under `docs/architecture`.

The goal is not just "working code". The goal is:

- minimal diffs
- clean architecture
- reusable structure
- consistent UI and naming
- no hand-edited generated code

## Core Rules

1. Follow the existing architecture before introducing new patterns.
2. Prefer a minimal diff that still leaves the codebase cleaner than before.
3. Do not add "slop comments". Add comments only when they explain something non-obvious.
4. When changing folder structure or architectural conventions, update the relevant documentation in the same pass.
5. When updating `env.example`, also update `.env`.
6. Reuse existing helpers, primitives, and models before adding new ones.
7. Do not silently duplicate logic that already has a clear home.

## Repository-Specific Non-Negotiables

### Generated code

- Never edit generated OpenAPI clients by hand.
- Frontend generated clients live in:
  - `apps/frontend/src/lib/api/generated`
- If an API contract changes, regenerate clients instead of patching generated output manually.
- Preferred regeneration command from repo root:

```sh
./gradlew generateWebClients
```

### Frontend styling and theme

- Respect the existing visual direction:
  - bright surfaces
  - deep navy as the main strong brand color
  - sky blue as a supporting accent
- Reusable components must consume shared semantic theme/config instead of inventing one-off colors.
- New generic UI components must reuse:
  - `src/lib/ui/generic/theme.ts`
  - existing generic helpers such as `action.ts`
- Prefer existing primitives before building page-specific wrappers:
  - `Surface.svelte`
  - `Stack.svelte`
  - `AutoGrid.svelte`
  - `Button.svelte`
  - `ButtonLink.svelte`
  - `Dropdown.svelte`
  - ...

### Frontend semantics

- Keep semantics honest:
  - use links for navigation
  - use buttons for actions
- If something should look like a button but navigate, prefer `ButtonLink` over custom-styled anchors.
- If something is a repeated interactive pattern, promote it into `ui/generic` instead of leaving it page-local.
- Before adding a new generic control, check the existing generic component family and extend it when the behavior belongs there.

### Frontend auth and routing

- Session and auth state are request-level concerns. Follow the existing flow:
  - request session resolution in `hooks.server.ts`
  - auth route protection in `routes/(authenticated)/+layout.server.ts`
  - route access rules in `src/lib/config/routes.ts`
- Do not hardcode raw role strings in random components.
- Role checks must go through `src/lib/auth/roles.ts`.
- If a route or action depends on candidate vs employer behavior, prefer shared role helpers and shared route config.

### Frontend component structure

- When candidate and employer behavior may diverge later, keep role-specific implementations separate and introduce shared building blocks underneath them.
- Good examples:
  - shared base component + candidate/employer wrappers
  - shared profile layout + role-specific profile models
- Avoid giant page files when a shared component or shared config object would make the structure clearer.

### Frontend Svelte rules

- Follow the existing Svelte 5 style in the repo.
- Prefer `$state`, `$derived`, and `$props` consistently where the surrounding code already does.
- Keep business logic out of shared visual components when possible.
- If a shared config file is imported by multiple subtree files, avoid circular imports by splitting shared types or helpers into a neutral module.

## Verification Rules

### Frontend

- After meaningful frontend changes, run:

```ps1
pnpm.cmd check
```

- Run it in:

```text
apps/frontend
```

- Do not add frontend tests by default unless the user explicitly asks for them or there is already a very clear existing test pattern to extend.

### Backend

- After backend changes, prefer targeted verification for the touched module instead of broad blind commands.
- Example:
  - run the affected module tests
  - regenerate clients if API contracts changed

## Documentation Rules

- If a change affects project structure, update the nearest relevant README or structure doc.
- Good candidates include:
  - `docs/ai/RepoMap.md`
  - `docs/ai/flows/`
  - `docs/ai/playbooks/`
  - `.agents/skills/frontend/SKILL.md`
  - `.agents/skills/backend/SKILL.md`
  - `docs/architecture/ProjectStructure.md`
- Do not leave architecture changes undocumented if the structure is part of the decision.
- Keep AI-facing docs compact. Prefer maps, ownership rules, and exact file paths over long narrative.
- Keep `.agents` skills task-focused. They should route agents to the right conventions, not duplicate detailed docs.

## Practical Heuristics For This Repo

- Prefer extending an existing component family over creating a parallel one.
- Prefer role-specific config objects over duplicated candidate/employer page markup when the structure is mostly the same.
- Keep placeholder UI realistic. Even placeholder content should look ready to hold real product data.
- Preserve mobile behavior when changing desktop layouts.
- For reusable UI interactions, solve the problem in the shared component instead of patching each consumer.
- If a design issue appears in multiple places, fix the primitive, not each page.
