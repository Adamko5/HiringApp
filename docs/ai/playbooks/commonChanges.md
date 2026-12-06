# Common Change Playbooks

Use these as checklists. They are intentionally short; inspect nearby code before editing.

## Add or Change a Backend Public Endpoint

1. Find the owning service in `docs/ai/RepoMap.md`.
2. Add request/response DTOs under `controller/request/...` and `controller/response/...`.
3. Add controller method; keep business logic out of controllers.
4. Add or update service method and persistence calls.
5. Add route rule in the service `*RouteSecurityPolicy`.
6. Add CSRF ignore for state-changing SPA endpoints if matching existing service pattern.
7. Add OpenAPI annotations consistent with nearby endpoints.
8. Run targeted backend check.
9. If contract changed, run `.\gradlew.bat generateWebClients`.
10. Update frontend wrapper under `apps/frontend/src/lib/api`.

## Add an Internal Cross-Service Endpoint

1. Add `/api/internal/<service>/...` controller method in the owning service.
2. Require an internal principal and add explicit route-policy rule.
3. Make the caller create an internal token from the current principal when user context matters.
4. Do not route internal endpoints through the gateway.
5. Return privacy-safe projections, not persistence models.
6. Update relevant flow doc if the endpoint changes a feature boundary.

## Add a Frontend Page

1. Add route under `apps/frontend/src/routes`.
2. Use page files for page composition and state.
3. Use handwritten wrappers from `src/lib/api`; avoid raw `fetch` in page components unless there is a clear reason.
4. Reuse shared primitives from `src/lib/ui/generic`.
5. Promote repeated role-specific UI to `src/lib/ui/<role>/...`.
6. Update route config/navigation only if the page needs access rules or nav visibility.
7. Run `pnpm.cmd check`.

## Add a Shared UI Component

1. Check `src/lib/ui/generic` for an existing primitive first.
2. Keep generic components visual/interaction-focused; avoid business rules.
3. Use semantic colors from `generic/theme.ts` and action helpers where relevant.
4. Support keyboard/focus behavior for interactive components.
5. Prefer slots/snippets and props that allow reuse without overfitting.
6. Replace at least one real consumer in the same pass.
7. Run `pnpm.cmd check`.

## Change Generated API Contracts

1. Change backend DTO/controller annotations.
2. Run from repo root:

```powershell
.\gradlew.bat generateWebClients
```

3. Do not hand-edit `apps/frontend/src/lib/api/generated`.
4. Keep app-specific normalization in handwritten wrappers.
5. Run `pnpm.cmd check`.

## Move a Completed TODO Section to Work History

1. Finish implementation and validation.
2. Create `docs/product/workHistory/NNN_featureName.md`.
3. Copy the completed TODO section or a concise completed version into that file.
4. Remove the completed section from `TODO.md`.
5. Leave only active or future planning sections in `TODO.md`.
