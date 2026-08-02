# Prompt: Build the RR Estate backend

Copy everything below into a new Claude Code session (ideally in a fresh backend repo, or a `backend/` folder alongside this frontend).

---

## Context

I have a finished **frontend-only** React + TypeScript app for **RR Estate**, a commission-based real estate referral marketplace: sellers list properties and set a commission %; any verified user can promote a listing and earn that commission by bringing the buyer who closes the deal. Users can hold multiple roles at once: `BUYER`, `SELLER`, `PARTNER`.

The frontend currently talks to **mock services** (localStorage-backed, in `src/features/*/api/*.api.ts`) that were built against explicit REST contracts I designed up front, one feature at a time. I now need a **real backend** that implements those exact contracts so I can swap the frontend's mock services for `axios` calls with minimal/no changes to the frontend code.

**Your task: design and build this backend.** Do not touch the frontend — treat the contracts below as the spec. Ask me before deviating from any endpoint shape, status code, or field name; if something is ambiguous, prefer the interpretation that requires the least frontend change.

## Requested stack (adjust if you have a strong reason not to, but ask first)

- Spring Boot 3.x, Java 21 (or Kotlin, your call) — this is what the frontend project's tooling context assumes, but propose an alternative if you think it's clearly better for this shape of app
- PostgreSQL for persistence
- JWT-based auth (the frontend expects a single `accessToken` string returned from login/register and sent as `Authorization: Bearer <token>`)
- Flyway or Liquibase for migrations
- OpenAPI/Swagger docs generated from the code
- Docker Compose for local dev (app + Postgres)

## Global conventions the frontend already assumes

- All authenticated endpoints expect `Authorization: Bearer <accessToken>`. A missing/invalid/expired token → `401` with `{ "error": { "code": "UNAUTHORIZED", "message": "..." } }`.
- All error responses use this exact shape:
  ```json
  { "error": { "code": "SOME_CODE", "message": "human readable", "details": { "fieldName": ["msg1", "msg2"] } } }
  ```
  `details` is optional and only present for field-level validation errors (`422`).
- Timestamps are ISO 8601 strings.
- IDs are strings (UUIDs are fine).
- Money fields are plain numbers (USD, no currency field — the whole app is USD-only for this MVP).
- List endpoints return `{ items: T[], page: number, pageSize: number, total: number }` and accept `page`/`pageSize` query params.

---

## Domain model & endpoints

### 1. Auth & Users

```ts
type Role = "BUYER" | "SELLER" | "PARTNER"

UserDto = {
  id: string
  fullName: string
  email: string
  roles: Role[]        // at least one, can hold multiple simultaneously
  isVerified: boolean  // false until the verification flow (see Account below) completes
  createdAt: string
}
```

**POST `/api/auth/register`** — no auth
Request: `{ fullName: string; email: string; password: string; roles: Role[] }`
Response `201`: `{ user: UserDto; accessToken: string }`
Errors: `422 VALIDATION_ERROR`, `409 EMAIL_ALREADY_EXISTS`
New users are created with `isVerified: false`.

**POST `/api/auth/login`** — no auth
Request: `{ email: string; password: string }`
Response `200`: `{ user: UserDto; accessToken: string }`
Errors: `401 INVALID_CREDENTIALS`

**POST `/api/auth/logout`** — auth required
Response: `204`
Errors: `401`
(Invalidate/blacklist the token server-side if your JWT strategy supports it; otherwise this can be a no-op the client just uses to clear local state — your call, but the frontend expects a `204`.)

**GET `/api/auth/me`** — auth required
Response `200`: `{ user: UserDto }`
Errors: `401`
Used on app load to re-validate a persisted token.

### 2. Account settings (roles & verification)

**PATCH `/api/users/me`** — auth required
Request: `{ roles?: Role[] }` (must not be empty)
Response `200`: `{ user: UserDto }`
Errors: `401`, `422 VALIDATION_ERROR` (empty roles array)

**POST `/api/users/me/verification/send`** — auth required
Response `202`: `{ sent: true }`
Errors: `401`, `409 ALREADY_VERIFIED`
(No real email is required for MVP — a stub/log is fine, or wire real email if you want. The important part is the two-step shape below.)

**POST `/api/users/me/verification/confirm`** — auth required
Response `200`: `{ user: UserDto }` (`isVerified` flips to `true`)
Errors: `401`, `409 ALREADY_VERIFIED`
(Real implementation would take a token from the emailed link as a query/body param — feel free to add that; the frontend's mock skips it because it has no email transport. Prefer adding the token param if you're doing real email, since it's more correct — just let me know so I can update the frontend call.)

### 3. Listings

```ts
type PropertyType = "HOUSE" | "APARTMENT" | "CONDO" | "TOWNHOUSE" | "LAND" | "COMMERCIAL"
type ListingStatus = "ACTIVE" | "PENDING" | "SOLD" | "ARCHIVED"

Address = { line1: string; city: string; state: string; zipCode: string; country: string }

ListingDto = {
  id: string
  sellerId: string
  sellerName: string       // denormalized for display; keep in sync with the seller's User row
  title: string
  description: string
  propertyType: PropertyType
  status: ListingStatus
  price: number
  commissionPercent: number   // 0.1–100
  address: Address
  bedrooms: number | null
  bathrooms: number | null
  areaSqft: number | null
  imageUrls: string[]         // see note on images below
  createdAt: string
  updatedAt: string
}
```

**POST `/api/listings`** — auth required, caller must have `SELLER` role
Request (`CreateListingRequestDto`): all `ListingDto` fields except `id/sellerId/sellerName/status/createdAt/updatedAt`
Response `201`: `{ listing: ListingDto }`
Errors: `401`, `403 FORBIDDEN` (no SELLER role), `422 VALIDATION_ERROR` (e.g. `commissionPercent` outside `0 < x ≤ 100`)
New listings default to `status: "ACTIVE"`.

**GET `/api/listings`** — auth required (any authenticated user)
Query: `page, pageSize, search?, propertyType?, minCommission?, sellerId?, status?`
- `search` matches against title, city, or state (case-insensitive substring)
- when `sellerId` is **not** provided, exclude `ARCHIVED` listings from results (that's the public browse behavior); when `sellerId` **is** provided (used for "my listings"), include all statuses for that seller
Response `200`: `{ items: ListingDto[]; page; pageSize; total }`
Errors: `401`

**GET `/api/listings/:id`** — auth required
Response `200`: `{ listing: ListingDto }`
Errors: `401`, `404 NOT_FOUND`

**PATCH `/api/listings/:id`** — auth required, caller must be the listing's seller
Request: `Partial<CreateListingRequestDto> & { status?: ListingStatus }`
Response `200`: `{ listing: ListingDto }`
Errors: `401`, `403 FORBIDDEN`, `404 NOT_FOUND`, `422 VALIDATION_ERROR`

**DELETE `/api/listings/:id`** — auth required, caller must be the listing's seller
Response: `204`
Errors: `401`, `403 FORBIDDEN`, `404 NOT_FOUND`

**Images:** the frontend currently uploads photos as base64 data URLs directly into `imageUrls: string[]` (no backend storage exists yet). Please **replace this with real object storage** (S3-compatible — e.g. AWS S3, Cloudflare R2, or MinIO for local dev): add an upload endpoint (e.g. `POST /api/listings/:id/images`, multipart, returning the stored URL(s) to append to `imageUrls`), and keep `ListingDto.imageUrls` as a plain `string[]` of URLs so the frontend contract doesn't change — only the upload mechanism does. Flag this to me since it's the one place the frontend will need a small follow-up change (swapping its client-side `FileReader` uploader for a real multipart POST).

### 4. Referrals (the core mechanic)

```ts
type ReferralStatus = "ACTIVE" | "BUYER_SUBMITTED" | "SALE_CONFIRMED" | "DECLINED" | "CANCELLED"

ReferralDto = {
  id: string
  listingId: string
  listingTitle: string      // snapshot at creation time
  listingPrice: number      // snapshot at creation time
  commissionPercent: number // snapshot at creation time
  commissionAmount: number | null  // computed = listingPrice * commissionPercent / 100, set only once SALE_CONFIRMED
  sellerId: string
  sellerName: string
  partnerId: string
  partnerName: string
  status: ReferralStatus
  buyerName: string | null
  buyerEmail: string | null
  buyerPhone: string | null
  createdAt: string
  updatedAt: string
}
```

**Business rules / state machine:**
- `ACTIVE → BUYER_SUBMITTED` (partner submits buyer info)
- `BUYER_SUBMITTED → SALE_CONFIRMED` (seller confirms) — this also flips the parent listing's `status` to `SOLD` and computes `commissionAmount`
- `BUYER_SUBMITTED → DECLINED` (seller declines)
- `ACTIVE → CANCELLED` (partner cancels their own promotion)
- No other transitions are valid — reject with `409 INVALID_STATUS`.
- A partner can only have **one active** (`ACTIVE` or `BUYER_SUBMITTED`) referral per listing at a time.
- A partner cannot promote a listing they themselves are the seller on.
- Promoting requires the caller to have the `PARTNER` role **and** `isVerified: true`.

**POST `/api/referrals`** — auth required
Request: `{ listingId: string }`
Response `201`: `{ referral: ReferralDto }`
Errors: `401`, `403 FORBIDDEN` (not a verified partner, or trying to promote own listing), `404 LISTING_NOT_FOUND`, `409 ALREADY_PROMOTING`

**GET `/api/referrals`** — auth required
Query: `view: "mine" | "incoming"` (mine = where caller is the partner; incoming = where caller is the seller), `status?`, `page`, `pageSize`
Response `200`: `{ items: ReferralDto[]; page; pageSize; total }`
Errors: `401`

**PATCH `/api/referrals/:id/buyer`** — auth required, caller must be the promoting partner, referral must be `ACTIVE`
Request: `{ buyerName: string; buyerEmail: string; buyerPhone?: string }`
Response `200`: `{ referral: ReferralDto }` (→ `BUYER_SUBMITTED`)
Errors: `401`, `403 FORBIDDEN`, `404 NOT_FOUND`, `409 INVALID_STATUS`, `422 VALIDATION_ERROR`
**Side effect:** create a notification for the seller (see Notifications below).

**PATCH `/api/referrals/:id/status`** — auth required, caller must be the owning seller, referral must be `BUYER_SUBMITTED`
Request: `{ status: "SALE_CONFIRMED" | "DECLINED" }`
Response `200`: `{ referral: ReferralDto }`
Errors: `401`, `403 FORBIDDEN`, `404 NOT_FOUND`, `409 INVALID_STATUS`
**Side effects:** if `SALE_CONFIRMED`, set the listing's `status` to `SOLD` and compute `commissionAmount`; either way, create a notification for the partner.

**DELETE `/api/referrals/:id`** — auth required, caller must be the promoting partner, referral must be `ACTIVE`
Response: `204`
Errors: `401`, `403 FORBIDDEN`, `404 NOT_FOUND`, `409 INVALID_STATUS`

### 5. Earnings summary (read model)

**GET `/api/earnings/summary`** — auth required
Response `200`:
```ts
{
  partner: {
    activeCount: number       // caller's referrals with status ACTIVE
    pendingCount: number      // caller's referrals with status BUYER_SUBMITTED
    pendingValue: number      // sum of (listingPrice * commissionPercent / 100) for those pending referrals
    totalEarned: number       // sum of commissionAmount where status = SALE_CONFIRMED
  } | null   // null if caller lacks the PARTNER role
  seller: {
    activeReferralsCount: number       // caller's incoming referrals with status ACTIVE or BUYER_SUBMITTED
    pendingConfirmationCount: number   // caller's incoming referrals with status BUYER_SUBMITTED
    totalPaidOut: number               // sum of commissionAmount on caller's SALE_CONFIRMED referrals
  } | null   // null if caller lacks the SELLER role
}
```
Errors: `401`

This can be computed on the fly with aggregate queries — no separate table needed unless you have a reason to materialize it.

### 6. Notifications

```ts
type NotificationType = "BUYER_SUBMITTED" | "SALE_CONFIRMED" | "REFERRAL_DECLINED"

NotificationDto = {
  id: string
  userId: string     // recipient
  type: NotificationType
  message: string    // pre-rendered human-readable text, e.g. "Jane Doe submitted a buyer for \"142 Maple St\"."
  link: string        // frontend route to navigate to, e.g. "/referrals/incoming" or "/referrals/mine"
  isRead: boolean
  createdAt: string
}
```

**GET `/api/notifications`** — auth required
Response `200`: `{ items: NotificationDto[]; unreadCount: number }` (sorted newest first)
Errors: `401`
The frontend polls this every 15s — either keep it a simple polling endpoint, or (nice-to-have, not required) upgrade to SSE/WebSocket and I'll update the frontend to consume it that way instead.

**PATCH `/api/notifications/:id/read`** — auth required, caller must be the recipient
Response: `200` with the updated notification, or `204` — your call, just tell me which
Errors: `401`, `403` or `404` (your call whether to leak existence to non-owners — prefer `404`)

**PATCH `/api/notifications/read-all`** — auth required
Response `200`: `{ updated: number }`
Errors: `401`

Notifications are created server-side as a side effect of the two referral transitions listed above — there's no public "create notification" endpoint.

---

## What "done" looks like

1. All endpoints above implemented exactly as specified (status codes, error codes, field names, response shapes).
2. Postgres schema + migrations for: `users`, `listings`, `referrals`, `notifications` (plus whatever join/auxiliary tables you need).
3. JWT auth wired end-to-end, including role checks (`SELLER`, `PARTNER`) and ownership checks (seller-owns-listing, partner-owns-referral) enforced server-side, not just trusted from the client.
4. Seed data roughly matching what the frontend mock currently seeds, so I can sanity-check against the existing UI: one demo user (`demo@rrestate.test` / `password123`, all three roles, verified) and a handful of sample listings.
5. OpenAPI docs available at a dev endpoint.
6. A README covering how to run it locally (Docker Compose) and how to point the frontend at it (should just be setting `VITE_API_BASE_URL` — see `src/shared/api/client.ts` in the frontend repo, which already reads that env var and defaults to `/api`).
7. Tell me explicitly about any place you deviated from this spec and why, and flag the two known frontend-side follow-ups: (a) swapping the client-side image uploader for real multipart upload once you build the images endpoint, (b) anything about the verification-confirm flow if you add a real token param.

Ask me clarifying questions before starting if anything above is ambiguous — don't guess silently on auth/authorization details, since those are the parts most likely to introduce security bugs if assumed wrong.
