# HiringApp

HiringApp is a recruiting prototype built with SvelteKit, Kotlin, Spring Boot, and PostgreSQL. Candidates manage what employers can see, and employers search and review candidates for a specific job.

## What you can try

- Edit a candidate profile, set its visibility, and upload a CV or photo.
- Create and publish a job, search discoverable profiles, and see the factors behind each match score.
- Shortlist a candidate, add an internal review note, and view the review activity.
- Manage notification preferences and receive in-app updates over server-sent events.

## Run locally

Start with the [local setup guide](docs/setup/Setup.md), then start the services using the [Docker quickstart](infra/docker/README.md). The local profile includes fictional candidate and employer accounts. Use those accounts to sign in and explore both sides of the workflow.

## Explore the code

- [Candidate discovery projection](apps/backend/candidate/src/main/kotlin/com/hiringapp/candidate/mapper/profile/CandidateDiscoveryMapper.kt)
- [Job-scoped search and matching](apps/backend/matching/src/main/kotlin/com/hiringapp/matching/service/EmployerDashboardService.kt)
- [Candidate review workflow](apps/backend/matching/src/main/kotlin/com/hiringapp/matching/service/review/CandidateReviewService.kt)
- [Service layout](docs/architecture/ProjectStructure.md) and [file storage](docs/architecture/storage.md)
- [Feature notes](docs/product/workHistory) and [remaining work](TODO.md)

See [LICENSE](LICENSE) for reuse terms.
