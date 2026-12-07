# Famous Quote

An Android quiz app for the Flat Rock Technology Senior Android Developer test task. The app shows a famous quote and the user guesses who said it, in **Binary** mode (Yes/No to a suggested author) or **Multiple choice** mode (pick 1 of 3 authors).

There is no real backend. A mock API runs inside the real network stack, so the app behaves exactly as it would against a server, and switching to a real server only needs a new base URL.

| | |
|---|---|
| **Login** | `candidate` / `quiz2026` |
| **Min SDK** | 26 (Android 8.0), phone only, portrait and landscape |
| **Language** | Kotlin |
| **UI** | Jetpack Compose, Material 3, Navigation 3 |
| **Architecture** | Clean Architecture (domain, data, presentation) with MVI |
| **Libraries** | Koin, Ktor (OkHttp engine), Room, DataStore, kotlinx.serialization, SplashScreen API |
| **Tests** | JUnit 4, MockK, Turbine, Koin test (360+ unit tests) |

## Screenshots

### Quiz

| Binary | Multiple choice | Results |
|:---:|:---:|:---:|
| <img src="docs/screenshots/quiz_binary.png" width="240" alt="Binary question with Yes and No buttons"> | <img src="docs/screenshots/quiz_multiple_choice.png" width="240" alt="Multiple choice question with A, B and C options"> | <img src="docs/screenshots/quiz_results.png" width="240" alt="Quiz complete with score ring and Start again"> |

### Answer dialog

| Correct | Wrong |
|:---:|:---:|
| <img src="docs/screenshots/answer_correct.png" width="240" alt="Correct answer dialog with green tick"> | <img src="docs/screenshots/answer_wrong.png" width="240" alt="Wrong answer dialog with red cross"> |

### Applied UI

- **Dynamic color (Material You):** on Android 12+ the colors come from the user's wallpaper. Android 8 to 11 falls back to a fixed Material 3 color scheme.
- **Light and dark mode:** every screen, the splash and the app window follow the system setting, with no white flash in dark mode.
- **Splash screen:** quote mark app icon on a wallpaper-colored circle, background matched to the app.
- **Login:** brand header (quote mark, app name, tagline), field icons, show/hide password, red (#F00) error label under each field.
- **Quiz header:** "Quiz" title, "Question X of 10" pill and a progress bar, with the quote in a card.
- **Binary question:** "Is it by **Author?**" with a filled Yes (tick) and an outlined No (cross) button.
- **Multiple choice question:** one tappable card per author with an A / B / C badge.
- **Answer dialog:** green tick and "Correct!" or red cross and "Sorry, you are wrong!", the right author in bold, full-width OK.
- **Results:** animated score ring (for example 3 / 10), a one-line summary and a full-width Start again button.

## Contents

- [Screenshots](#screenshots)
- [Build and run](#build-and-run)
- [CI/CD](#cicd)
- [Requirements coverage](#requirements-coverage)
- [Architecture](#architecture)
- [Key decisions](#key-decisions)
- [How to test](#how-to-test)
- [Trade-offs and known limitations](#trade-offs-and-known-limitations)
- [AI usage](#ai-usage)

## Build and run

```bash
./gradlew :app:installDebug        # build and install the debug app
./gradlew :app:testDebugUnitTest   # run all unit tests, including debug-only ones
./gradlew :app:assembleRelease     # release build with R8
```

Debug builds include two testing tools (see [How to test](#how-to-test)). Release builds do not contain them.

## CI/CD

GitHub Actions builds, tests and releases the app. Workflows live in `.github/workflows`.

### Branch flow

```mermaid
flowchart LR
    F[feature branch] -->|merge + push| D[development]
    D -->|pull request| M[main]
    D -.-> CI[CI: unit tests + debug build]
    M -.-> R[Release: signed APK on GitHub Releases]
```

- **Feature branches** (`feat/*`, `fix/*`, `ci/*`) are merged into `development`.
- **`development` → `main`** only through a pull request.
- **`main` is locked:** pull request required, the CI `build` check must pass and the branch must be up to date, comments must be resolved, no force pushes or deletion. The rules apply to admins too, so only the repo owner (`amalskr`) can merge, and only through a pull request.

### Workflows

| Workflow | Runs on | What it does |
|---|---|---|
| **CI** (`ci.yml`) | Every pull request, every push to `development` | Unit tests and a debug build. Its `build` job is the required check for `main`. |
| **Release** (`release.yml`) | Push to `main` (after a merge), or by hand | Waits for approval, builds a signed release APK, verifies the signature and publishes a GitHub Release with the APK attached. |

### Release

1. Merge the pull request `development` → `main` (CI must be green).
2. The Release workflow starts and waits on the **`production`** environment. Only `amalskr` can approve it (Actions → the run → **Review deployments** → **Approve**). Only protected branches (`main`) can deploy.
3. The workflow sets the version automatically, builds and signs the APK, and publishes it under **Releases** as `famous-quote-v<version>.apk` with generated release notes.

**Versioning:** `versionCode` is the workflow run number and `versionName` is `1.0.<run number>` (tag `v1.0.<run number>`). CI passes them as Gradle properties (`-PversionCode`, `-PversionName`); local builds use `1` / `1.0`. To start a new minor or major line, change `BASE_VERSION` in `release.yml`.

**Signing:** the production keystore is not in Git (`*.jks` and `*.keystore` are ignored). It is stored as secrets on the `production` environment (`RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`), so only an approved release job can read it. `app/build.gradle.kts` reads the key from environment variables; without them a local `assembleRelease` builds an unsigned APK. The keystore and its password must be backed up outside the repo: without them no update can be signed.

### Next: planned CI/CD

The next step moves releases to the usual Android channels:

```mermaid
flowchart LR
    F[feature branch] -->|merge + push| D[development]
    D -->|auto| FAD[Test build → Firebase App Distribution]
    D -->|pull request| M[main]
    M -->|approve| P[Production build → Google Play internal testing]
```

1. **Feature branch → `development` (push): test build to Firebase App Distribution.**
   - Build a debug or staging APK and upload it to Firebase App Distribution for the testers group, with the commit messages as release notes.
   - Needs: a Firebase project with the Android app added, a service account with the *Firebase App Distribution Admin* role, and secrets for the Firebase app ID and the service account key.
2. **`development` → `main` (push): production build to the Google Play internal testing track.**
   - Build a signed release **App Bundle** (`bundleRelease`, `.aab`) instead of an APK and upload it to the **internal** track, keeping the `production` approval step.
   - Needs: a Google Play Console app, Play App Signing enabled (the current keystore becomes the upload key), the first bundle uploaded by hand in Play Console, and a Google Cloud service account with release permissions in Play Console, stored as a secret.
   - `versionCode` must always go up across all tracks, so both workflows will share one version source.

## Requirements coverage

### Technical requirements

| Requirement | Status | Where / how |
|---|---|---|
| Latest Android technologies | ✅ | Compose, Material 3, Navigation 3, Kotlin coroutines and Flow, SplashScreen API |
| MVI in the presentation layer | ✅ | Each screen has a `Contract` (State, Intent, Effect) and a ViewModel with `onIntent()` |
| Clean Architecture with clear boundaries | ✅ | `domain`, `data`, `presentation` packages; dependencies point inward |
| Domain layer has no Android dependencies | ✅ | `DomainLayerTest` fails the build if `domain` imports Android, AndroidX, Ktor, OkHttp, Koin or serialization |
| Mock API data cached in a local database (offline-first) | ✅ | Quotes synced into Room; the quiz only reads from Room |
| Android 8.0+, phone only, portrait and landscape | ✅ | `minSdk = 26`; every screen scrolls and works in landscape |

### API and mock behaviour

| Requirement | Status | Where / how |
|---|---|---|
| Mock inside the app, behind the real network stack | ✅ | `MockInterceptor` inside the OkHttp engine used by Ktor |
| Real server needs only a new base URL | ✅ | `BASE_URL` in `app/build.gradle.kts`; other hosts go to the real network |
| `POST /auth/login`, `POST /auth/refresh`, `GET /auth/me`, `GET /quotes?limit=&skip=` | ✅ | `MockAuthApi`, `MockQuotesApi` |
| At least 100 quotes, bundled | ✅ | 115 quotes in `assets/quotes.json` |
| One valid user, anything else 401 | ✅ | `candidate` / `quiz2026` in `MockUsers` |
| Access token expires after 1 minute; missing or expired token returns 401 | ✅ | `MockTokenStore`, `BearerCheck` |
| Every call takes 300 to 1500 ms | ✅ | Random delay in `MockInterceptor` |
| About 10% of calls fail with 500 | ✅ | Random failure in `MockInterceptor` |
| Debug-only switch simulates no connection | ✅ | `NoConnectionInterceptor` in `src/debug` |

### App behaviour

| Requirement | Status | Where / how |
|---|---|---|
| Download all quotes and store them locally | ✅ | `QuoteRepositoryImpl.syncQuotes()` pages through `/quotes` into Room |
| App always reads quotes from the local database | ✅ | `QuizEngine` reads through `QuoteRepository` (Room only) |
| Quiz works fully offline after the first sync | ✅ | A `quotes_synced` flag marks a completed sync; later launches skip the network |
| First launch without connection: clear error with Retry | ✅ | Quiz tab error state with Retry |
| Expired access token refreshed silently | ✅ | Ktor `Auth` plugin; one shared refresh for parallel calls |
| Refresh fails: user is logged out | ✅ | A 401 from `/auth/refresh` clears tokens and emits `SessionExpired` |
| Meaningful messages for no connection, wrong credentials, server errors | ✅ | `DomainError` mapped in `data`; strings per screen |
| Domain layer has no knowledge of HTTP | ✅ | HTTP status codes and `IOException`s mapped to `DomainError` in `data` |
| Store tokens securely | ✅ | AES-256-GCM with an Android Keystore key, stored in DataStore, excluded from backup |

### Splash and Login

| Requirement | Status | Where / how |
|---|---|---|
| Splash stays until the session check finishes | ✅ | `setKeepOnScreenCondition` bound to `SplashViewModel` state |
| Login on first start and after logout | ✅ | Root navigation |
| Logged-in user goes straight to the main screen | ✅ | Stored session checked on splash |
| Fields with matching hints and red (#F00) error labels, hidden by default | ✅ | `LoginScreen`, `FieldErrorRed = #FF0000` |
| Validate on submit; error hides when the field is edited | ✅ | `LoginViewModel` |
| Typed input survives process death | ⚠️ Partly | Username is kept in `SavedStateHandle`; the password is deliberately not saved (see [Trade-offs](#trade-offs-and-known-limitations)) |
| Repeated taps on Login trigger a single login | ✅ | `isLoading` guard in the ViewModel |

### Quiz tab

| Requirement | Status | Where / how |
|---|---|---|
| 10 quotes per session, no repeats | ✅ | `QuizEngine.startSession()` |
| Binary and Multiple choice modes | ✅ | `BinaryQuestion`, `MultipleChoiceQuestion` |
| Exact dialog texts, OK shows the next question | ✅ | "Correct! The right answer is: …" / "Sorry, you are wrong! The right answer is: …" |
| Fast repeated taps register one answer | ✅ | ViewModel guards for answers and OK; tested |
| Progress and open dialog survive rotation and process death | ✅ | Full session saved as JSON in `SavedStateHandle` |
| Results screen with score and Start again | ✅ | `QuizResults` |

### Settings and Profile

| Requirement | Status | Where / how |
|---|---|---|
| One switch between Binary and Multiple choice | ✅ | `SettingsScreen` |
| Mode persists across launches | ✅ | `SettingsRepository` (DataStore) |
| Read-only profile from the API | ✅ | `GET /auth/me` via `ProfileRepository` |
| Sessions played and best score | ✅ | `StatsRepository` (DataStore), live on Profile |
| Logout with a confirmation step | ✅ | Confirmation dialog on Profile |

### Behaviour across tabs

| Requirement | Status | Where / how |
|---|---|---|
| Changing the mode restarts the quiz session | ✅ | Settings emits `QuizRestarted`; Quiz starts a new session with the saved mode |
| "New quiz started" snackbar once, on the current tab | ✅ | Snackbar host in Home, sent as a one-shot Effect |
| Snackbar does not repeat after rotation or on returning to a tab | ✅ | Effect through a `Channel`, not state |
| Profile badge after a completed session, until the user opens Profile | ✅ | `BadgeRepository` (DataStore); cleared when Profile opens, also after process death |
| Logout or failed refresh: Login with an empty back stack, quiz discarded | ✅ | Root navigation clears the back stack; Quiz drops its own progress on the event |
| Logging in again starts clean | ✅ | Quiz progress and badge cleared on `Logout` / `SessionExpired` |
| Independent parts react to logout and restart without depending on each other | ✅ | `AppEventBus` (see [App events](#app-events)) |

### Deliverables

| Requirement | Status |
|---|---|
| Source code in a Git repository | ✅ |
| README describing the architecture and key decisions | ✅ |

## Architecture

One `:app` module, with Clean Architecture layers as packages:

```
com.flatrocktech.famousquote
├── domain        Pure Kotlin: models, repository interfaces, QuizEngine, AppEventBus, DomainError
├── data          Repository implementations, Ktor client, mock API, Room, DataStore, token storage
├── presentation  Compose screens, one Contract + ViewModel per screen, navigation, theme
└── di            Koin modules (network, data, domain, presentation, build type)
```

Dependencies point inward: `presentation → domain ← data`.

### Presentation: MVI

Each screen has a `Contract` file:

- **State:** one immutable data class, exposed as a `StateFlow`
- **Intent:** a sealed interface of user actions, handled by `ViewModel.onIntent()`
- **Effect:** one-shot UI events (toast, snackbar) sent through a `Channel`, only on screens that need them

### Data flow (offline-first)

```
QuizViewModel ──> QuoteRepository.syncQuotes() ──> GET /quotes (paged) ──> Room
      │
      └─────────> QuizEngine.startSession() ─────> QuoteRepository ──> Room
```

- After login, quotes are downloaded once, 30 per page, and each page is saved to Room as it arrives.
- A `quotes_synced` flag records a completed sync, because Room alone cannot tell a full download from a partial one.
- The quiz only reads from Room.

### Network and mock API

```
Ktor HttpClient
 └── OkHttp engine
      ├── NoConnectionInterceptor    (debug only)
      ├── ExpireSessionInterceptor   (debug only)
      └── MockInterceptor            (answers requests to mock.famousquote.app)
```

### Auth and tokens

- Ktor's `Auth` plugin adds the Bearer token. On a 401 it refreshes once, shares that refresh between parallel calls, and retries the request.
- Refresh tokens last 7 days and rotate on every refresh.
- Only a 401 from `/auth/refresh` ends the session. A server error or a lost connection keeps the tokens for the next try, so a user is never logged out for being offline.
- Tokens are encrypted with AES-256-GCM using an Android Keystore key and saved in their own DataStore file, which is excluded from backup and device transfer. If a token cannot be decrypted, it is cleared and the user logs in again.

### Local storage

| File | Content | Backed up |
|---|---|---|
| `auth_tokens` (DataStore) | Encrypted access and refresh tokens | No |
| `app_prefs` (DataStore) | Sync flag, quiz mode, sessions played, best score, Profile badge | Yes |
| Room database | Quotes | Yes |

Each repository owns only its own keys in `app_prefs` and never clears the whole file.

### App events

`AppEventBus` is a `SharedFlow`. Features react to events instead of holding references to each other.

| Event | Sent by | Handled by |
|---|---|---|
| `Logout` | Profile | Root navigation (Login, empty back stack), Quiz (drops progress), `SessionEndListener` (clears badge) |
| `SessionExpired` | Token refresh | Same as `Logout` |
| `QuizRestarted` | Settings, when the mode changes | Quiz (new session), Home (snackbar on the open tab) |
| `QuizCompleted` | Quiz | Home (sets the Profile badge) |

`SessionEndListener` is app-scoped, so the badge is cleared even if navigation destroys the Home screen before it receives the event.

### Surviving rotation and process death

| Part | How |
|---|---|
| Navigation | Navigation 3 back stack saved with `rememberNavBackStack` |
| Home | Selected tab in `SavedStateHandle` |
| Login | Username in `SavedStateHandle` |
| Quiz | Full session (questions, index, score, open dialog) saved as JSON in `SavedStateHandle` |
| Settings, stats, badge | DataStore |

## Key decisions

- **One module, layers as packages.** The app is small, so Gradle modules would add setup without much benefit. `DomainLayerTest` enforces the domain boundary instead.
- **No use cases.** ViewModels call domain repository interfaces directly. The real business logic, building and scoring a quiz, lives in `QuizEngine`. Pass-through use cases would add files without behaviour.
- **MVI without a base class.** Every screen follows the same State / Intent / Effect shape. A base class would mostly hide which screens use Effects.
- **Mock inside OkHttp, not a fake repository.** Serialization, the Bearer header, token refresh, error mapping and timeouts all run for real. Only the server is simulated.
- **Errors mapped in `data`.** `domain` and `presentation` know nothing about HTTP.
- **Event bus for cross-feature reactions.** Logout, session expiry, mode changes and quiz completion affect several screens. One bus keeps them independent and testable on their own.
- **Koin over Hilt.** Plain Kotlin DSL and no annotation processing. `KoinModulesTest` checks the dependency graph at test time.
- **Debug tools through source sets.** Debug tools live in `src/debug`; `src/release` has empty versions, so release builds contain none of that code.
- **Two DataStore files.** Tokens are separate so they can be excluded from backup and cleared alone; everything else shares `app_prefs`.

## How to test

### Debug tools

Debug builds have two tools in the **Debug** card on the Settings tab. The no connection switch is also under the Login button.

| Tool | What it does |
|---|---|
| **Simulate no connection** | Every mock API call fails like a real network loss. In memory only, off after a restart. |
| **Expire session** | The next authorized call and the following refresh both get a 401, so the real refresh failure path runs and the user is logged out. |

### Manual test cases

| # | Scenario | Steps | Expected result |
|---|---|---|---|
| 1 | Valid login | Log in with `candidate` / `quiz2026` | Main screen opens, quotes download, quiz starts |
| 2 | Wrong credentials | Log in with any other values | "Wrong username or password" |
| 3 | Field validation | Tap Login with empty fields, then type in one | Red error under each empty field; it hides when that field is edited |
| 4 | Session kept | Log in, close and reopen the app | Main screen opens without Login |
| 5 | Binary quiz | Answer 10 questions with Yes/No | Correct/wrong dialog after each, then results with score and Start again |
| 6 | Multiple choice | Switch the mode in Settings, answer 10 questions | 3 options per question; snackbar "New quiz started" once |
| 7 | Snackbar once | After changing mode, rotate or switch tabs | Snackbar does not appear again |
| 8 | Fast taps | Tap answers or OK quickly several times | Only one answer counts; no question is skipped |
| 9 | Rotation and process death | Open an answer dialog, rotate; then enable "Don't keep activities" and return to the app | Same question with the dialog still open |
| 10 | Stats and badge | Finish a quiz | Profile tab shows a badge; opening Profile clears it; sessions played and best score update |
| 11 | Silent refresh | Use the app for over 1 minute | No logout; the token refreshes in the background |
| 12 | Login offline | Fresh install, switch on Simulate no connection, log in | "No internet connection" |
| 13 | First sync offline | Fresh install, log in, turn the switch on in Settings while quotes download | Error with Retry; switch off and tap Retry, the quiz starts |
| 14 | Quiz offline | After the first sync, switch on | A full quiz works from the local database |
| 15 | Offline is not logout | Switch on, wait over 1 minute, open Profile | Error with Retry, still logged in |
| 16 | Session expiry | Tap **Expire session** in Settings | Back on Login; back press closes the app (empty back stack) |
| 17 | Login again starts clean | Log in after 16 | Fresh quiz at question 1, no badge |
| 18 | Logout | Profile, Log out, confirm | Login with an empty back stack; quiz in progress discarded |
| 19 | Release build | Install a release build | No debug tools anywhere |

### Automated tests

```bash
./gradlew :app:testDebugUnitTest
```

| Area | Examples |
|---|---|
| Architecture | `DomainLayerTest` (domain boundary), `KoinModulesTest` (dependency graph) |
| Mock API | Credentials, token expiry, Bearer checks, paging, delay and failure behaviour |
| Network | Silent refresh with parallel calls, rejected refresh, error mapping, no connection, session expiry on the real stack |
| Data | Repositories with real DataStore files and in-memory Room/DAO doubles, token encryption |
| Domain | `QuizEngine` (10 quotes, no repeats, question building), `Question`, `QuizSession` |
| Presentation | Every ViewModel: intents, state, effects, double taps, process death restore, event reactions |

## Trade-offs and known limitations

- **The password is not saved for process death.** The task asks for typed input to survive process death. The username does; the password is deliberately left out so it is never written to the saved instance state. This is a security choice over the requirement.
- **No automatic retry for failed quote pages.** A random 500 during the first sync shows an error with Retry. With 4 pages and a 10% failure rate, this happens on roughly a third of first launches. A production app would retry transient server errors before showing an error.
- **Quotes are synced once.** New or changed quotes on the server are never fetched again. A real backend would need a refresh policy (a version number or a time to live).
- **A failed sync restarts from the first page.** Saved pages stay in Room (upserts make re-downloading safe), but Retry downloads them again instead of resuming.
- **The event bus does not replay events.** One-shot events like the snackbar must not repeat. Anything that must be remembered (stats, mode, badge, tokens) is stored.
- **Tokens are encrypted by hand.** `EncryptedSharedPreferences` is deprecated. The custom `TokenCipher` is small and tested, but the project owns it.
- **The mock runs in the release build.** This keeps the app usable without a backend. A production app would remove `MockInterceptor` from release or use a build flavor.
- **Stats survive logout.** "Starts clean" covers the quiz, badge and snackbar. Sessions played and best score are history and are kept.
- **No migration for local data.** The app is not released, so storage changes do not migrate old files.

## AI usage

This project was built with help from an AI coding assistant (Claude Code).

- **Checked, not trusted.** Behaviour was confirmed with unit tests and on an emulator. Tricky areas (token refresh with parallel calls, process death, the R8 release crash, offline and session expiry) were also tested by hand.
- **Full Mock API.** The assistant proposed options and trade-offs.
