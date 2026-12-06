# Project Structure

Monorepo with:

- frontend in `apps/frontend`
- backend services in `apps/backend`
- shared infra and docs in the root repo

## Tech Stack

| Area | Choice | Recommended Version / Shape Now | Notes |
| --- | --- | --- | --- |
| Backend language | Kotlin | `2.3.21` | Current Kotlin version used by the Gradle version catalog. |
| Backend framework | Spring Boot | `4.0.3` | Each backend service will be its own Spring Boot app. |
| Backend gateway | Spring Cloud Gateway | `5.0.1` via Spring Cloud `2025.1.1` | Thin edge service in front of backend services. |
| Backend build tool | Gradle Kotlin DSL | `9.4.0` | Backend will use Gradle Wrapper. |
| Backend architecture | Microservices | `coarse-grained services` | Start simple. |
| Backend JDK target | Java | `25 LTS` | Explicit project choice. |
| Frontend runtime | Node.js | `25.8.1` | Current project baseline. |
| Frontend framework | SvelteKit | `2.53.4` | Current stable line. |
| Frontend language | TypeScript | `5.x` | Use current stable release at scaffold time. |
| Frontend styling | Tailwind CSS | `4.2.1` | Current stable line. |
| Frontend package manager | pnpm | `10.32.1` | Monorepo-friendly choice. |
| Database | PostgreSQL | `18` | Default relational database. |
| File storage | S3-compatible storage | Garage locally | Store uploaded CVs and photos as private objects behind a backend storage service. |
| Containers | Docker | current stable | For local development and deployment later. |
| Infrastructure later | Terraform | current stable | For future infrastructure-as-code. |
| CI/CD | GitHub Actions | current stable | For build, checks, and deployment workflows. |

## Backend Modules

- `gateway`
- `auth`
- `candidate`
- `employer`
- `matching`
- `notification`
- `shared`
- `storage`

## Repository Layout

```text
.
|-- .github/
|   `-- workflows/
|-- apps/
|   |-- backend/
|   |   |-- gateway/
|   |   |-- auth/
|   |   |-- candidate/
|   |   |-- employer/
|   |   |-- matching/
|   |   |-- notification/
|   |   |-- storage/
|   |   `-- shared/
|   `-- frontend/
|-- docs/
|   |-- architecture/
|   |-- api/
|   |-- product/
|   `-- setup/
|-- infra/
|   |-- docker/
|   `-- terraform/
`-- README.md
```
