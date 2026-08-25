# StockMate Android App

Kotlin + Jetpack Compose client for the StockMate backend. See `../docs/PROJECT_ARCHITECTURE.md`
for the full API contract and `../README.md` for the whole-system picture.

## App overview

A single-activity Compose app for a small shop's inventory: log in, browse the product catalog,
record stock in/out, and (if you're an admin) manage products, categories, and staff accounts.
Everything after login sits behind a persistent bottom nav; screens outside the nav (product
details/form, stock update, categories, staff form) are pushed with their own back button.

## Main features

- Email/password login with a JWT session
- Dashboard: product/stock totals, low-stock list, today's activity, recent transactions
- Product catalog: search, filter by category/status, pagination
- Stock in/out recording with a reason code, plus transaction history
- Category management (admin)
- Staff management — create/edit staff logins, activate/deactivate access (admin)
- Profile screen with logout
- Role-aware navigation: the Staff tab, category/product management entry points, and the
  dashboard's staff-count card only appear for an `ADMIN` login

## Technology stack

| | |
|---|---|
| Language | Kotlin 2.2.10 |
| UI | Jetpack Compose (BOM 2026.02.01, Material 3) |
| DI | Hilt 2.56.2 |
| Networking | Retrofit 2.12.0 + OkHttp 4.12.0, kotlinx.serialization 1.9.0 |
| Navigation | Navigation Compose 2.9.8 |
| Local storage | Jetpack DataStore (Preferences) 1.2.1 |
| Concurrency | Kotlin Coroutines 1.10.2 |
| Build | AGP 8.13.2, compileSdk/targetSdk 37, minSdk 24 |

> AGP is pinned to 8.13.2 rather than a newer 9.x release because Hilt's Gradle plugin doesn't yet
> support AGP 9's API — see the comment in `gradle/libs.versions.toml` if a future Hilt release
> changes that.

## Architecture used

MVVM with a repository layer, following the classic `data` / `domain` / `presentation` split:

- **data** — Retrofit API interfaces + DTOs, `TokenStore` (DataStore-backed), and repository
  implementations that map DTOs to domain models
- **domain** — plain Kotlin models and repository interfaces the presentation layer depends on
- **presentation** — one package per feature; each has a `Screen` composable, a `ViewModel`
  (Hilt-injected, exposing `StateFlow<UiState>`), and a `UiState` data class

Every network call goes through `safeApiCall()`, which turns Retrofit exceptions into an
`ApiResult<T>` (`Success` or a typed `ApiError` — `Http`, `Network`, `ServerUnreachable`, or
`Unknown`) so screens and ViewModels never handle raw exceptions.

## Project/folder structure

```text
com/jibin/stockmate/
├── data/
│   ├── local/          TokenStore (DataStore) — auth token + cached role
│   ├── remote/
│   │   ├── api/         Retrofit interfaces: Auth, User (staff), Product, Category, Stock, Dashboard
│   │   ├── dto/          Request/response models, one subpackage per feature, + shared envelopes
│   │   └── interceptor/  AuthInterceptor — attaches the bearer token to every request
│   └── repository/      *RepositoryImpl — DTO ⇄ domain mapping, wraps calls in safeApiCall
├── domain/
│   ├── model/           Plain Kotlin models: User, StaffMember, Product, Category, StockTransaction, ...
│   └── repository/      Repository interfaces the presentation layer depends on
├── presentation/
│   ├── login, dashboard, products, product_details, product_form,
│   │   stock, stock_update, categories, staff, profile, root
│   │   // each: Screen.kt, ViewModel.kt, UiState.kt
│   └── common/           Shared status colors
├── navigation/           Routes.kt + StockMateNavHost.kt — bottom nav + pushed screens
├── di/                   Hilt modules: NetworkModule, DataStoreModule, RepositoryModule
├── ui/theme/             Color/Theme/Type — brand styling matching the design prototype
└── utils/                ApiResult / ApiError / safeApiCall
```

## Authentication flow

1. `LoginScreen` collects email/password; `LoginViewModel` calls `AuthRepository.login()`.
2. On success, the JWT and the user's role are both saved to `TokenStore` (DataStore).
3. `AuthInterceptor` reads the stored token on every outgoing request and adds
   `Authorization: Bearer <token>`.
4. `RootViewModel` observes `isLoggedIn`/`currentRole` from `TokenStore` at startup and routes to
   Dashboard or Login accordingly, calling `/api/auth/me` once to backfill the role if it's
   missing.
5. A `401` response is mapped to `ApiError.Http(401, ...)` → "Session expired. Please log in
   again."; logging out clears the stored token and role.

There are no refresh tokens — expiry just means logging in again — and no self-registration; every
account either comes from the backend's first-boot admin seed or is created by an admin from the
Staff screen.

## Admin workflow

- Dashboard includes the total-staff count.
- Products screen shows "Add" and "Categories" entry points; product details shows edit/delete.
- Staff tab is visible in the bottom nav — list staff, add a staff login, edit name/email/password,
  toggle a staff account active/inactive.
- All of the above call admin-only backend endpoints; the UI just chooses to show them only to an
  `ADMIN` login.

## Staff-level workflow

- Dashboard shows the same operational metrics, without the staff count.
- Products screen is browse/search/filter only — no "Add" or "Categories" buttons, and product
  details has no edit/delete actions.
- No Staff tab in the bottom nav.
- Can still record stock in/out and view transaction history — that's open to any authenticated
  user on the backend, admin or staff.

The gating is UI-only for convenience (so a staff login never lands on a control that would just
403); the backend enforces the same rules independently via `@PreAuthorize`.

## API integration overview

- `NetworkModule` builds a single Retrofit + OkHttp client, with `AuthInterceptor` for auth and a
  `kotlinx.serialization` converter (`ignoreUnknownKeys = true`, `explicitNulls = false` — tolerant
  of backend fields the app doesn't know about yet).
- Six Retrofit API interfaces (Auth, User/Staff, Product, Category, Stock, Dashboard), one per
  backend feature area.
- Every response is one of three shapes: `ApiEnvelopeDto<T>` (single object), `PagedEnvelopeDto<T>`
  (paginated list), or `ErrorEnvelopeDto` (non-2xx, carries `message`/`errorCode`/`fieldErrors`).
- `safeApiCall()` is the single place that turns a Retrofit call into an `ApiResult<T>` —
  repositories and ViewModels only ever see that, never a thrown exception.

## How to configure the project

The backend address is a hardcoded constant — there's no build-variant or env-var config for it:

```kotlin
// app/src/main/java/com/jibin/stockmate/di/NetworkModule.kt
private const val BASE_URL = "http://192.168.1.11:8080/"
```

Change it to match how you're running the backend:

| Testing on | `BASE_URL` |
|---|---|
| Android emulator | `http://10.0.2.2:8080/` (emulator's alias for the host machine) |
| Physical device | `http://<host-machine-LAN-IP>:8080/` (device and host on the same network; host firewall must allow inbound port 8080) |

## How to install dependencies

No separate install step — open the project in Android Studio (or run any `./gradlew` command
below) and Gradle resolves everything from `gradle/libs.versions.toml` automatically.

## How to run the application

```bash
cd StockMateApp
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Or open `StockMateApp/` in Android Studio and hit Run. Either way, the backend needs to already be
running and reachable at the `BASE_URL` you configured. Log in with the backend's seeded admin
account (`admin@stockmate.local` / `admin1234` by default) or a staff account created from within
the app.
