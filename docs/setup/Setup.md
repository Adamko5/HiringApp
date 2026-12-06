# Setup

## Install

1. Java 25 JDK
   - Link: [Adoptium installation guide](https://adoptium.net/installation/)
   - Windows command:
     ```powershell
     winget install EclipseAdoptium.Temurin.25.JDK
     ```

2. Node.js 25
   - Link: [Node.js download](https://nodejs.org/en/download)

3. pnpm
   - Windows command:
      ```powershell
      npm install -g pnpm@10.32.1
      ```

## Generate the frontend API clients

The frontend imports clients generated from the backend OpenAPI specifications. Install the frontend dependencies and generate the clients before building the frontend or its Docker image. Run these commands from the repository root.

Windows PowerShell

```powershell
pnpm.cmd --dir apps/frontend install --frozen-lockfile
.\gradlew.bat generateWebClients
```

macOS or Linux

```sh
pnpm --dir apps/frontend install --frozen-lockfile
sh ./gradlew generateWebClients
```

For the full local stack, continue with the [Docker quickstart](../../infra/docker/README.md).

## IntelliJ IDEA

- Open the repository root (`HiringApp`) as the project folder.
- The repository root is the Gradle root for the backend modules, so IDEA should detect the backend build directly from the repo root.
- `apps/backend` can still be opened separately if you want a backend-only view, but the standard entrypoint is the repository root.

## Local backend run

- Local Postgres defaults:
  - database: `hiringapp`
  - username: `hiringapp`
  - password: `hiringapp`
- Backend services now default to `jdbc:postgresql://localhost:5432/hiringapp` unless `SPRING_DATASOURCE_*` variables override it.
- Use the `local` Spring profile when you want auth demo seed data:
  ```powershell
  $env:SPRING_PROFILES_ACTIVE='local'
  .\gradlew.bat :auth:bootRun
  ```
- In IntelliJ, set `SPRING_PROFILES_ACTIVE=local` in the run configuration when launching `auth` directly.
- Demo auth accounts available with the `local` profile:
  - `candidate@example.com`
  - `employer@example.com`
  - `admin@example.com`
- Demo auth password for all three accounts: `Password123!`
