# StockMate

Inventory and stock management system for a single small shop. An admin maintains a product
catalog and staff list; admins and staff both record stock movements as items come in and go out.

The project has three parts:

```text
StockMate mobile app design/   Original HTML/JS prototype — screens, colors, and flow the Android
                                app was built to match
backend/                       Spring Boot (Kotlin) REST API + MongoDB
StockMateApp/                  Android app (Kotlin + Jetpack Compose)
```

---

## What it does

A user logs in, and depending on their role:

- Browses a product catalog organized by category, with search, filtering, and low-stock/
  out-of-stock indicators
- Records **stock in** / **stock out** transactions against a product (with a reason and optional
  notes), which is the only way a product's quantity ever changes
- Views the transaction history for a product or across the whole catalog
- Sees a dashboard summary: total products, total stock, low-stock count, today's stock changes,
  and recent transactions

Admins additionally manage the product catalog and category list, and manage staff accounts
(create logins, edit them, activate/deactivate access).

---

## Main technologies

| | |
|---|---|
| Backend | Kotlin, Spring Boot 3.5, Spring Security, Spring Data MongoDB, JWT (JJWT) |
| Database | MongoDB |
| Mobile app | Kotlin, Jetpack Compose, Hilt, Retrofit + OkHttp, kotlinx.serialization, Navigation Compose |
| Build tooling | Gradle (Kotlin DSL) for both backend and app |

---

## High-level architecture

```text
Android App (Jetpack Compose)
        |
        | REST API / JSON over HTTP
        | Authorization: Bearer <JWT>
        v
Spring Boot Backend (Kotlin)
        |
        v
MongoDB
```

The app and backend are two independently built/run projects that only talk to each other over
HTTP — there's no shared code or monorepo tooling tying them together.

---

## Backend overview

Kotlin + Spring Boot REST API under `backend/`, organized into the usual layers:

```text
controller   REST endpoints (Auth, User/Staff, Product, Category, Stock, Dashboard)
service      Business rules — stock math, low-stock detection, uniqueness checks
repository   Spring Data MongoDB interfaces
domain       MongoDB document classes (User, Product, Category, StockTransaction)
dto          Request/response models, grouped by feature
security     JWT issuing/validation, Spring Security wiring
config       Mongo config, admin account seeding on first boot
exception    Central error mapping to a consistent JSON error shape
```

Two roles exist, `ADMIN` and `STAFF`, carried as a claim in the JWT and enforced with
`@PreAuthorize` on the backend. Product/category creation, editing, and deletion, and all staff
account management, are admin-only; browsing the catalog, viewing dashboards/history, and
recording stock transactions are open to any authenticated user. A product's `quantity` is never
edited directly — it only changes through an atomic stock-transaction update, and its
low-stock/out-of-stock status is computed on read rather than stored.

There is no self-registration. One `ADMIN` account is seeded automatically the first time the
backend starts; every other login (`STAFF`) is created by an admin through the app.

## Mobile application overview

Kotlin + Jetpack Compose app under `StockMateApp/`, following MVVM with a repository layer and Hilt
for dependency injection. Screens live one-per-feature (login, dashboard, products, stock,
categories, staff, profile, ...), each with its own `Screen` composable, `ViewModel`, and
`UiState`. Retrofit talks to the backend, and every call is normalized into a success/error result
so screens never have to deal with raw exceptions.

The app is role-aware: the bottom navigation, the "Staff" tab, category/product management entry
points, and the dashboard's staff count are all hidden for a `STAFF` login and only shown for
`ADMIN` — the backend enforces the same restrictions independently, so this is purely to keep
staff users from landing on a screen where every action would just fail.

---

## Basic Admin workflow

1. Log in with an admin account.
2. Dashboard shows the full picture, including total staff.
3. Manage the product catalog — add, edit, delete products; organize them into categories.
4. Manage categories — add, edit, delete (blocked if a product still references it).
5. Record stock in/out and review the transaction history.
6. Manage staff — create a staff login, edit name/email/password, activate or deactivate access.
7. View profile, log out.

## Basic Staff workflow

1. Log in with a staff account created by an admin.
2. Dashboard shows the same operational numbers, minus the staff count.
3. Browse the product catalog and categories — read-only, no add/edit/delete controls.
4. Record stock in / stock out against products and view transaction history.
5. View profile, log out.

There's no separate "Staff" tab and no product/category management entry points in this view —
those are admin-only both on screen and on the backend.

---

## How the backend and mobile app communicate

Plain REST over HTTP, JSON in and out. Every response is wrapped in an envelope
(`{"success": true, "data": ...}` or `{"success": false, "message": ..., "errorCode": ...}`), and
list endpoints are paginated. After login the app stores the JWT and attaches it to every
subsequent request as `Authorization: Bearer <token>`. A `401` response means the session expired,
but the app doesn't currently detect this automatically — it just surfaces an inline error, and the
user has to log out manually to clear the stored token and get back to the login screen.

The app's backend address is a hardcoded constant in `NetworkModule.kt` (see below) — there's no
service discovery or per-environment build config.

---

## Prerequisites

- JDK 21+ for the backend
- A MongoDB instance reachable at `mongodb://localhost:27017/stockmate` (default) — e.g.
  ```bash
  docker run -d --name stockmate-mongo -p 27017:27017 mongo:7
  ```
- Android Studio (or the Android SDK + command-line tools) with a device or emulator, for the app

## Steps to run the backend locally

If you already created the `stockmate-mongo` container once (see Prerequisites), start it back up
rather than re-running `docker run`:

```bash
docker start stockmate-mongo
```

Then:

```bash
cd backend
./gradlew bootRun
```

If `java` isn't on your `PATH` but Android Studio is installed, point `JAVA_HOME` at its bundled
JDK first:

```bash
export JAVA_HOME=/snap/android-studio/241/jbr
```

The backend listens on `http://localhost:8080` and, on first boot, seeds one admin account:

- Email: `admin@stockmate.local`
- Password: `admin1234`

## Steps to run the mobile application locally

1. Open the `StockMateApp/` folder in Android Studio and let Gradle sync (or run the commands below
   directly).
2. Point the app at your backend — edit `BASE_URL` in
   `StockMateApp/app/src/main/java/com/jibin/stockmate/di/NetworkModule.kt`:
   - Android emulator: `http://10.0.2.2:8080/`
   - Physical device: `http://<your-machine's-LAN-IP>:8080/` (device and host must be on the same
     network, and the host firewall must allow inbound connections on port 8080)
3. Run it:
   ```bash
   cd StockMateApp
   ./gradlew assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   or just hit Run in Android Studio.
4. Log in with the seeded admin credentials above, or a staff account created from within the app.

## Important environment/configuration requirements

Backend — all optional env vars, defaults shown (`backend/src/main/resources/application.yml`):

```text
MONGODB_URI=mongodb://localhost:27017/stockmate
SERVER_PORT=8080
JWT_SECRET=<32+ byte secret — set a real one before any real deployment>
JWT_EXPIRATION_SECONDS=86400
ADMIN_EMAIL=admin@stockmate.local
ADMIN_PASSWORD=admin1234
ADMIN_NAME=Admin
```

Mobile app — `BASE_URL` in `NetworkModule.kt` is a hardcoded string, not an env var or build
variant, so it has to be edited by hand for your machine/device before building. There's no other
required configuration.

---

## Basic project structure

```text
StockMate/
├── backend/                       Spring Boot API (Kotlin) — see backend/README.md
├── StockMateApp/                  Android app (Kotlin + Compose) — see StockMateApp/README.md
├── StockMate mobile app design/   HTML/JS prototype the app's UI was built to match
└── docs/                          PROJECT_ARCHITECTURE.md (full API/schema reference) and other
                                   design notes
```
