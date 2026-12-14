# Play Console - Data safety form (Tomatree 1.0)

Answers are based on the code (checked 2026-12-13): the merged manifest has no `INTERNET` permission (only `ACCESS_NETWORK_STATE` from a library), no networking library (no Ktor/OkHttp/Retrofit), no ads/analytics/crash-reporting SDK, no account/login. All data lives in the app's private `SharedPreferences` on the device.

Re-check this form if you ever add: INTERNET, any SDK (Firebase, AdMob, Crashlytics ...), sync, or sign-in.

## Section 1 - Data collection and security

| Question | Answer | Why |
|---|---|---|
| Does your app collect or share any of the required user data types? | **No** | Nothing leaves the device; the developer receives no data. |
| Is all of the user data collected by your app encrypted in transit? | Not asked when "No" is chosen (otherwise: not applicable, nothing is transmitted) | No network transfer. |
| Do you provide a way for users to request that their data be deleted? | Not asked when "No" is chosen. If the form still shows it: **Yes** - delete inside the app (Settings > Privacy Policy > Clear All Local Data) or uninstall | Data is local only. |

With "No data collected" the Play listing shows "No data collected" in the Data safety card.

## Section 2 - If the form makes you walk through data types anyway (all answers: Not collected, Not shared)

| Data type group | Collected? | Shared? | Notes |
|---|---|---|---|
| Location | No | No | No location permission. |
| Personal info (name, email, user IDs, address, phone ...) | No | No | No account. |
| Financial info | No | No | |
| Health and fitness | No | No | Habit and focus data are the user's own, stored on-device only. |
| Messages | No | No | |
| Photos and videos / Audio files | No | No | Focus sounds are bundled with the app; the app does not read user media. |
| Files and docs | No | No | Backup export/import uses the system file picker for a file the user chooses; it is not sent anywhere. |
| Calendar / Contacts | No | No | |
| App activity (app interactions, in-app search history, installed apps, other user-generated content) | No | No | See the note on usage access below. |
| Web browsing | No | No | |
| App info and performance (crash logs, diagnostics) | No | No | No crash reporting SDK. |
| Device or other IDs | No | No | No advertising ID, no analytics ID. |

### Why on-device-only processing is not "collection"
Google's definition: "collect" means transmitting data off the user's device. The following only happen on the device, so they are not declared:
- Habits, tasks, sessions, achievements, preferences (private storage).
- Optional app protection: while a focus session runs, `UsageStatsManager` is queried locally to see which app is in the foreground. The result is not stored and not transmitted. (Declare nothing. Since versionCode 2 the app shows an in-app disclosure dialog before opening Usage access settings. See PERMISSIONS_AUDIT.md.)
- Installed-apps list for the "choose apps to protect" picker: read locally with `PackageManager`, never transmitted.

### Backups
- User-initiated export: the user picks where the JSON file goes (system file picker). The developer never receives it.
- Android Auto Backup: the manifest has `android:allowBackup="true"` and no `dataExtractionRules`/`fullBackupContent`, so Android may back the app's SharedPreferences up to the user's own Google account. Google's Data safety guidance does not require developers to disclose data that is only stored in the user's own device backup, but check the current Play Help wording at submission time. If you prefer zero ambiguity, set `android:allowBackup="false"` (not changed here; your decision).

## Section 3 - Privacy policy
URL (after enabling GitHub Pages, Settings > Pages > main /docs): `https://atoshmatov.github.io/focusapp/privacy/`
The policy file is `docs/privacy/index.html` (also `store/privacy-policy.md`).

## Security practices (shown on the listing when asked)
- Data encrypted in transit: not applicable (no transmission).
- Deletion request mechanism: in-app "Clear All Local Data" / uninstall.
- Committed to Play Families Policy: **No** (app is not designed for children).
- Independent security review: No.

## Update for versionCode 2
- New installs start with no data: the sample tasks and habits are gone, so nothing is pre-filled. No change to any Data safety answer.
- Settings now links to the hosted privacy policy (opens in the browser; the app itself still has no INTERNET permission).
