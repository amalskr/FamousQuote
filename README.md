# Famous Quote Quiz

## How to test offline

Debug builds have a **Simulate no connection** switch. While it is on, every call to the mock API fails like a real network loss (`UnknownHostException`, shown as "No internet connection"). The switch is in memory only, so it is off again after the app restarts. Release builds do not contain it.

Where to find it:
- **Login screen**, under the Login button: test login and first launch errors before logging in.
- **Settings tab**, in the **Debug** section below Quiz mode.

Both switches change the same flag.

Steps:
1. **Login offline:** fresh install, switch on, log in (`amal` / `2026`). A "No internet connection" message shows.
2. **First sync offline:** fresh install, switch off, log in, then quickly turn the switch on in Settings while quotes download. The Quiz tab shows an error with Retry. Switch off and tap Retry: the sync completes and the quiz starts.
3. **Quiz offline:** after the first sync, switch on. A full quiz works (10 questions, answer dialogs, results), because quotes come from the local database.
4. **Profile offline:** switch on, then open Profile for the first time since the app started. It shows a no connection error with Retry and you stay logged in. Switch off and tap Retry: the profile loads.
5. **Expired token offline:** switch on, wait over 1 minute (the access token expires), then use the app (for example open Profile). No logout happens: no connection is not an expired session. Switch off and tap Retry: the token refreshes silently.
6. **Release build:** the switch is not shown anywhere.
