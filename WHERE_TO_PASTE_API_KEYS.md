# 🔑 Where to paste your credentials

Cheat-sheet for filling in `backend/.env` after the first `cp .env.example .env`.

> **Self-hosted by design.** Civic TN does **not** use Cloudinary, Brevo, Auth0, or any other paid SaaS. The only outbound dependencies are: your own Gmail account (SMTP) and the free government postalpincode.in API.

---

## TL;DR — what you must set

| # | Variable in `.env` | What it is | Where it comes from |
|---|---|---|---|
| 1 | `JWT_SECRET` | base64 random secret ≥ 32 bytes | Generate locally (no signup) |
| 2 | `MAIL_USERNAME` | Your Gmail address | Your own |
| 3 | `MAIL_PASSWORD` | 16-char Gmail App Password | Google Account → Security |
| 4 | `MAIL_FROM_EMAIL` | Same Gmail as above | Your own |
| 5 | `MAIL_ENABLED` | Flip to `true` once 2–4 are set | — |

Everything else has working defaults for local development.

---

## 1️⃣ JWT_SECRET — generate locally

Open PowerShell and run **one** of:

```powershell
# PowerShell native:
[Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
```

```bash
# Git Bash / WSL / Mac / Linux:
openssl rand -base64 48
```

You'll get a string like `4xK7Q...long random base64`. Paste it into `.env`:

```ini
JWT_SECRET=4xK7Q...long random base64
```

---

## 2️⃣–4️⃣ Gmail SMTP — generate an App Password

### Step A — Turn on 2-Step Verification

Visit <https://myaccount.google.com/security> and switch **2-Step Verification** to ON (if it isn't already). Quick SMS flow, ~1 minute.

> ⚠️ Without 2-Step Verification, Google hides the App Password generator entirely.

### Step B — Generate the App Password

1. Open <https://myaccount.google.com/apppasswords>
2. App name: `Civic TN`
3. Click **Create**
4. Google shows a yellow popup with a **16-character password** like `abcd efgh ijkl mnop`
5. **Copy it. Remove all spaces** → you now have one 16-char string (`abcdefghijklmnop`)
6. ⚠️ Google shows this ONCE. Close the dialog and you have to regenerate.

### Step C — Paste into `.env`

```ini
MAIL_USERNAME=your.gmail@gmail.com          # the Gmail you generated the password for
MAIL_PASSWORD=abcdefghijklmnop              # the 16-char App Password (NO spaces)
MAIL_FROM_EMAIL=your.gmail@gmail.com        # same Gmail
MAIL_FROM_NAME=Civic TN
MAIL_ENABLED=true                           # flip to true!
```

### If port 587 doesn't work (corporate networks)

Some corporate networks (looking at you, Cognizant) block outbound port 587. Symptom: `SocketTimeoutException` after ~10 seconds. Fix in `.env`:

```ini
MAIL_PORT=465
MAIL_STARTTLS=false
MAIL_SSL=true
```

Gmail accepts both 587 (STARTTLS) and 465 (SSL). If 465 also fails, your network blocks all outbound SMTP — only option then is to switch to a mobile hotspot when testing email, or accept `MAIL_ENABLED=false` for now.

---

## 5️⃣ Corporate network? Toggle TLS trust

If you're on Cognizant / similar corporate network that intercepts HTTPS traffic (replaces certs with their own), the postalpincode.in lookup will fail with `PKIX path building failed`. Add this to `.env`:

```ini
POSTALPINCODE_INSECURE_TLS=true
```

This is **scoped to one API client only** — every other HTTPS call in the app still validates certs normally. Set to `false` in production.

---

## Final `.env` shape

```ini
SERVER_PORT=8081

DB_URL=jdbc:mysql://localhost:3306/civic_tn?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
DB_USERNAME=root
DB_PASSWORD=root

JWT_SECRET=<your base64 secret>
JWT_ACCESS_EXPIRY_MIN=1440          # 24 hours
JWT_REFRESH_EXPIRY_DAYS=30          # remember-me bumps to 90

MAIL_ENABLED=true
MAIL_HOST=smtp.gmail.com
MAIL_PORT=465
MAIL_STARTTLS=false
MAIL_SSL=true
MAIL_USERNAME=your.gmail@gmail.com
MAIL_PASSWORD=<16-char app password>
MAIL_FROM_EMAIL=your.gmail@gmail.com
MAIL_FROM_NAME=Civic TN

IMAGE_UPLOAD_DIR=./uploads

CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000
FRONTEND_BASE_URL=http://localhost:5173

POSTALPINCODE_INSECURE_TLS=true     # set false in production!
```

---

## Verifying it worked

Start the backend:

```bash
cd backend
mvn spring-boot:run
```

Right after `Started PlatformApplication...` you'll see:

```
✅ SmtpEmailService ACTIVE — outbound mail via smtp.gmail.com:465 as your.gmail@gmail.com
==================== CIVIC TN MAIL CONFIG ====================
civic.mail.enabled        = true
MAIL_ENABLED (raw)        = true
civic.mail.from-email     = your.gmail@gmail.com
spring.mail.host          = smtp.gmail.com
spring.mail.port          = 465
spring.mail.username      = your.gmail@gmail.com
=============================================================
```

If you see `⚠️ NoopEmailService ACTIVE` instead — `MAIL_ENABLED` isn't being read. Most common cause: backend was started from a directory where `.env` isn't accessible. Run `mvn spring-boot:run` from `civic-tn/backend/`.

---

## Frontend `.env` (much simpler)

`frontend/.env`:

```ini
VITE_API_BASE_URL=http://localhost:8081/api
VITE_DEFAULT_LANG=en
```

In production, swap to your deployed backend URL. No other secrets on the frontend.

---

## Security follow-up

The Gmail App Password is **scoped** — it can't change your Google password, read non-email Google data, or be used to log into your Google account elsewhere. Still, treat it like a secret:

- Never commit `.env` (already in `.gitignore`)
- After testing, regenerate via <https://myaccount.google.com/apppasswords> if you ever pasted it in chat/Slack/etc.
- Rotate `JWT_SECRET` if you suspect any access-token leakage — all existing tokens are immediately invalidated.

---

## Run the app

```bash
cd civic-tn
docker compose up -d                  # MySQL
( cd backend && mvn spring-boot:run )  # Backend on :8081
( cd frontend && npm install && npm run dev )  # Frontend on :5173
```

Open <http://localhost:5173>, register with pincode `600001`, OTP arrives in Gmail (or the backend terminal if `MAIL_ENABLED=false`). Done. 🚀

For full details see `README.md`.
