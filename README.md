# 🇮🇳 Civic TN

> **Your Constituency, Your Voice.** A civic-engagement platform for Tamil Nadu's 234 Legislative Assembly Constituencies. Citizens log grievances and appreciations, MLAs and moderators respond, and public dashboards make the data transparent.

| Layer | Tech |
|---|---|
| Backend | Spring Boot 3.3 · Java 21 · MySQL 8 · JWT + BCrypt · JavaMail (SMTP) |
| Frontend | React 18 · Vite 5 · Tailwind 3 · React Router 6 · Recharts · Leaflet · i18n (EN + தமிழ்) |
| Infra (dev) | Docker MySQL · local filesystem image storage · postalpincode.in for pincode lookups · Gmail SMTP for OTPs |

---

## Table of contents

- [Quick start (5 min)](#quick-start-5-min)
- [Part 1 — User guide](#part-1--user-guide)
  - [Sign up & first login](#sign-up--first-login)
  - [Creating a post](#creating-a-post)
  - [Engaging with posts](#engaging-with-posts)
  - [Editing or deleting your post](#editing-or-deleting-your-post)
  - [Forgot password](#forgot-password)
  - [Anonymous posting](#anonymous-posting)
  - [Notifications](#notifications)
  - [Bookmarks](#bookmarks)
  - [Dashboard & analytics](#dashboard--analytics)
  - [Profile & avatar](#profile--avatar)
  - [Switching language](#switching-language)
  - [For moderators](#for-moderators)
  - [For admins](#for-admins)
  - [Account deletion](#account-deletion)
- [Part 2 — Developer guide](#part-2--developer-guide)
  - [Architecture overview](#architecture-overview)
  - [Project layout](#project-layout)
  - [Prerequisites](#prerequisites)
  - [Local setup, step by step](#local-setup-step-by-step)
  - [Environment variables](#environment-variables)
  - [Running tests](#running-tests)
  - [Backend modules](#backend-modules)
  - [API reference](#api-reference)
  - [Database schema](#database-schema)
  - [Frontend routes](#frontend-routes)
  - [Conventions](#conventions)
  - [Common dev gotchas (troubleshooting)](#common-dev-gotchas-troubleshooting)
  - [Deployment notes](#deployment-notes)
- [License](#license)

---

## Quick start (5 min)

```powershell
# 1. MySQL via Docker
cd civic-tn
docker compose up -d

# 2. Backend (new terminal)
cd backend
cp .env.example .env          # then fill in MAIL_PASSWORD and JWT_SECRET (see below)
mvn spring-boot:run

# 3. Frontend (new terminal)
cd frontend
cp .env.example .env
npm install
npm run dev
```

Open <http://localhost:5173>. The map landing page loads without login. Register with pincode `600001` to start posting.

---

# Part 1 — User guide

Civic TN is for **Tamil Nadu residents** who want to flag civic issues (broken roads, water cuts, hospital problems, etc.) or appreciate good civic work in their constituency. Posts are public, upvotable, and routed to your constituency's MLA via the moderation queue.

## Sign up & first login

1. Click **Register** in the top-right
2. Fill in:
   - **Name** (any)
   - **Email** (must be reachable — you'll get an OTP here)
   - **Phone** (10 digits)
   - **Pincode** (6 digits — any TN pincode)
   - **Password** (≥ 8 chars; you'll see a live strength meter)
3. Submit. You'll be redirected to a 6-digit OTP page.
4. Check your inbox — a code from "Civic TN" arrives within 30 seconds.
   - First-time emails from the platform may land in **Spam/Promotions** — fish it out, mark "Not spam".
5. Type the 6 digits → **Verify** → you're redirected to Login.
6. Log in with email + password.
   - Tick **"Remember me on this device"** to stay logged in for 90 days instead of 30.

> 🔒 **Forgot to verify?** No problem — just try to log in. If your email isn't verified yet, the app silently re-sends a fresh OTP and bounces you to the verify page. One click, you're in.

## Creating a post

1. Click **+ New Post** (top nav, only visible when logged in)
2. Fill in:
   - **Title** (5–200 characters)
   - **Type** — Grievance (a complaint) or Appreciation (a thank-you)
   - **Category** — Roads, Water, Healthcare, Education, Law & Order, Electricity, Other
   - **Body** (10–10000 characters)
   - **Images** (optional, up to 3, ≤ 5 MB each — drag-drop or click)
   - **Post anonymously** (optional — hides your name from the public view)
3. **Submit**

Your post lands in your constituency's feed with status **Open**. Moderators / your MLA's team can change it to **Acknowledged**, **Resolved**, or **Closed**, and you'll get an email + in-app notification at each change.

## Engaging with posts

Every post detail page has these buttons:

| Button | Action |
|---|---|
| ▲ **Upvote** | Toggle your support. Count updates immediately. |
| 💬 **Comment** | Add a comment. Owners get notified. |
| 🔖 **Save** | Bookmark — view all under Profile → Bookmarks. |
| 🔗 **Share** | Copy link, WhatsApp, Twitter/X, or Email. |
| 🚩 **Report** | Flag a post that violates community guidelines. Reason picker: Spam / Abuse / Misinformation / Off-topic / Other. |
| ✏️ **Edit** | Visible only if you authored the post (or you're an admin). |

> 🛡️ **Profanity filter:** the backend rejects posts and comments that contain abusive words (English + Tamil-transliteration list). You'll get a clean error message — no slur slips through.

## Editing or deleting your post

- **Edit:** Click the **Edit** link on your post → change anything (title/body/category/images/anonymous toggle) → **Update post**. Upvotes and comments are preserved.
- **Delete:** Only the post owner or an admin can delete. From the post detail page → ⋯ menu → Delete. Cascade-deletes comments, upvotes, flags, bookmarks, and images.

## Forgot password

1. On the Login page, click **"Forgot password?"** under the password field
2. Enter your email → Submit
3. Check your inbox for a reset link (valid for **30 minutes**)
4. Click the link → enter a new password (twice, must match) → **Reset password**
5. You're redirected to Login. All your existing sessions on every device are revoked, so you log in fresh.

If your account doesn't exist, you'll still see "If an account exists for that email, a reset link has been sent." — for privacy, the app never reveals whether an email is registered.

## Anonymous posting

When creating a post, tick **"Post anonymously"**. The post will:
- Show **"by Anonymous"** instead of your name on the public feed and detail page
- Display a grey **"Anonymous"** badge so viewers know it's intentional
- Still be linkable to you internally (so moderators can act on abuse)

You can flip the toggle off later via Edit.

## Notifications

A 🔔 bell icon appears in the navbar when you're logged in. The badge shows how many unread notifications you have. Polls the backend every 60 seconds. Click to open the dropdown showing the latest 10 notifications.

You get notified when:
- The **status of your post changes** (Open → Acknowledged → Resolved)
- **Someone comments** on your post (unless you commented yourself)

Click any notification to jump to the relevant post.

## Bookmarks

Click the 🔖 button on any post to save it. View all your saved posts at:

**Profile → Bookmarks** (link near the bottom of the profile page)

## Dashboard & analytics

Visit **Dashboard** in the top nav (works without login). Pick a scope from the top-right dropdown:

- **All Tamil Nadu** — statewide stats: total constituencies/posts/resolved, resolution rate, top 10 constituencies leaderboard
- **A specific constituency** — that constituency's open/acknowledged/resolved counts, category breakdown, top 5 posts by upvotes

Each scope shows:
- 4 headline stat cards
- Bar chart: posts by category
- Pie chart: posts by status
- Line chart: posts over the last 30 days
- Top posts (for constituency view) OR Top constituencies leaderboard (for state view)

## Profile & avatar

**Profile** (top-right) lets you:
- Edit your name and phone (email and constituency are immutable for v1)
- **Change photo** — circular avatar uploader. The avatar shows in the navbar and on your posts.
- Click through to **My Posts** and **Bookmarks**
- **Delete my account** (see below)

## Switching language

The navbar has an **EN | தமிழ்** toggle. Click to switch. Selection persists in your browser. Tamil covers all major UI strings and emails fallback to English for now.

## For moderators

If your role is `MODERATOR` (set by an admin via the User Management UI):

- The navbar gains a **Moderation** link
- That page shows all **pending flags** (community-reported posts)
- For each flag, you choose **Approve** (post is deleted) or **Reject** (flag dismissed)

## For admins

If your role is `ADMIN`:

- Navbar gains both **Moderation** and **Users**
- **User Management** page lets you change anyone's role: USER ↔ MODERATOR ↔ ADMIN
- You can edit and delete any user's post via the same controls you'd have on your own

## Account deletion

Profile → red **Delete my account** button → modal asks you to type `DELETE` to confirm. On submit:

- All your posts (and their images), comments, upvotes, flags, bookmarks, notifications are permanently removed
- All your refresh tokens are revoked (logs out every device)
- Your user record itself is deleted
- The screen redirects to the home map

There is no undo. There is no soft-delete for v1.

---

# Part 2 — Developer guide

## Architecture overview

```
                ┌──────────────────────────────────────────┐
                │          Browser (React SPA)             │
                │  ┌────────┬────────┬──────┬───────────┐  │
                │  │  Auth  │  Map   │ Feed │ Dashboard │  │
                │  └────────┴────────┴──────┴───────────┘  │
                └────────────┬─────────────────────────────┘
                             │ HTTPS  JWT Bearer
                             ▼
                ┌──────────────────────────────────────────┐
                │       Spring Boot 3.3 (modular)          │
                │ auth · constituency · post · engagement  │
                │ moderation · analytics · notification    │
                │ admin · user · common                    │
                └──────┬──────────────┬─────────────┬──────┘
                       │              │             │
                       ▼              ▼             ▼
                 ┌──────────┐  ┌────────────┐  ┌────────────────────┐
                 │  MySQL   │  │ Gmail SMTP │  │ postalpincode.in   │
                 │ (Docker) │  │ (OTP mail) │  │ (pincode→district) │
                 └──────────┘  └────────────┘  └────────────────────┘
```

Self-hosted by design: **no Brevo, no Cloudinary, no Auth0**. Only outbound dependencies are Gmail SMTP (your account) and a free government pincode lookup API.

## Project layout

```
civic-tn/
├── README.md                       ← you are here
├── docker-compose.yml              ← MySQL 8 for local dev
├── WHERE_TO_PASTE_API_KEYS.md      ← cheat-sheet for env vars
│
├── backend/                        ← Spring Boot
│   ├── pom.xml
│   ├── .env.example
│   └── src/main/
│       ├── java/com/civictn/platform/
│       │   ├── PlatformApplication.java
│       │   ├── auth/               ← registration, OTP, JWT, BCrypt, password reset
│       │   ├── constituency/       ← 234 constituencies, MLAs, pincode lookup + API fallback
│       │   ├── post/               ← grievances/appreciations, image upload, edit, search
│       │   ├── engagement/         ← upvotes, comments, flags, bookmarks
│       │   ├── moderation/         ← profanity filter, flag queue
│       │   ├── analytics/          ← per-constituency + statewide stats + time series
│       │   ├── notification/       ← in-app + email (SMTP/Noop), notifications table
│       │   ├── admin/              ← user role management
│       │   ├── user/               ← profile, avatar, account delete, bookmarks
│       │   └── common/             ← ApiResponse, ApiException, CORS, RateLimit, WebConfig
│       └── resources/
│           ├── application.properties
│           └── seed/               ← constituencies.csv (234 rows), mlas.csv, pincodes.csv
│
└── frontend/                       ← React + Vite
    ├── package.json
    ├── vite.config.js
    ├── .env.example
    └── src/
        ├── main.jsx + App.jsx
        ├── features/
        │   ├── auth/               ← register, login, OTP, forgot/reset password
        │   ├── map/                ← Leaflet TN map
        │   ├── constituency/       ← feed + filter + search + sort
        │   ├── post/               ← composer, detail, edit, share button, image uploader
        │   ├── engagement/         ← upvote, comment, flag, bookmark buttons
        │   ├── analytics/          ← dashboard, top posts, leaderboard, skeletons
        │   ├── admin/              ← moderation queue, user mgmt
        │   └── profile/            ← profile, avatar, bookmarks page, delete account
        ├── components/             ← shared UI primitives + Navbar/Footer
        ├── context/                ← AuthContext, LanguageContext
        ├── lib/                    ← axios instance, validators, constants
        ├── hooks/                  ← useApi, useDebounce, usePagination
        ├── i18n/                   ← en.json + ta.json
        └── routes/                 ← AppRouter, ProtectedRoute
```

## Prerequisites

| Tool | Version |
|---|---|
| Java | 21 (or newer — tested up to 24) |
| Maven | 3.9+ |
| Node.js | 18+ |
| Docker Desktop | latest |
| MySQL | provided via Docker, no separate install needed |

## Local setup, step by step

### 1. Start MySQL

```bash
cd civic-tn
docker compose up -d
```

Brings up MySQL 8 on `localhost:3306`, db `civic_tn`, user `root`, password `root`. Persists data in a named volume `civic-tn-mysql-data`.

### 2. Configure backend secrets

```bash
cd backend
cp .env.example .env
```

Open `.env` and fill in **at minimum**:

```ini
# Generate with: PowerShell `[Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(48))`
JWT_SECRET=<48 random bytes, base64>

# Gmail SMTP: enable 2FA + generate App Password at https://myaccount.google.com/apppasswords
MAIL_ENABLED=true
MAIL_USERNAME=your.gmail@gmail.com
MAIL_PASSWORD=<16-char Gmail app password, no spaces>
MAIL_FROM_EMAIL=your.gmail@gmail.com
MAIL_PORT=465        # if 587 is blocked by your firewall (corporate networks)
MAIL_STARTTLS=false  # together with port 465 + SSL
MAIL_SSL=true
```

> 💡 **Don't have a Gmail App Password yet?** Leave `MAIL_ENABLED=false`. OTPs print to the backend terminal as `[NOOP-EMAIL][OTP] you@example.com → code=123456` so you can verify accounts locally without any real email.

### 3. Run the backend

```bash
mvn spring-boot:run
```

First boot:
- Hibernate creates all tables (`ddl-auto=update`)
- Seed loader inserts 234 constituencies + 3 sample MLAs + 11 sample pincodes
- Logs `Tomcat started on port 8081` and prints a startup config block

Subsequent boots skip the seed (idempotent — checks row count).

### 4. Configure & run the frontend

```bash
cd ../frontend
cp .env.example .env       # default works for local dev
npm install                # one-time
npm run dev
```

Vite serves on `http://localhost:5173` with a proxy to `localhost:8081/api` for backend calls (avoids CORS in dev).

## Environment variables

### Backend (`backend/.env`)

| Variable | Default | Purpose |
|---|---|---|
| `SERVER_PORT` | `8081` | HTTP port |
| `DB_URL` | local Docker MySQL | JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | `root` / `root` | DB creds |
| `JWT_SECRET` | dev placeholder (replace!) | base64 secret ≥ 32 bytes |
| `JWT_ACCESS_EXPIRY_MIN` | `1440` (24h) | Access token lifetime |
| `JWT_REFRESH_EXPIRY_DAYS` | `30` | Refresh token lifetime; "remember me" → 90 |
| `MAIL_ENABLED` | `false` | Toggle real email sending |
| `MAIL_HOST` / `PORT` / `USERNAME` / `PASSWORD` | Gmail SMTP | JavaMail config |
| `MAIL_STARTTLS` / `MAIL_SSL` | `true` / `false` | Use SSL when STARTTLS port (587) is blocked |
| `MAIL_FROM_EMAIL` / `MAIL_FROM_NAME` | | Sender identity |
| `IMAGE_UPLOAD_DIR` | `./uploads` | Where uploaded images live on disk |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000` | Allowed frontend origins |
| `FRONTEND_BASE_URL` | `http://localhost:5173` | Used in outbound email links |
| `POSTALPINCODE_INSECURE_TLS` | `false` | Set `true` on corporate networks doing TLS interception |

### Frontend (`frontend/.env`)

| Variable | Default |
|---|---|
| `VITE_API_BASE_URL` | `http://localhost:8081/api` |
| `VITE_DEFAULT_LANG` | `en` |

## Running tests

```bash
cd backend
mvn test
```

The test profile uses H2 in MySQL-compat mode — no Docker dependency for the smoke test. Currently includes:
- `PlatformApplicationTests.contextLoads()` — verifies the full Spring context boots, all 11+ JPA repositories detected, security configured.

(Service-layer unit tests are scaffolded — feel free to extend.)

## Backend modules

| Module | Owns |
|---|---|
| `auth` | User entity, registration, OTP, JWT, BCrypt, refresh-token rotation, password reset, security config |
| `constituency` | Constituency / MLA / Pincode entities, seed loader, pincode→constituency resolver (DB + postalpincode.in fallback) |
| `post` | Post + PostImage, create/edit/delete/list (with `?q=`, `?sort=`, filters), local-fs image upload |
| `engagement` | Upvote (toggle), Comment, Flag, Bookmark |
| `moderation` | Profanity filter (assertClean), moderation queue, flag resolution |
| `analytics` | Per-constituency + statewide stats, daily time series, top posts/constituencies |
| `notification` | EmailService interface, SmtpEmailService (JavaMail), NoopEmailService (dev), Notification entity for in-app bell, NotificationService |
| `admin` | User listing + role updates |
| `user` | Profile GET/PATCH, avatar upload, my posts, bookmarks, account deletion |
| `common` | ApiResponse, ApiException, GlobalExceptionHandler, CORS filter, Bucket4j rate limiter, WebConfig (image serving), StartupDiagnostics |

## API reference

Base path: `/api`. All responses follow:

```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "errors": null,
  "timestamp": "2026-05-26T11:00:00Z"
}
```

| Method | Path | Auth | Notes |
|---|---|---|---|
| POST | `/auth/register` | public | Sends OTP + welcome email |
| POST | `/auth/send-otp` | public | Manually re-send OTP |
| POST | `/auth/verify-otp` | public | `{email, otp}` → marks email verified |
| POST | `/auth/login` | public | `{email, password, rememberMe?}` |
| POST | `/auth/refresh` | public | Rotates refresh token |
| POST | `/auth/logout` | auth | Revokes refresh token |
| POST | `/auth/forgot-password` | public | Sends reset link (silent if email unknown) |
| POST | `/auth/reset-password` | public | `{token, password}` |
| GET | `/constituencies` | public | Paginated list of 234 |
| GET | `/constituencies/{id}` | public | Detail w/ current MLA |
| GET | `/constituencies/by-pincode/{pincode}` | public | DB → API fallback |
| GET | `/constituencies/{id}/mla` | public | MLA record |
| GET | `/posts` | public | Query: `constituencyId, status, category, type, q, sort, page, size` |
| GET | `/posts/{id}` | public | Detail incl. images |
| POST | `/posts` | auth | Profanity-checked |
| PUT | `/posts/{id}` | owner / admin | Edit |
| PATCH | `/posts/{id}/status` | MOD / ADMIN | Workflow transition |
| DELETE | `/posts/{id}` | owner / admin | |
| POST | `/posts/upload-image` | auth | multipart/form-data, ≤ 5 MB |
| POST | `/posts/{id}/upvote` | auth | Toggle |
| GET / POST | `/posts/{id}/comments` | public / auth | |
| DELETE | `/posts/comments/{commentId}` | owner / admin | |
| POST | `/posts/{id}/flag` | auth | `{reason}` |
| POST | `/posts/{id}/bookmark` | auth | Toggle |
| GET | `/posts/{id}/bookmark/status` | public (degrades) | `{bookmarked}` |
| GET | `/analytics/state` | public | Statewide stats |
| GET | `/analytics/constituency/{id}` | public | Single-constituency stats |
| GET / PATCH | `/users/me` | auth | Profile |
| GET | `/users/me/posts` | auth | My posts |
| GET | `/users/me/bookmarks` | auth | My bookmarks |
| POST | `/users/me/avatar` | auth | multipart |
| DELETE | `/users/me` | auth | GDPR-style |
| GET | `/users/me/notifications` | auth | Paginated |
| GET | `/users/me/notifications/unread-count` | auth | `{count}` |
| POST | `/users/me/notifications/read-all` | auth | Mark all read |
| GET | `/admin/moderation/queue` | MOD / ADMIN | Pending flags |
| PATCH | `/admin/moderation/flags/{flagId}` | MOD / ADMIN | `{decision: APPROVED/REJECTED}` |
| GET | `/admin/users` | ADMIN | Paginated users |
| PATCH | `/admin/users/{id}/role` | ADMIN | `{role}` |
| GET | `/images/{filename}` | public | Local image storage |

## Database schema

```
users                  ← auth
  id, email (unique), phone, name, password_hash,
  constituency_id (FK), role, email_verified, avatar_url,
  created_at, updated_at

otp_tokens             ← auth (TTL 10 min)
refresh_tokens         ← auth (TTL 30 days default; 90 days with remember-me)
password_reset_tokens  ← auth (TTL 30 min)

constituencies         ← constituency (234 rows seeded)
  id, number (1..234), name, name_tamil, district, region,
  current_mla_id (FK)

mlas                   ← constituency (3 sample rows; replace before prod)
pincodes               ← constituency (~11 sample + API-cached rows)

posts                  ← post
  id, user_id, constituency_id, type, category, title, body, status,
  anonymous, upvote_count, comment_count, created_at, updated_at
  INDEX (constituency_id, created_at DESC)
  INDEX (status, created_at DESC)
post_images            ← post (cascade ALL, orphan removal)

upvotes                ← engagement (UNIQUE(post_id, user_id))
comments               ← engagement
flags                  ← engagement (status: PENDING/APPROVED/REJECTED)
bookmarks              ← engagement (UNIQUE(post_id, user_id))

notifications          ← notification
  id, user_id, type, title, body, link, is_read, created_at
```

## Frontend routes

| Path | Auth | Component |
|---|---|---|
| `/` | public | `MapPage` (Leaflet TN constituency map) |
| `/login` | public | `LoginPage` |
| `/register` | public | `RegisterPage` |
| `/verify-otp` | public (post-register) | `VerifyOtpPage` |
| `/forgot-password` | public | `ForgotPasswordPage` |
| `/reset-password?token=...` | public | `ResetPasswordPage` |
| `/constituencies/:id` | public | `ConstituencyFeedPage` (search + sort + filters) |
| `/constituencies/:id/mla` | public | `MlaProfilePage` |
| `/posts/:id` | public | `PostDetailPage` |
| `/posts/new` | auth | `CreatePostPage` |
| `/posts/:id/edit` | owner/admin | `EditPostPage` |
| `/profile` | auth | `ProfilePage` |
| `/profile/posts` | auth | `MyPostsPage` |
| `/profile/bookmarks` | auth | `BookmarksPage` |
| `/dashboard` | public | `DashboardPage` (state + per-constituency analytics) |
| `/admin/moderation` | MOD/ADMIN | `ModerationQueuePage` |
| `/admin/users` | ADMIN | `AdminUsersPage` |

## Conventions

### Backend

- Constructor injection via Lombok `@RequiredArgsConstructor`. **No** `@Autowired` on fields.
- Entities: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` + `@PrePersist`/`@PreUpdate` for timestamps (`Instant`).
- DTOs: `@Data @Builder @AllArgsConstructor @NoArgsConstructor` + static `from(Entity)` factory.
- Controllers return `ResponseEntity<ApiResponse<T>>`. Use `ApiResponse.success(msg, data)` / `.error(msg)`.
- Pagination wrapper: `PageDto.from(page, mapper)`.
- Throw `ApiException` via static factories (`.badRequest()`, `.notFound()`, `.forbidden()`, `.conflict()`).
- `@Valid` on `@RequestBody`. Jakarta Bean Validation on DTOs.
- `@AuthenticationPrincipal User user` for current user (`JwtAuthFilter` join-fetches the constituency).
- `@PreAuthorize("hasRole(...)")` for role gates.
- `@Slf4j` on services.
- Email failures must **never** roll back business transactions — always wrap in try/catch.

### Frontend

- Functional components + hooks only (ErrorBoundary is the lone class).
- Tailwind for all styling. **No** CSS modules / styled-components.
- All forms via React Hook Form + Yup resolver.
- All API calls via the singleton `api` from `lib/axios.js`. **No** raw fetch.
- All user-facing strings via `t('key')`. Add to **both** `en.json` and `ta.json`.
- Loading → `<Spinner />` or `<SkeletonCard />`. Errors → `<Alert variant="error" />`. Empty → `<EmptyState />`.
- Optimistic updates with rollback on error (upvote, bookmark).
- Keep components ≤ 200 lines.
- ESLint forbids `console.log` in committed code.

## Common dev gotchas (troubleshooting)

| Symptom | Cause | Fix |
|---|---|---|
| `LazyInitializationException` after login | `JwtAuthFilter` not join-fetching | Use `userRepository.findByIdWithConstituency(id)` |
| `403 Forbidden` on all protected requests right after page sits idle | Access token expired; axios saw 403, not 401 | `SecurityConfig` must register `AuthenticationEntryPoint` returning 401 |
| OTP doesn't arrive in Gmail | Spam folder; `MAIL_ENABLED=false`; backend not restarted | Check Spam + restart + look for `SmtpEmailService ACTIVE` banner |
| `.env` values ignored | Spring doesn't auto-load `.env` | `application.properties` already imports it via `spring.config.import=optional:file:./.env[.properties]` — make sure path resolves from your CWD |
| `Pincode X is not mapped` for valid TN pincode | Seed has only 11 rows; API fallback blocked | Either INSERT manually into `pincodes` table or enable `POSTALPINCODE_INSECURE_TLS=true` if on corporate network |
| SMTP `SocketTimeoutException` on port 587 | Corporate firewall blocks STARTTLS port | Switch to `MAIL_PORT=465`, `MAIL_STARTTLS=false`, `MAIL_SSL=true` |
| `Bucket4j` artifact not found at build time | Old artifact name | Use `com.bucket4j:bucket4j_jdk11-core` (works with JDK 17+ too) |
| Image upload returns 413 / connection reset | File > Tomcat multipart limit | Adjust `spring.servlet.multipart.max-file-size` in `application.properties` |
| Frontend sends `code`, backend wants `otp` (or similar) | Agent-coordination drift | Frontend must match backend DTO field names exactly |
| `INFRASTRUCTURE`/`HEALTH`/`SAFETY` rejected by backend | Frontend constants drifted from backend enum | Categories are `ROADS, WATER, HEALTHCARE, EDUCATION, LAW_ORDER, ELECTRICITY, OTHER` — match exactly |

## Deployment notes

The PDD targets free-tier deploy:

| Component | Suggested host |
|---|---|
| Backend JAR | Render (free web service) / Railway |
| Database | Aiven MySQL free tier (1 GB) — but **note**: Aiven discontinued free MySQL; consider Railway MySQL or self-host |
| Frontend | Vercel / Netlify |
| Domain | Namecheap `.in` (~Rs 800/yr) or `*.vercel.app` / `*.onrender.com` |

### Pre-prod checklist

- [ ] Generate a fresh production `JWT_SECRET` (don't reuse dev)
- [ ] Set `POSTALPINCODE_INSECURE_TLS=false`
- [ ] Replace `mlas.csv` with the real current MLA roster from <https://www.tnsec.tn.gov.in>
- [ ] Replace `pincodes.csv` with full ~38k-row TN mapping (or rely on API + DB cache)
- [ ] Replace the constituency centroids placeholder map data in `frontend/src/features/map/data/constituencyCentroids.js` with authoritative GeoJSON (currently only ~20 centroids; rest fall back to TN center)
- [ ] Set up a persistent volume mount for `IMAGE_UPLOAD_DIR` (Render free tier loses uploads on deploy — consider S3-compatible storage later)
- [ ] Reduce `StartupDiagnostics` log level from INFO to DEBUG
- [ ] Run a security review on the trust-all SSL gating

### CI/CD

GitHub Actions free tier (2000 min/mo) is sufficient. Suggested pipeline:
1. Backend: `mvn verify` on every push
2. Frontend: `npm ci && npm run lint && npm run build`
3. Backend deploy on merge to `main`: `mvn -B package` → push container to Render
4. Frontend deploy: Vercel auto-deploys from `main`

## License

MIT (or per your organization's policy). Project content owned by its authors.

---

**Built for Tamil Nadu. 🇮🇳**
