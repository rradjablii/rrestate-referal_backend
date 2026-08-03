# RR Estate Backend

Spring Boot backend for **RR Estate**, a commission-based real estate referral marketplace.
Implements the API contracts the frontend's mock services were originally built against, so the
frontend can swap its mock `*.api.ts` layer for real `axios` calls with minimal/no changes.

## Stack

- Spring Boot 3.5 / Java 21
- PostgreSQL, Flyway migrations
- Spring Security + JWT (`Authorization: Bearer <accessToken>`)
- springdoc-openapi (Swagger UI)
- Docker Compose (Postgres) for local dev

## Running locally

```bash
docker compose up -d          # starts Postgres on localhost:5432
./gradlew bootRun             # starts the API on localhost:8080, running Flyway migrations on boot
```

API docs: `http://localhost:8080/swagger-ui.html`
OpenAPI JSON: `http://localhost:8080/v3/api-docs`

### Demo data

Flyway seeds one demo user and a handful of sample listings on first run:

- `demo@rrestate.test` / `password123` — all three roles (`BUYER`, `SELLER`, `PARTNER`), verified
- 4 sample listings owned by the demo user

### Pointing the frontend at this backend

The frontend already reads `VITE_API_BASE_URL` (see `src/shared/api/client.ts`), defaulting to
`/api`. Set it to this backend's origin, e.g.:

```
VITE_API_BASE_URL=http://localhost:8080/api
```

CORS is controlled by `CORS_ALLOWED_ORIGINS` (defaults to `http://localhost:5173`, Vite's default
dev port).

## Configuration

All configuration is in `src/main/resources/application.yml`, overridable via env vars:

| Env var | Default | Purpose |
|---|---|---|
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PASSWORD` | `localhost` / `5432` / `rrestate` / `rrestate` / `rrestate` | Postgres connection |
| `SERVER_PORT` | `8080` | API port |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Allowed frontend origin(s) |
| `JWT_SECRET` | dev-only default | HS256 signing key — **override in any real environment** |
| `JWT_EXPIRATION_MS` | `86400000` (24h) | Access token lifetime |

## Known deviations from the original spec

1. **Listing images**: the spec's `imageUrls: string[]` field is implemented, but there is no
   dedicated object-storage upload endpoint (e.g. `POST /api/listings/:id/images`) yet — clients
   must supply already-hosted URLs. Wiring up S3-compatible storage (S3/R2/MinIO) is the natural
   next step; flagging this explicitly since the original spec calls for it and the frontend's
   current base64 `FileReader` uploader will need a follow-up change once it exists.
2. **Verification confirm has no token param**: `POST /api/users/me/verification/confirm` flips
   `isVerified` unconditionally (no email transport exists for MVP, matching the frontend mock's
   behavior). If real email delivery is added later, this endpoint should take a token from the
   emailed link instead.

Everything else (auth, roles, listings CRUD, the referral state machine, earnings aggregation,
notifications) is implemented per the original contract, including server-side enforcement of
role checks (`SELLER`, `PARTNER`) and ownership checks (seller-owns-listing,
partner/seller-owns-referral) — these are not just trusted from the client.
