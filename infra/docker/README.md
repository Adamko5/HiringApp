# Docker Setup

[Generate the frontend API clients](../../docs/setup/Setup.md#generate-the-frontend-api-clients) before the first image build. Run the full stack from the repository root.

```powershell
docker compose --env-file infra/docker/.env.example -f infra/docker/compose.apps.yaml up --build
```

The full stack starts PostgreSQL and Garage alongside the application. The demo uses its own Compose project and database volumes. Open the frontend at [localhost:3000](http://localhost:3000) and sign in with a [demo account](../../docs/setup/Setup.md#local-backend-run). To use your own settings, copy `.env.example` to `.env` and pass that file to `--env-file`. Set `EMAIL_DEV_REDIRECT` to your test inbox if you enable Resend for local email delivery.

## Local ports

- frontend: `3000`
- gateway: `8080`
- postgres: `5432`
- garage S3 API: `3900`
- garage RPC: `3901`
- garage web: `3902`
- garage admin API: `3903`

## Local object storage

Local file storage uses Garage as the default S3-compatible provider. The checked-in
`garage.toml` is for local development only: it runs a single-node Garage cluster with
`replication_factor = 1`, persistent Docker volumes, and deterministic credentials from
`.env.example`.

The app-facing storage configuration intentionally uses generic S3-compatible names:

- `STORAGE_S3_ENDPOINT`
- `STORAGE_S3_REGION`
- `STORAGE_S3_BUCKET`
- `STORAGE_S3_ACCESS_KEY`
- `STORAGE_S3_SECRET_KEY`
- `STORAGE_S3_PATH_STYLE_ACCESS`

For backend services running inside Docker Compose, use `STORAGE_S3_INTERNAL_ENDPOINT`
with the internal value `http://garage:3900`. For host tools, use
`STORAGE_S3_ENDPOINT=http://localhost:3900`.

Quick smoke test after starting `compose.local.yaml`:

```powershell
docker compose --env-file infra/docker/.env -f infra/docker/compose.local.yaml exec garage /garage status
```

Garage v2.3 creates the default local bucket from `GARAGE_DEFAULT_BUCKET` when started
with `--default-bucket`.
