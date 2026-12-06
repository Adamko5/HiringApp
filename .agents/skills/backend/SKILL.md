---
name: backend
description: Backend conventions for HiringApp Kotlin/Spring services. Use when changing code under apps/backend, including service structure, controllers, DTOs, persistence models or repositories, Mappie mappers, route security policies, internal HTTP clients/endpoints, feature-local utilities, gateway API routing, backend verification, or refactoring large service implementations.
---

# Backend Skill

Use this skill when changing Kotlin/Spring backend services under `apps/backend`.

## Read First

1. `AI_Instructions.md`
2. `docs/ai/RepoMap.md`
3. A relevant flow doc under `docs/ai/flows/` if the change crosses services

## Backend

Gradle multi-project backend.

Modules:

- `gateway`
- `auth`
- `candidate`
- `employer`
- `matching`
- `notification`
- `storage`
- `shared`

Architecture for business services (`auth`, `candidate`, `employer`, `matching`, `notification`, `storage`):

- Use `controller -> service -> persistence`
- Package names must mirror directory names exactly
- Prefer feature sub-packages once a domain grows beyond a single file

## File Structure

- Use `/controller` for HTTP entrypoints
- Use `/service` directory for services
- Use `/service/impl` directory for service implementations
- Use feature-local `/util` directories only under the package that consumes the utility
- Use `/persistence/model` directory for persistence models
- Use `/persistence/repository` directory for repositories
- Use `/mapper` directory for mappers
- Use `/config` directory for Spring configuration files
- Use `/security` directory for security-specific code
- Use `/exception` directory for service-specific exceptions and exception handlers
- Use `/controller/request` for request models and `/controller/response` for response models
- Use `/controller/request/shared` and `/controller/response/shared` only for DTOs reused inside the same service
- Shared cross-service concerns belong in `shared`

Every feature with multiple files should contain its own sub-folder.

## Placement Rules

| Code | Preferred location |
|------|--------------------|
| Public HTTP endpoint | `controller/<feature>` |
| Request/response DTO | `controller/request/<feature>` or `controller/response/<feature>` |
| Service interface, command, result model | `service/<feature>` |
| Spring service implementation | `service/impl/<feature>` |
| Feature validation or policy | `service/<feature>` with a business name such as `ReviewValidation.kt` |
| Feature-local utility | `<owning-package>/util`, for example `service/candidate/util/CandidateServiceUtil.kt` |
| Structural object mapping | `mapper/<feature>` |
| Persistence model | `persistence/model/<feature>` |
| Repository | `persistence/repository/<feature>` |
| Cross-service reusable backend concern | `shared` |

## Service Decomposition And Utilities

Large service implementations should be split by owned domain behavior instead of accumulating unrelated private methods.

Prefer feature-local helpers when they represent business behavior:

- `service/review/ReviewValidation.kt`
- `service/review/ReviewActivityWriter.kt`
- `service/job/...`
- `service/profile/...`
- `service/candidate/util/CandidateServiceUtil.kt` for utility code consumed by `service/candidate`

Use `util` sparingly for small, stateless helpers. Put the `util` directory under the package that uses it, not at the service root as a dumping ground. Do not put access rules, persistence orchestration, HTTP calls, or product workflows in `util`.

Good extraction targets:

- validation or policy classes
- activity writers and read-model assemblers
- downstream internal clients
- command and result models
- Mappie-backed structural mappers

Extraction should make ownership clearer. Prefer a business name such as `ReviewValidation` or `ReviewActivityWriter`; use a `*Util` name only when the code is truly generic to the owning package and a clearer domain name does not exist.

## Logic

- Controllers handle HTTP concerns only: request validation, auth/principal access, logging, and calling services
- Controllers DO NOT contain business logic
- Services contain business logic and orchestrate repositories
- Repositories load and save database objects (`Dbo` / persistence models) only
- Controllers return DTOs
- Mapping between persistence models, service models, request DTOs, and response DTOs belongs in `/mapper` classes, not controllers

## Mapper Rules

- Mappie is the required backend mapper helper library for structural mapper code
- Every backend mapper that performs direct object-to-object conversion should use Mappie, normally `ObjectMappie<From, To>`
- Keep mapper classes as Spring components when they are injected by controllers or services
- Keep business rules, access decisions, privacy filtering, scoring, default selection, and other domain logic in normal Kotlin service/domain code; use Mappie only for the structural conversion pieces around that logic
- If a service adds Mappie-backed mappers, the service must apply `libs.plugins.mappie` and depend on `libs.mappie.api`
- Mappie and Kotlin versions are owned by `gradle/libs.versions.toml`

Typical package shape:

- `controller`
- `service`
- `persistence/model`
- `persistence/repository`
- `config`
- `security`
- `exception`

Notes:

- `gateway` is an edge/routing service and may not follow the same internal package structure as the business services

## Cross-Service Internal HTTP Communication

Services communicate with each other through internal HTTP endpoints. These are not exposed through the gateway.

### Internal Endpoint Conventions

- URL pattern: `/api/internal/<service>/<resource>`
- Authentication: every internal request carries a short-lived HMAC-signed `X-HiringApp-Internal-Token` header. See `InternalTokenService` in `shared`.
- Gateway does not route `/api/internal/**`. These endpoints are only reachable from other backend services, never from the browser.
- Response format: internal endpoints use the same `ProblemDetail` JSON errors as public endpoints.

### Internal Endpoint Security

Internal endpoints rely on the `InternalJwtAuthenticationFilter` installed by the service's `SecurityConfig`. This filter validates the `X-HiringApp-Internal-Token` header and populates the Spring Security context.

Current services also list internal endpoints in their `*RouteSecurityPolicy` files with explicit authenticated or role-based rules. That route-policy entry is defense in depth and documents which principal roles an internal endpoint accepts; it is not a gateway exposure rule.

### How To Add An Internal Endpoint

Example: candidate service adding a profile-provisioning endpoint.

1. Controller: create `CandidateInternalController` in the service's controller package.

```kotlin
@RestController
@RequestMapping("/api/internal/candidate")
class CandidateInternalController(...) { ... }
```

2. Route security: add an explicit rule in the service's `*RouteSecurityPolicy` for the internal endpoint. Use `Authenticated` when any valid internal principal may call it, or `HasAnyRole(...)` when the downstream service must know the real caller role.
3. Auth service client: Auth creates a Spring `RestClient` bean or a dedicated client class that:
   - POSTs to the target service
   - Attaches a freshly signed internal token via `InternalTokenService.createToken()`
   - Uses `RestClient`

`RestClient` is part of `spring-web`, which is already on the classpath of every service through `libs.bundles.service.core`. No additional Gradle dependency is needed.

### Internal Endpoint Conventions Summary

| Aspect | Convention |
|--------|-----------|
| URL prefix | `/api/internal/<service>/` |
| Auth header | `X-HiringApp-Internal-Token: <signed-token>` |
| Gateway routing | Not routed; blocked by design |
| Auth in `*RouteSecurityPolicy` | Explicit authenticated or role-based route rule, backed by the internal token filter |
| Error format | `ProblemDetail` (same as public REST API) |
| Http method for creation | `POST` |
| Success response for creation | `204 No Content` |
| Conflict response (already exists) | `409 Conflict` with `ProblemDetail` |

## Public Gateway Routing

Gateway routes these public API prefixes to backend services:

| Public prefix | Service |
|---------------|---------|
| `/api/auth/**` | `auth` |
| `/api/candidate/**` | `candidate` |
| `/api/employer/**` | `employer` |
| `/api/matching/**` | `matching` |
| `/api/notifications/**` | `notification` |
| `/api/storage/**` | `storage` |

## Endpoint Checklist

1. Identify the owning service from `docs/ai/RepoMap.md`.
2. Add or update DTOs under `controller/request` and `controller/response`.
3. Keep controllers limited to HTTP concerns, auth/principal access, validation, logging, and service calls.
4. Put business rules in services or focused domain helpers.
5. Add route rules in the service `*RouteSecurityPolicy`.
6. Add CSRF ignore for state-changing SPA endpoints when matching the service pattern.
7. Add OpenAPI annotations consistent with nearby endpoints.
8. If the API contract changes, run `.\gradlew.bat generateWebClients`.

## Verification

Prefer targeted Gradle checks for touched modules:

```powershell
.\gradlew.bat :matching:check
```

Regenerate web clients only after contract changes:

```powershell
.\gradlew.bat generateWebClients
```
