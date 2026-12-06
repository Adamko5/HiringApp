# Register of the Company

Goal: turn employer signup into a real company-backed employer flow without building the future verification, notification, or email systems prematurely.

## Product Decisions

1. Employer registration stays lean: person account first, company setup second.
2. A new employer without a company can create one from `/employer/setup`.
3. Multi-company membership is not supported in product behavior yet, even though the join table can support it later.
4. Company verification is deferred and additive.
   - Unverified companies can create, publish, and use job-scoped candidate discovery.
   - Verification status is a trust signal only for now, not an authorization gate.
5. Invites exist now, but email sending is deliberately deferred.
   - Admins can create pending invites.
   - The UI exposes a copyable invite link until the separate email-sending feature exists.
6. Team management is deliberately narrow in this slice.
   - Invite, accept, list pending invites, and cancel pending invites are implemented.
   - Role changes, removals, ownership transfer, and notifications remain future work.

## Implemented

1. Backend company endpoints in the employer service:
   - `POST /api/employer/companies`
   - `GET /api/employer/companies/current`
   - `PUT /api/employer/companies/current`
   - `POST /api/employer/companies/{companyId}/invites`
   - `GET /api/employer/companies/{companyId}/invites`
   - `DELETE /api/employer/companies/{companyId}/invites/{inviteId}`
   - `POST /api/employer/invites/accept`

2. Company service behavior:
   - Creates an `UNVERIFIED` company.
   - Creates an `ADMIN` company membership for the creator.
   - Enforces the one-active-company product rule.
   - Syncs `EmployerProfileDbo.companyName` after company create/update/invite accept.
   - Allows admins to update company details.
   - Allows admins to create, list, and cancel pending invites.
   - Allows invited employers to accept a valid token only when signed in with the invited email.
   - Expires stale pending invites when listing pending invites.

3. Persistence:
   - Added `InviteDbo`.
   - Added `InviteRepository`.
   - Added `V9__create_company_invites_table.sql`.
   - Added a partial unique index to prevent duplicate pending invites for the same company/email.

4. Security and error handling:
   - Added route security rules for company and invite endpoints.
   - Added CSRF ignore rules for SPA/gateway-mutated company endpoints.
   - Added `CompanyExceptionHandler`.
   - Added `CompanyValidationException`.

5. Job/matching behavior updated for the new product decision:
   - Publishing no longer requires a verified company.
   - Workspace `canPublish` no longer depends on verification.
   - Employer matching context no longer blocks unverified companies.
   - Job tests now assert that unverified companies can publish when the job itself is ready.

6. Frontend:
   - Added `apps/frontend/src/lib/api/companies.ts`.
   - Added `/employer/setup`.
   - Added `/employer/company/manage`.
   - Added `/employer/invite/accept`.
   - Added dashboard/company-management navigation.
   - Updated company/no-company empty states.
   - Reused the shared `Select` and `RichTextarea` components.
   - Added i18n keys for company setup/management/invite UI.

7. Tests:
   - Added focused company service tests for create, duplicate company rejection, invite email matching, and invite expiry.
   - Updated job service tests for the deferred-verification rule.

## Deferred

1. Real email delivery for invites belongs to `# Email sending`.
2. In-app notifications for invite acceptance or team events belong to `# Notification system`.
3. Verification/KYB remains additive future work.
4. Full team management remains future work:
   - role changes
   - member removal
   - ownership transfer
   - team member listing beyond pending invites

## Validation

1. `pnpm.cmd check`
2. `pnpm.cmd test`
3. `pnpm.cmd build`
4. `.\gradlew.bat :employer:test --rerun-tasks`
5. i18n catalog alignment check
