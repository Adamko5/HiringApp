---
name: frontend
description: Frontend conventions for the HiringApp SvelteKit app. Use when changing code under apps/frontend, including routes, layouts, server loaders, handwritten API wrappers, generated client usage, auth/session helpers, route config, shared UI primitives, role-specific UI, styling, or frontend verification.
---

# Frontend Skill

Use this skill when changing the SvelteKit app under `apps/frontend`.

## Read First

1. `AI_Instructions.md`
2. `docs/ai/RepoMap.md`
3. Relevant API wrapper or route files before editing generated clients

## Frontend

SvelteKit frontend for HiringApp.

## Common Commands

For Linux:

```sh
pnpm install
pnpm dev
pnpm run generate:api
pnpm validate
```

For Windows:

```powershell
pnpm.cmd install
pnpm.cmd dev
pnpm.cmd run generate:api
pnpm.cmd validate
```

Better way to regenerate all OpenAPI clients from the repo root:

```powershell
.\gradlew.bat generateWebClients
```

## Visual Direction

The current frontend direction is:

- trustworthy and modern, not flashy
- bright and open, with white and near-white surfaces
- anchored by deep navy for identity and strong actions
- accented with sky blue for highlights, focus states, and active navigation

### Brand Palette

- `Deep navy` as the main brand color
- `Sky blue` as the accent color
- `White` and `soft blue-white` as the main surfaces
- `Cool blue-gray` neutrals for borders, muted text, and dividers

### Color Usage Rules

- Use deep navy for the logo mark, primary actions, key navigation, and strong contrast areas.
- Use sky blue as a supporting accent, not as the full-page dominant color.
- Keep main content surfaces bright so forms, cards, and profile content stay readable.
- Keep the product feeling professional first, with a slight modern tech feel second.

## Structure Map

| Path | Purpose |
|------|---------|
| `src/routes` | SvelteKit pages, layouts, server loaders, and server actions |
| `src/routes/(authenticated)` | Authenticated route group and route guard |
| `src/lib/api` | Handwritten API wrappers, runtime request helpers, and error normalization |
| `src/lib/api/generated` | Generated OpenAPI clients; never edit by hand |
| `src/lib/auth` | Frontend session, role, and auth helpers |
| `src/lib/config/routes.ts` | Route paths, access rules, and navigation helpers |
| `src/lib/ui/generic` | App-wide reusable controls and interaction primitives |
| `src/lib/ui/layout` | Shared layout primitives such as `Stack` and `AutoGrid` |
| `src/lib/ui/profile` | Shared, candidate, and employer profile UI |
| `src/lib/ui/employer` | Employer-specific reusable UI |
| `src/lib/ui/notifications` | Notification list, bell, store, and links |
| `src/lib/ui/theme/brand.ts` | Locked visual direction and palette reference |

## Placement Rules

- Global page chrome and outer app width belong in `src/routes/+layout.svelte`.
- Authenticated app chrome belongs in `src/routes/(authenticated)/+layout.svelte`.
- Pages own page content and page-local behavior only.
- Server loaders and redirects belong in `+page.server.ts` or `+layout.server.ts`.
- Generated clients stay in `src/lib/api/generated` and must never be edited.
- Handwritten API wrappers stay in `src/lib/api`.
- Session logic stays in `src/lib/auth`.
- Shared route logic stays in `src/lib/config/routes.ts`.
- Shared UI primitives stay in `src/lib/ui`.
- Shared layout primitives stay in `src/lib/ui/layout`.

## Implementation Rules

- Inspect nearby route/component/API-wrapper patterns before adding a new shape.
- Follow the existing Svelte 5 style; use `$state`, `$derived`, and `$props` where surrounding code does.
- Use links for navigation and buttons for actions.
- Use `ButtonLink` when navigation should look like a button.
- Keep business logic out of generic visual components.
- Keep candidate and employer behavior separate when they are likely to diverge.
- Promote repeated page patterns into role-specific UI folders or generic primitives.
- Preserve mobile behavior when changing desktop layouts.
- Route role checks through `src/lib/auth/roles.ts`; do not hardcode raw role strings in components.

## When Adding New Code

- Add a new route under `src/routes` only when it represents a real page.
- Add a new layout only when multiple child pages need shared structure.
- Add a new `lib/ui` component only when the pattern is reused or should become standard.
- Add a new handwritten API wrapper when generated output needs app-specific behavior.
- Do not place business logic directly into shared visual components.

## Theme Files

- `src/lib/ui/theme/brand.ts` stores the chosen brand direction and palette reference only.
- Global CSS variables still belong in `src/app.css`.
- Reusable UI components should consume semantic theme decisions, not hardcode random one-off colors.

## Shared UI Notes

- `Surface.svelte` should handle standard framed treatments through variants like default, subtle, and hero before pages reach for one-off card styling.
- `AppLogo.svelte` is the single source of truth for brand mark and wordmark styling.
- New generic components must reuse shared semantic settings such as `src/lib/ui/generic/theme.ts` and existing generic helpers before introducing one-off colors or variants.

## Generic Components

Check `src/lib/ui/generic` before creating a new primitive. Commonly reused pieces include:

- `Button.svelte`, `ButtonLink.svelte`, and `IconButton.svelte`
- `Dropdown.svelte` and `Select.svelte`
- `Dialog.svelte` and `ConfirmDialog.svelte`
- `Tooltip.svelte`
- `LoadingState.svelte`
- `RichTextarea.svelte` and rich-text helpers
- `toast`
- `action.ts` and `theme.ts`

Use shared semantic styling from `generic/theme.ts`, `action.ts`, and global CSS variables. Avoid page-local one-off button, dialog, select, tooltip, or toast implementations unless the interaction is truly unique.

## API Rules

- Use handwritten wrappers from `src/lib/api`.
- Do not import generated clients directly into page components when a wrapper should own normalization.
- Use `requestJson` from `src/lib/api/request.ts` for handwritten JSON calls that need `ProblemDetail` normalization.
- Use `createClientConfig` from `src/lib/api/runtime.ts` when configuring generated clients.
- Normalize displayed errors through `src/lib/api/problem.ts` helpers instead of ad hoc message parsing.
- After backend API contract changes, regenerate clients from the repo root with `.\gradlew.bat generateWebClients`.

## Verification

After meaningful frontend changes:

```powershell
cd apps/frontend
pnpm.cmd check
```
