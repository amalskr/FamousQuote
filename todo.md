# Famous Quote Quiz: TODO

## Rules
- Single `:app` module, Clean Architecture by package: `domain`, `data`, `presentation`, `di`
- `domain` has no Android dependencies (checked by `DomainLayerTest`)
- `domain` has no HTTP knowledge (errors mapped in `data`)
- Stack: Jetpack Compose, Navigation 3, Koin, Ktor, Room, DataStore, Coil
- Tests: JUnit and MockK
- No use cases: ViewModels call repository interfaces from `domain` directly
- Presentation uses simple MVI: per screen `Contract` (State, Intent, Effect only when needed), plain ViewModel with `onIntent`
- UI always reads quotes from Room (offline first)
- Mock API sits behind the real network stack, only base URL changes for a real server
- Tokens stored securely
- Android 8.0 (API 26)+, phone only, portrait and landscape
- State survives rotation and process death
- Independent parts react to logout and restart through events, not direct references
- Keep commits small, one logical change each
- Commit message format: `<area>: <Message>`, no space before the colon (see CLAUDE.md)
- Never add Co-Authored-By or any AI attribution to commits
- Ask Amal before every commit
- Add comments only to important main functions, short and simple

## 1. Project setup, Clean Architecture, MVI
- [x] Create Git repo and Android project (Kotlin, Compose, Material 3)
- [x] Set up version catalog and dependencies (Koin, Ktor, Room, DataStore, Navigation 3, Coil, JUnit, MockK)
- [x] Set up Koin (Application, base modules)
- [ ] Create MVI base (State, Intent, Effect, base ViewModel)

## 2. Splash screen
- [x] Add SplashScreen API
- [x] Keep splash until session check finishes
- [x] Session check reads stored tokens (valid session = refresh token saved) (after #4 token storage)
- [x] Route to Login or Main based on session

## 3. Home screen with tabs and empty screens
- [x] Set up root navigation (Login, Main)
- [x] Create Main screen with bottom bar
- [x] Add empty Quiz tab
- [x] Add empty Settings tab
- [x] Add empty Profile tab

## 4. Login and session (Auth)
### Network and mock base
- [x] Ktor `HttpClient` (OkHttp engine, JSON, logging in debug) in Koin
- [x] Base URL in `BuildConfig`, the only thing to change for a real server
- [x] Mock OkHttp interceptor added to the client, routes by method and path, 404 for unknown
- [x] Random delay 300 to 1500 ms on every call
- [x] About 10% of calls fail with 500
- [x] Debug only no connection flag (interceptor throws `IOException`), switch UI in #7
- [x] Map HTTP status and IO exceptions to domain errors in `data` (no connection, wrong credentials, server error, unknown)
### Mock auth API
- [x] Mock user `candidate` / `quiz2026` (id, username, email, first name, last name)
- [x] Mock token store: issue access token (expires after 1 minute) and refresh token
- [x] Auth DTOs: login request/response, refresh request/response, user
- [x] `POST /auth/login`: valid user returns user, access token, refresh token; anything else 401
- [x] `POST /auth/refresh`: valid refresh token returns new access and refresh token; others 401
- [x] Bearer check helper: missing or expired access token returns 401
- [x] `POST /auth/logout` with Bearer check: 204, missing or expired token 401
- [x] Mock tests: login success, wrong credentials 401, token expiry, refresh
### Domain
- [x] Domain errors (no HTTP types) and `User` model
- [x] `AuthRepository` interface (login, logout, isLoggedIn)
- [x] ViewModels call repositories directly (no use cases)
### Data
- [x] Secure token storage (DataStore encrypted with Android Keystore)
- [x] `AuthRepositoryImpl`: call `/auth/login`, save tokens
- [x] Add Bearer token to requests (Ktor Auth plugin)
- [x] Silent token refresh, user does not notice (single refresh for parallel calls)
- [x] Refresh fails: clear tokens and emit `SessionExpired` event
### Login screen
- [x] Login route in root navigation
- [x] Login contract and ViewModel (State, Intent, Effect)
- [x] Username and password fields with matching hints, password masked
- [x] Red (#F00) error label below each field, hidden by default
- [x] Validate on submit: both fields non-empty
- [x] Hide a field's error as soon as that field is edited
- [x] Save typed input in `SavedStateHandle` for process death (username only, password never saved)
- [x] Loading state, repeated taps trigger one login
- [x] Error messages: no connection, wrong credentials, server error (toast)
### Navigation and session
- [x] Show Login on first start
- [x] Login success opens Main and clears back stack
- [x] Logged in user skips Login on next launch (with #2 session check)
### Logout behaviour
- [x] App event bus in `domain/event` (Logout, SessionExpired, QuizRestarted, QuizCompleted)
- [x] Logout calls `/auth/logout` (best effort) and always clears tokens, even offline
- [x] Logout or failed refresh returns to Login with empty back stack
- [ ] Login again starts clean (no old quiz, badge or snackbar)

## 5. Tab 3: Profile
### Mock profile API
- [x] `GET /auth/me` with Bearer check: returns user
- [x] Mock test: user returned, 401 without token
### Profile
- [x] `ProfileRepository`
- [x] Profile contract and ViewModel
- [x] Show username, email, first and last name with loading and error
- [x] `StatsRepository` (DataStore): sessions played and best score
- [x] Show sessions played and best score (0 until quizzes are played in #6)
- [x] Logout button with confirmation dialog (emits `Logout`)
### Badge
- [ ] Badge on Profile tab after `QuizCompleted` (event sent from #6 Quiz)
- [ ] Clear badge when Profile tab opens, badge survives process death
- [ ] Badge cleared on logout
### Tests
- [ ] Profile ViewModel: load, error, logout confirmation
- [ ] Badge: shown after session, cleared on open

## 6. Tab 1: Quiz
### Mock quotes API
- [x] Bundle 100+ quotes as JSON in assets (`id`, `quote`, `author`)
- [x] Quotes DTOs: quote, quotes page (quotes, total, skip, limit)
- [x] `GET /quotes?limit=&skip=` with Bearer check: returns paged quotes
- [x] Mock tests: paging, 401 without token
### Local data and sync (offline first)
- [x] Room: quote entity, DAO, database
- [x] `QuoteRepository`: download all pages from `/quotes` into Room
- [x] Sync after login when Room is empty, skip when already synced
- [ ] Failed page (500, no connection) stops sync safely, Retry continues
- [x] First launch without connection: clear error with Retry
- [x] Quiz reads quotes only from Room, works fully offline after first sync
### Quiz logic (domain)
- [x] Quiz models: question, answer options, session, result
- [x] Start session with 10 random quotes, no repeats
- [x] Binary mode question: quote with an author, Yes/No if author is correct
- [x] Multiple choice question: 3 authors, 1 correct
- [x] Score answers and finish after 10 questions
### Quiz screen
- [x] Quiz contract and ViewModel (State, Intent, Effect)
- [x] Question UI for Binary mode
- [x] Question UI for Multiple choice mode
- [x] Correct and wrong answer dialogs
- [x] OK shows next question
- [x] Fast repeated taps register one answer
- [x] Save progress and open dialog for process death
- [x] Results screen with score and Start again
- [x] Save sessions played and best score (`StatsRepository` from #5)
- [x] Session complete emits `QuizCompleted` event
### Session events
- [x] Quiz discards progress on `Logout` and `SessionExpired`
- [x] Quiz restarts on `QuizRestarted`

## 7. Tab 2: Settings
- [x] Settings contract and ViewModel
- [x] Binary / Multiple choice switch
### Persist mode across launches (DataStore)
- [x] `SettingsRepository` in `domain`, `SettingsRepositoryImpl` with DataStore (Binary until a mode is saved)
- [x] Settings state comes from `SettingsRepository.quizMode()`
- [x] `SelectMode` saves the mode right away (no saving on leave, survives process death)
- [x] Quiz reads the saved mode when it starts a session
### Changing mode emits `QuizRestarted`
- [x] Emit `QuizRestarted` only when the new mode differs from the saved one (quiz restarts right away, while still on Settings)
### Snackbar
- [x] Show "New quiz started" snackbar once on whichever tab is open
- [x] Snackbar does not repeat after rotation or returning to a tab
### Debug
- [x] Debug only: no connection switch
### Tests
- [x] Repository: Binary by default, saved mode read back
- [x] Settings: selecting a new mode saves it and emits `QuizRestarted` once
- [x] Settings: selecting the same mode neither saves nor emits
- [x] Settings: saved mode shown after a new ViewModel (process death)
- [x] Quiz: new session uses the saved mode
- [x] Snackbar shown once

## 8. Improvements
- [ ] Test rotation, process death and API 26
- [x] Release build with R8 works
- [ ] README (architecture, key decisions, trade offs, AI note)
