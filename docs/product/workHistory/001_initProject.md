# TODO

## 1. Repository foundation

1. Lock backend package naming conventions `[done]`
2. Add a repo-level `.editorconfig` `[done]`
3. Scaffold bootable baselines for `candidate`, `employer`, `matching`, and `gateway` `[done]`
4. Add request IDs and structured request logging to the backend skeleton `[done]`
5. Add a backend Dockerfile that can package individual services `[todo]`

## 2. Auth and Login

1. Decide the first auth API `[done]`
   1. `POST /api/auth/login` `[done]`
   2. `GET /api/auth/me` `[done]`
   3. `POST /api/auth/logout` `[done]`
2. Decide the first auth transport `[done]`
   1. Use an `HttpOnly` session cookie for the first slice `[done]`
3. Implement the auth service first `[done]`
   1. Make `auth` a real Spring Boot app `[done]`
   2. Add Flyway `[done]`
   3. Create `users`, `roles`, and `user_roles` `[done]`
   4. Seed roles and demo users, including `ADMINISTRATOR` and a demo admin account `[done]`
   5. Implement `login` and `me` `[done]`
      1. Define runtime auth types and authenticated principal `[done]`
      2. Add auth persistence models and repositories `[done]`
      3. Load user credentials and roles from the database `[done]`
      4. Verify password and reject invalid or disabled accounts `[done]`
      5. Create the session-based login flow `[done]`
      6. Return the authenticated user from `/api/auth/me` `[done]`
      7. Add focused tests for login, me, and logout behavior `[done]`
   6. Add OpenAPI for `auth` `[done]`
   7. Make a way for the frontend to generate web clients from the generated OpenAPI `[done]`
   8. Generate the frontend auth client from the `auth` spec `[done]`
   9. Add frontend API/session infrastructure `[done]`
   10. Wire the frontend login flow to the generated auth client `[done]`
   11. Create reusable API annotations for common success and error responses `[done]`
4. Then implement the gateway auth slice `[done]`
   1. Route `/api/auth/**` to `auth` `[done]`
   2. Add CORS for the frontend origin `[done]`
   3. Propagate request IDs through routed gateway calls `[done]`
   4. Leave candidate and employer APIs alone for now `[done]`
   5. Test everything above!! `[done]`

## 3. Frontend structure, basic setup

1. Define the design system direction of the frontend `[done]`
   1. Visual direction and overall tone `[done]`
   2. Basic layout rules for public pages and authenticated app pages `[done]`
   3. Base UI patterns to keep pages uniform `[done]`
2. Add a conventions section to the frontend's README. `[done]`
   1. Conventions section `[done]`
   2. Add the first supporting sections needed for structure and current patterns `[done]`
3. Header `[done]`
   1. Prepare the authenticated header file structure up front with the target folders and empty files under `header/authenticated/candidate` and `header/authenticated/employer` `[done]`
   2. Split header rendering so `src/lib/ui/header/Header.svelte` only routes to the correct header variant `[done]`
   3. Switch header selection to depend on authentication state only, not pathname `[done]`
   4. Add an unauthenticated header subtree with public navigation and sign-in action `[done]`
   5. Add an authenticated header subtree with `Home`, `Logout`, and role-specific profile actions `[done]`
   6. Add frontend role types and role-check utilities so components stop calling `roles.includes('EMPLOYER')` directly `[done]`
   7. Rework the authenticated profile action to show the avatar plus the current username/email beneath it `[done]`
   8. Add or regenerate frontend auth logout support so the authenticated header can perform a real logout `[done]`
      1. Add backend support `[done]`
      2. Regenerate client `[done]`
      3. Use it in the frontend `[done]`
      4. Implement the frontend logout design itself `[done]`
4. Footer `[todo]`
5. Refine shared UI primitives after the header and footer exist `[todo]`

## 4. Profiles

1. Candidate backend profile ownership and contract `[done]`
   1. Decide the ownership boundary between `auth` and `candidate` `[done]`
      1. `auth` remains the source of truth for `email`, `display_name`, `password`, `roles`, and account status `[done]`
      2. `candidate` owns candidate-only profile and settings data, linked by the authenticated `userId` from the session principal `[done]`
   2. Define the first candidate profile fields we want to support for the real profile screen `[done]`
      1. Identity and public profile fields `[done]`
      2. Discoverability and privacy settings, including anonymous candidate mode `[done]`
      3. Preferences and alerts `[done]`
      4. Shared skills and candidate skill links `[done]`
      5. Previous-role history with per-role skill links `[done]`
   3. Decide the first API contract shape for candidate profile read/update/delete `[done]`
      1. Read response can include a read-only account summary for convenience on the frontend `[done]`
      2. Update requests must only allow candidate-owned fields `[done]`
      3. Delete must clearly define whether the first slice is a candidate-profile delete, account deactivation, or full user deletion orchestration `[done]`

2. Candidate persistence model and seed data `[done]`
   1. Turn `candidate` into a real data-owning service with Flyway-backed profile tables `[done]`
   2. Define the candidate persistence model under the service conventions `[done]`
      1. Add the main candidate profile table keyed by `user_id` `[done]`
      2. Add a relational candidate settings table with explicit fields, including anonymous mode `[done]`
      3. Add previous-role history and per-role skill links `[done]`
      4. Add candidate skill links `[done]`
      5. Add the shared `skills` catalog for reuse across candidate, employer, and matching `[done]`
      6. Keep the schema profile-first; no applications/activity data here `[done]`
   3. Seed realistic candidate profile data for the existing demo candidate user `[done]`
      1. Reuse auth seed user `11111111-1111-4111-8111-111111111111` as the first candidate profile owner `[done]`
      2. Seed profile fields and settings that map naturally onto the current profile UI sections `[done]`
      3. Seed the first shared skills and candidate-to-skill relationships `[done]`

3. Candidate backend feature structure and persistence layer `[done]`
   1. Create the feature package structure in `candidate` following the backend README conventions `[done]`
      1. `controller/profile` `[done]`
      2. `controller/request/profile` `[done]`
      3. `controller/response/profile` `[done]`
      4. `service/profile` and `service/impl/profile` `[done]`
      5. `persistence/model/profile` and `persistence/repository/profile` `[done]`
      6. `mapper/profile` `[done]`
   2. Implement the persistence model, repository, and mapper so a profile service can read and write candidate data cleanly `[done]`
   3. Add service methods for the current authenticated candidate `[done]`
      1. Read current candidate profile `[done]`
      2. Update current candidate profile `[done]`
      3. Delete/deactivate current candidate profile or account `[done]`

4. Candidate backend API endpoints `[done]`
   1. Secure profile routes in `CandidateRouteSecurityPolicy` so only authenticated users with the `CANDIDATE` role can access them `[done]`
   2. Add a `GET /api/candidate/me` endpoint that returns the candidate profile for the authenticated candidate `[done]`
   3. Add an update endpoint for the authenticated candidate profile `[done]`
      1. Use `PUT /api/candidate/me` for the first full-form slice `[done]`
      2. Validate editable fields at the request DTO boundary `[done]`
   4. Add a delete endpoint for the authenticated candidate `[done]`
      1. First behavior is soft deactivation of the candidate profile `[done]`
      2. Full account deletion remains follow-up cross-service work `[done]`
   5. Add OpenAPI annotations and response models for all candidate profile endpoints `[done]`

5. Candidate gateway and frontend client plumbing `[done]`
   1. Route the new candidate profile endpoints through `gateway` `[done]`
   2. Regenerate the web clients after the candidate OpenAPI changes `[done]`
   3. Add handwritten frontend API helpers around the generated candidate client `[done]`
      1. Read current candidate profile `[done]`
      2. Update current candidate profile `[done]`
      3. Delete/deactivate current candidate profile or account `[done]`

6. Candidate frontend read flow `[done]`
   1. Replace the placeholder candidate profile model with server-backed data `[done]`
   2. Decide where the candidate profile is loaded from in the frontend `[done]`
      1. Server load for the initial profile screen render `[done]`
      2. Shared query/mutation helpers for later refreshes after save `[done]`
   3. Map the backend response into the existing candidate profile UI structure `[done]`
      1. User/account summary section `[done]`
      2. Overview cards `[done]`
      3. Settings dropdown sections `[done]`
   4. Keep account-owned data clearly read-only unless and until auth gets matching edit endpoints `[done]`

7. Candidate frontend edit and save flow `[done]`
   1. Choose the first candidate sections that become truly editable `[done]`
      1. Public profile basics `[done]`
      2. Visibility/privacy settings `[done]`
      3. Preferences/alerts `[done]`
   2. Add reusable profile form components under the current UI/profile structure `[done]`
   3. Add edit mode, local form state, validation messaging, and pending/success/error states `[done]`
   4. Save the profile through the new update endpoint and refresh the read model after a successful save `[done]`

8. Candidate delete-account flow `[done]`
   1. Add a guarded delete/deactivate action on the candidate profile page with a real confirmation step `[done]`
   2. Call the delete endpoint and transition the frontend to the correct post-delete state `[done]`
      1. Signed out if the account/session is removed `[done]`
      2. Or redirected away with a clear explanation if the first slice is only a soft deactivation `[done]`

9. Repeat the same flow for employer after the candidate slice is stable `[done]`
    1. Employer backend persistence and API `[done]`
    2. Employer frontend read/edit flow `[done]`
    3. Employer delete-account flow `[done]`

## 5. Possible next "Nice to have" stuff to do

Items below should be either done before the main app parts or moved to TODO stuff later. This should be decided when this item is next in line.

### DB access hardening

1. Introduce service-specific DB users/roles instead of the shared `hiringapp` login `[done]`
2. Configure `shared.skills` so it is readable by all relevant services but writable only by the owning service `[done]`
3. This setup has to be good in terms of DevOps and has to make sense enviromentally with the deployment future design in mind.

### Gateway auth hardening

1. Replace per-request auth relay headers with a short-lived signed internal token that gateway forwards to downstream services `[done]`
2. Let downstream services validate that internal token locally instead of trusting raw user headers `[done]`
3. Keep the browser login flow session-based for now, but stop coupling every authenticated downstream request to `auth /me` forever `[done]`

## 6. Refine DB models  `[done]`

1. Should probably done before moving forward  `[done]`
2. For example, in employer, jobs should be saved under the company and should have an assignmed employer...  `[done]`
3. Review the designs in docs/architecture/schemas  `[done]`

## 7. Register

### 7.1 Backend — `POST /api/auth/register`

1. Create `RegisterRequest` DTO with `email`, `password`, `displayName`, `role` fields `[done]`
   1. Validated via Jakarta `@Email`, `@NotBlank`, and a custom role enum check `[done]`
2. Create `RegistrationService` in the auth service `[done]`
   1. Validate email uniqueness against `UserAccountRepository` `[done]`
   2. BCrypt-hash the password `[done]`
   3. Create a `UserAccountDbo` with `status=ACTIVE` + the appropriate `UserRoleDbo` (CANDIDATE or EMPLOYER) `[done]`
   4. Delegate to `LoginAuthenticationService.login()` for auto-login session creation `[done]`
   5. Return the authenticated `CurrentUserResponse` (same shape as login) `[done]`
3. Add `register()` endpoint to `AuthController` `[done]`
   1. `POST /api/auth/register` — body: `RegisterRequest` `[done]`
   2. Reuse existing `@AuthenticatedUserSuccessResponse` annotation for success `[done]`
   3. Add new problem response annotations for email-already-exists `[done]`
4. Add OpenAPI annotations and regenerate the frontend auth client `[done]`

### 7.2 Cross-service profile provisioning during registration

1. Define internal endpoint conventions in backend README `[done]`
   1. Internal endpoints live under `/api/internal/<service>/<resource>` `[done]`
   2. Internal endpoints require a valid `X-HiringApp-Internal-Token` header `[done]`
   3. The gateway does NOT route `/api/internal/**` — these are service-to-service only `[done]`
   4. Internal responses use `ProblemDetail` for errors (same as public endpoints) `[done]`
2. Candidate: Add internal `POST /api/internal/candidate/profile` endpoint `[done]`
   1. Accept `{ "userId": "uuid", "displayName": "string" }` body `[done]`
   2. Create a `CandidateProfileDbo` row with the given userId + displayName as fullName `[done]`
   3. Create a `CandidateProfileSettingsDbo` row with safe defaults `[done]`
   4. Return `204 No Content` on success, `409 Conflict` if profile already exists `[done]`
   5. Secure via `InternalJwtAuthenticationFilter` (requires valid internal token) `[done]`
3. Employer: Add internal `POST /api/internal/employer/profile` endpoint `[done]`
   1. Same contract as candidate `[done]`
   2. Create `EmployerProfileDbo` with defaults using userId and displayName as recruiterName `[done]`
4. Auth: Add `ProfileProvisioningClient` that calls candidate or employer `[done]`
   1. Use `RestClient` to make HTTP POST to the target service `[done]`
   2. Attach a freshly signed internal token in the `X-HiringApp-Internal-Token` header `[done]`
   3. Configure target service URLs via `app.services.candidate.base-url` and `app.services.employer.base-url` `[done]`
5. Auth: Call provisioning from `RegistrationService.register()` `[done]`
   1. After creating the user and logging them in, call the appropriate provisioning client based on `role` `[done]`
   2. If provisioning fails, log the error but do NOT fail the registration (the user still gets access) `[done]`

### 7.3 Frontend — Registration pages

1. Add `register()` mutation to the frontend auth API helper `[done]`
   1. Wraps the generated auth client's register call `[done]`
   2. Returns the same `CurrentUserResponse` shape as login `[done]`
2. Create `/register/+page.svelte` — Role selection landing page `[done]`
   1. Two large cards: "I'm a Candidate" and "I'm an Employer" `[done]`
   2. Styled with the existing `Surface`, `Stack`, `Button` components `[done]`
3. Create `/register/candidate/+page.svelte` — Candidate registration form `[done]`
   1. Fields: email, display name, password (with confirmation) `[done]`
   2. Uses same visual patterns as sign-in page (`Surface tone="subtle"`, etc.) `[done]`
   3. Auto-login on success, redirect to `/app/candidate` `[done]`
4. Create `/register/employer/+page.svelte` — Employer registration form (first slice) `[done]`
   1. Same form fields as candidate `[done]`
   2. Auto-login on success, redirect to `/app/employer` `[done]`
   3. Future: company creation step will be added here `[done]`
5. Update home page (`+page.svelte`) with a "Get started" / "Register" button alongside "Sign in" `[done]`
6. Wire the registration success redirect to the routing config (`resolveAuthorizedRoute`) `[done]`
