# Internationalization

Goal: add a small, maintainable frontend internationalization foundation without bringing in a framework or changing routes.

## Decisions

1. Keep i18n zero-dependency for now.
2. Use flat JSON catalogs in `apps/frontend/messages`.
3. Use a `lang` cookie for language preference.
4. Detect an initial language from `Accept-Language` when no cookie exists.
5. Keep URLs clean. No locale segment is added to routes.
6. Treat English as the source catalog and merge it under every selected language so missing translated keys fall back safely.
7. Keep backend errors and email templates English-only until there is a real backend/email localization requirement.

## Implemented

1. Added frontend i18n infrastructure:
   - `apps/frontend/src/lib/i18n/languages.ts`
   - `apps/frontend/src/lib/i18n/messages.ts`
   - `apps/frontend/src/lib/i18n/catalog.server.ts`
   - `apps/frontend/src/lib/i18n/LanguageSwitcher.svelte`

2. Added message catalogs:
   - `apps/frontend/messages/en.json`
   - `apps/frontend/messages/sk.json`

3. Wired the catalog through SvelteKit:
   - `hooks.server.ts` detects language and loads the merged catalog.
   - `+layout.server.ts` passes `lang` and `catalog` through page data.
   - `+layout.svelte` initializes translations for SSR and client rendering.

4. Added `$i18n` and `$messages` aliases in `apps/frontend/svelte.config.js`.

5. Added the language switcher to authenticated and unauthenticated headers.

6. Migrated the high-traffic candidate/employer surfaces touched by the employer dashboard work:
   - header navigation
   - candidate workspace landing
   - employer dashboard
   - employer candidate search
   - employer candidate detail
   - reusable employer candidate actions

## Review Fixes

1. Fixed SSR initialization so translated routes do not render raw keys before hydration.
2. Improved `Accept-Language` parsing to respect quality values and regional tags such as `sk-SK`.
3. Merged the selected catalog over English fallback on the server.
4. Added simple count-based plural key support with the `{key}_plural` convention.
5. Fixed duplicated years text in candidate search/detail.
6. Localized enum-like labels for candidate availability, job status, and employment type in the migrated surfaces.
7. Made the language switcher focus handling less brittle and set a path-wide language cookie.

## Current Boundary

This is the app's i18n foundation, not a claim that every historical public/auth/profile/job-creation string is already migrated. Future work should migrate remaining screens opportunistically as those areas are touched, and backend/email i18n should only be added when those messages become user-facing product requirements.

## Validation

1. `pnpm.cmd check`
