# Famous Quote Quiz: TODO

## Rules
- Single `:app` module, Clean Architecture by package: `domain`, `data`, `presentation`, `di`
- `domain` has no Android dependencies (checked by `DomainLayerTest`)
- `domain` has no HTTP knowledge (errors mapped in `data`)
- Stack: Jetpack Compose, Navigation 3, Koin, Ktor, Room, DataStore, Coil
- Tests: JUnit and MockK
- Presentation layer uses MVI
- UI always reads quotes from Room (offline first)
- Mock API sits behind the real network stack, only base URL changes for a real server
- Tokens stored securely
- Android 8.0 (API 26)+, phone only, portrait and landscape
- State survives rotation and process death
- Independent parts react to logout and restart through events, not direct references
- Keep commits small, one logical change each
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
- [ ] Route to Login or Main based on session

## 3. Home screen with tabs and empty screens
- [ ] Set up root navigation (Login, Main)
- [x] Create Main screen with bottom bar
- [x] Add empty Quiz tab
- [x] Add empty Settings tab
- [x] Add empty Profile tab

## 4. Mock API setup
- [ ] Bundle 100+ quotes as JSON
- [ ] Create mock interceptor
- [ ] `POST /auth/login`
- [ ] `POST /auth/refresh`
- [ ] `GET /auth/me`
- [ ] `GET /quotes?limit=&skip=`
- [ ] Valid user `candidate` / `quiz2026`, others return 401
- [ ] Access token expires after 1 minute
- [ ] Random delay 300 to 1500 ms
- [ ] 10% random 500 errors
- [ ] Debug only no connection switch

## 5. Tab 1: Quiz
- [ ] Sync all quotes into Room
- [ ] Start session with 10 quotes, no repeats
- [ ] Binary mode (Yes/No)
- [ ] Multiple choice mode (3 options, 1 correct)
- [ ] Correct and wrong answer dialogs
- [ ] OK shows next question
- [ ] Fast repeated taps register one answer
- [ ] Save progress and open dialog for process death
- [ ] Results screen with score and Start again
- [ ] Save sessions played and best score

## 6. Auth
- [ ] Login screen fields with hints
- [ ] Red (#F00) error labels, hidden by default
- [ ] Validate on submit, hide error on edit
- [ ] Save typed input for process death
- [ ] Repeated taps trigger one login
- [ ] Secure token storage
- [ ] Add Bearer token to requests
- [ ] Silent token refresh (single refresh for parallel calls)
- [ ] Log out when refresh fails
- [ ] Logout clears tokens and quiz progress
- [ ] Return to Login with empty back stack
- [ ] Logged in user skips Login on next launch
- [ ] Error messages: no connection, wrong credentials, server error

## 7. Tab 3: Profile
- [ ] Load profile from `/auth/me`
- [ ] Show sessions played and best score
- [ ] Logout button with confirmation
- [ ] Badge after completed session, cleared on open

## 8. Tab 2: Settings
- [ ] Binary / Multiple choice switch
- [ ] Persist mode across launches
- [ ] Changing mode restarts quiz
- [ ] Show "New quiz started" snackbar once on current tab
- [ ] Snackbar does not repeat after rotation or tab change

## 9. Improvements
- [ ] First launch without connection: error with Retry
- [ ] App event bus for logout and session restart
- [ ] Login again starts clean
- [ ] Apply wireframes
- [ ] Unit tests (use cases, ViewModels, token refresh, mock API)
- [ ] Test rotation, process death and API 26
- [ ] Release build with R8 works
- [ ] README (architecture, key decisions, trade offs, AI note)
- [ ] Push repo and email Kameliya
