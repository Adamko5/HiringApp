# Storage Architecture

HiringApp stores uploaded files as private objects in an S3-compatible object store and
keeps ownership and metadata in the application database.

## Provider Decision

The application should integrate through an S3-compatible abstraction instead of binding
business code to one provider.

Default local development provider:

- Garage

Supported provider shape:

- Garage for local or self-hosted deployments
- Cloudflare R2 for managed S3-compatible storage with simple operations
- AWS S3 for the default managed cloud option
- Any provider with the S3 operations this app uses

MinIO was the first rough TODO option, but it is no longer the preferred default for this
project. Garage fits the local development and self-hosted path better, while the app
contract stays portable.

## Configuration Contract

Backend storage code should consume generic S3-compatible settings:

```text
STORAGE_PROVIDER=s3
STORAGE_S3_ENDPOINT=http://localhost:3900
STORAGE_S3_REGION=garage
STORAGE_S3_BUCKET=hiringapp-local-files
STORAGE_S3_ACCESS_KEY=...
STORAGE_S3_SECRET_KEY=...
STORAGE_S3_PATH_STYLE_ACCESS=true
STORAGE_PUBLIC_BASE_URL=http://localhost:3900
```

Dockerized backend services should use the internal endpoint:

```text
STORAGE_S3_ENDPOINT=http://garage:3900
```

## Backend Boundary

The storage service should hide provider details behind application interfaces.

Planned shape:

- `StorageService` for upload, metadata lookup, and download orchestration
- `FileMetadataRepository` for database metadata and ownership checks
- `S3StorageAdapter` for object-store reads and writes

The storage service should own upload validation, object keys, file metadata, and access
control. Candidate profile code should only reference file IDs.

## Upload Validation

The storage service validates uploads before writing objects:

- maximum size: 10 MB by default (`STORAGE_MAX_FILE_SIZE_BYTES`)
- accepted MIME types: JPEG, PNG, WebP, and PDF
- filename extension must match the declared MIME type
- file signature must match the declared MIME type

Client-side checks mirror this for fast feedback, but the backend remains authoritative.

## Access Model

Files are private by default.

Initial implementation should stream downloads through the backend so ownership checks
are always enforced. Signed URLs can be introduced later if performance or direct browser
access becomes important.

## Replacement and Orphan Cleanup

Candidate photo and CV replacement is reference-based. Uploading a replacement creates a
new file row/object, and saving the candidate profile moves `photoFileId` or `cvFileId`
to the new file ID. Removing a file clears the candidate profile reference on save.

The storage service intentionally does not delete replaced files inline during profile
updates. That keeps profile saves independent from object-store availability and avoids
deleting a file that may later be referenced by another feature. The cleanup policy is:

- treat files with no live application reference as orphan candidates
- keep orphan candidates for a grace period before deletion
- delete metadata and object-store keys from a scheduled cleanup job
- make cleanup idempotent so missing objects or already-deleted rows do not fail the job

Until that cleanup job exists, replaced or removed files remain private, owned by the
uploading user, and downloadable only through authenticated storage endpoints.

## Local Development

Local Docker uses Garage with a single-node cluster and one default bucket. See
`infra/docker/README.md` for ports and commands.
