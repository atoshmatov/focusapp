# Permissions audit for Google Play (Tomatree 1.0, audited at versionCode 1, fixes applied in versionCode 2)

Scope: `androidApp/src/main/AndroidManifest.xml` (the only manifest in the repo; `shared` has none) and the merged release manifest. Code checked in `shared/src/androidMain/...` and `androidApp/src/main/kotlin/...`.
Status: the audit text below describes the state of versionCode 1. The fixes listed in "Applied in versionCode 2" were made afterwards; sections 1 to 3 are kept as the original reasoning.

## 0. Applied in versionCode 2
- `SYSTEM_ALERT_WINDOW`: removed from the manifest (it was unused). Not in the merged manifest.
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`: removed from the manifest. "Reliability" card now opens `Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` (battery-optimisation list, no permission needed). The `@SuppressLint("BatteryLife")` is gone. UI flow is unchanged. Do not use the battery text in 2.5 in the Console; it is no longer needed.
- `WAKE_LOCK`: removed from our manifest, but it still appears in the merged manifest because `androidx.work:work-runtime` declares it (manifest merger report). Normal permission, no declaration. Nothing to do.
- `PACKAGE_USAGE_STATS`: feature kept. Before Android's Usage access settings opens, an in-app disclosure dialog (uz/ru/en, `UsageAccessStrings`) says what is read (the foreground app name during a focus session), that it stays on the device and is never sent, that it is optional; buttons Cancel / Continue. Settings open only after Continue. The Console text in 2.1 still applies.
- Fresh installs now start EMPTY: the sample tasks and sample habits are gone (`createSampleTasks()` / `createSampleHabits()` removed; "clear all data" also leaves habits empty). Users who already have saved data are not affected (their stored lists are loaded as before).
- Statistics "Recent sessions" row is localised (preset name and "Completed" use the app language).
- Settings > Privacy has a "Privacy Policy" button that opens `https://atoshmatov.github.io/focusapp/privacy/` in the browser.
- Final permissions in the release manifest: `PACKAGE_USAGE_STATS`, `USE_FULL_SCREEN_INTENT`, `POST_NOTIFICATIONS`, `VIBRATE`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, plus from libraries `WAKE_LOCK` (WorkManager), `ACCESS_NETWORK_STATE`, `uz.toshmatov.focus.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
- Console declarations still needed: exact alarm, full-screen intent, foreground service (media playback, with video). No battery-optimisation or overlay declaration any more.
- Still open (not changed): background launch of the shield from a monitor without a foreground service, missing `<queries>` for the app list on Android 11+, `allowBackup`. See 2.1 and DATA_SAFETY.md.

Risk scale = chance that Play review rejects the release or demands changes: low / medium / high.

## 1. Summary table

| Permission | Used in code? | Play declaration needed? | Rejection risk | Recommendation |
|---|---|---|---|---|
| `PACKAGE_USAGE_STATS` | Yes, optional "Himoya" (app protection) feature | No dedicated form I am aware of; reviewed under core-functionality / User Data policy. Be ready to explain. | medium | Keep only if you ship the protection feature in v1; otherwise remove with the feature. Improve the in-app explanation either way. |
| `SYSTEM_ALERT_WINDOW` | **No** (no overlay code anywhere) | Not a form, but unused sensitive permission looks suspicious | medium | **Remove** (unused). Safe, no behaviour change. |
| `USE_FULL_SCREEN_INTENT` | Yes, end-of-session notification | **Yes** (Console declaration for API 34+) | medium | Keep and declare as a timer, or remove for lowest risk (graceful fallback to heads-up notification). |
| `SCHEDULE_EXACT_ALARM` | Yes, reminders + session end | **Yes** (exact alarm declaration) | low-medium | Keep (it is the right choice here, has fallback). Declare. |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Yes, "Reliability" card | Yes, restricted use; Play can reject | **high** | **Replace**: open `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` (needs no permission) and delete the permission. |
| `RECEIVE_BOOT_COMPLETED` | Yes, re-arm reminders | No | low | Keep. |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Yes, `FocusSoundService` | **Yes** (FGS type declaration + demo video) | low-medium | Keep. Declare with video. |
| `POST_NOTIFICATIONS` | Yes | No | low | Keep. |
| `WAKE_LOCK` | **No direct use found** | No | low | Optional cleanup: remove. |
| `VIBRATE` | Notification vibration pattern / haptics | No | low | Keep. |

Permissions NOT present (good): `INTERNET`, `QUERY_ALL_PACKAGES`, location, contacts, storage/media, camera, mic, `READ_PHONE_STATE`, `USE_EXACT_ALARM`, `AD_ID`. `ACCESS_NETWORK_STATE` and `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` are added automatically by libraries (harmless).

### Recommended minimum-risk set for a first release from a new personal account
1. Remove `SYSTEM_ALERT_WINDOW` (unused).
2. Replace `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` with the settings-list intent and drop the permission.
3. Decide on the protection feature: either ship it with `PACKAGE_USAGE_STATS` and a better disclosure, or hold it for 1.1 (see section 2.1). Holding it back removes the most review-sensitive item and cuts the Console forms to three: exact alarm, full-screen intent, foreground service.
4. Keep the rest and fill the Console declarations with the texts below.

A first release plus a 14-day closed test is slow to redo. Each extra sensitive permission adds a review round; removing 2 to 4 of them costs you nothing visible.

## 2. Per-permission findings

### 2.1 `PACKAGE_USAGE_STATS`
- Where: `shared/src/androidMain/.../platform/AppBlockingManager.android.kt`.
  - `requestAuthorization()` opens `Settings.ACTION_USAGE_ACCESS_SETTINGS`; `getAuthorizationStatus()` checks `AppOpsManager.OPSTR_GET_USAGE_STATS`.
  - `startMonitoringLoop()` polls `UsageStatsManager.queryEvents` every 800 ms while protection is on and, if the foreground app is on the user's list, launches `BlockShieldActivity` (or Home).
- Manifest has `tools:ignore="ProtectedPermissions"` (normal for this permission; the user grants it in system settings).
- Data handling: events are read in memory and discarded; nothing is stored or sent. That keeps it outside "collection" for Data safety.
- Play: no extra form that I know of for this permission, but reviewers do look at it (digital-wellbeing apps are allowed; apps that use it beyond their core purpose are not). The in-app request text is thin: `"Enable system permission to detect and shield distracting applications."` Add a short prominent explanation before sending users to Settings: what is read (which app is on screen during a session), that it stays on the device, and that it is optional.
- Risk: medium. Works in your favour: the feature is clearly user-visible, optional and part of the store story.
- Functional caveats found while reading (verify on a device before you promote the feature):
  - The monitor is a coroutine in the app process, with no foreground service, so Android can stop it when the app is in the background for a while.
  - `startActivity(BlockShieldActivity)` from the background is restricted on Android 10+ (background activity launch limits). One exemption is a user-granted `SYSTEM_ALERT_WINDOW`, which the app never asks the user to grant. If this limits the shield in practice, the feature may not work as the UI ("Himoya faol" / protection active) promises.
  - `getInstalledApplications()` calls `queryIntentActivities(MAIN/LAUNCHER)` and the manifest has no `<queries>` element. On Android 11+ package visibility can hide many apps from that list. A `<queries>` block with a MAIN/LAUNCHER intent fixes it without `QUERY_ALL_PACKAGES`.
- Recommendation: keep only if you have tested the feature on a real device (Android 12+). Otherwise ship 1.0 without it (remove the tab, the code path and this permission) and bring it back in 1.1.

Ready-to-paste Console text (use wherever asked, for example the reviewer note or a permission questionnaire):
> Tomatree is a focus and habit app. Its optional "app protection" feature helps a user stay off distracting apps during a focus session. The user enables Usage access in Android settings; the app then checks, on the device only, which app is in the foreground while a focus session is running, and shows a screen reminding the user to return to focus. The usage information is processed in memory, is never stored, never sent to any server and never shared. The feature is off by default, the rest of the app works without this permission, and the user can revoke it at any time.

### 2.2 `SYSTEM_ALERT_WINDOW`
- Where: only the manifest line (comment says "App Blocking Overlay"). No `canDrawOverlays`, no `Settings.ACTION_MANAGE_OVERLAY_PERMISSION`, no `TYPE_APPLICATION_OVERLAY`, no `WindowManager.addView`. The block screen is a normal `BlockShieldActivity` (`showWhenLocked`, `turnScreenOn`).
- Play: requesting an overlay permission that the app does not use is flagged as an unnecessary sensitive permission; on a restricted-permission review it invites questions you cannot answer with a real use case.
- Risk: medium (for no benefit).
- Recommendation: **remove.** If you later want the shield to launch reliably from the background, ask for overlay in a proper flow at that time and then justify it.
- Declaration text if you decide to keep it anyway:
> Tomatree uses "Display over other apps" only for the optional app-protection screen: when the user has chosen to block a distracting app during a focus session, the permission lets the app bring its full-screen "return to focus" screen in front of that app. It is not used for ads or any other overlay.
(That text would be true only after you add the code that uses it. As the code stands it is not.)

### 2.3 `USE_FULL_SCREEN_INTENT`
- Where: `SessionCompletionReceiver.kt` builds a high-priority `CATEGORY_ALARM` notification with `setFullScreenIntent(...)` to wake the screen and show the app when a focus session ends. There is no `canUseFullScreenIntent()` check.
- Play and Android: from Android 14 the permission is granted automatically only to apps whose core feature is calling or alarms; Play requires a declaration for apps targeting 14+ that use it, and revokes it for others by default. With the permission denied the notification still posts as a heads-up (the code does not crash).
- Risk: medium. A pomodoro timer is a defensible "timer/alarm" use case, but you are not a classic alarm-clock app.
- Recommendation: keep and declare if "the screen should light up when the timer ends" is part of the product. Otherwise remove it; the loss is only the screen wake-up, the sound and notification remain.

Console text ("Full screen intent" declaration, core functionality = timer/alarm):
> Tomatree is a Pomodoro-style focus timer. When a focus session or break reaches zero while the phone is locked or the screen is off, the app shows its session-complete screen through a full-screen intent, together with an alarm-category notification, exactly like a timer or alarm app. The user starts the timer themselves and the alert appears only at the time that the user chose. The full-screen intent is not used for ads, promotions or any non-timer content.

### 2.4 `SCHEDULE_EXACT_ALARM` (vs `USE_EXACT_ALARM`)
- Where: `NotificationScheduler.android.kt` (session end) and `ReminderAlarms.kt` (task and habit reminders). Both use `setExactAndAllowWhileIdle` when `canScheduleExactAlarms()` is true and fall back to `setAndAllowWhileIdle` otherwise (also when a `SecurityException` is thrown). `ReminderRestoreReceiver` re-arms after the permission state changes. `ReminderReliabilityCard` guides the user to the system screen.
- `SCHEDULE_EXACT_ALARM`: the user grants it in system settings (on Android 13 it was pre-granted for apps installed fresh, on 14+ it is denied by default for new installs). Works with your fallback logic; Play requires a declaration of your core use.
- `USE_EXACT_ALARM`: granted at install, not revocable, but Play restricts it to apps whose core function is an alarm clock, a timer or a calendar. A Pomodoro timer fits "timer"; task and habit reminders alone would not. It makes timing reliable without any user step, but adds scrutiny and cannot be undone by the user.
- Risk: low-medium either way when declared correctly.
- Recommendation: **keep `SCHEDULE_EXACT_ALARM`** for 1.0 (code already handles denial and guides the user). Consider `USE_EXACT_ALARM` in a later version if users report late reminders. Do not ship both.

Console text (exact alarm declaration):
> Tomatree is a focus-timer and habit app. It needs exact alarms for two time-critical functions the user schedules explicitly: (1) the end-of-session alert of a Pomodoro focus timer or break that the user started, and (2) reminders at a time the user chose for a task or habit. A reminder that fires minutes late defeats its purpose, and the end of a timer must sound on time while the phone is idle. If the user does not grant the permission, the app falls back to inexact alarms and shows a card explaining how to enable precise timing. Alarms are never used for ads, background sync or any non-user-requested purpose.

### 2.5 `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`
- Where: `NotificationScheduler.android.kt` -> `AndroidReminderReliability.openBatterySettings()` sends `Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` with `package:` URI (shows the one-tap system "Allow app to always run in background" dialog), falling back to `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`. The call carries `@SuppressLint("BatteryLife")`, which is the lint warning for exactly this Play restriction.
- Play policy: direct requests are limited to apps whose core function breaks without an exemption (task automation, messaging/VoIP, device-management and similar). Many timer/reminder apps have been asked to remove it. Alarms set with `setExactAndAllowWhileIdle` already fire in Doze, so you do not need the exemption.
- Risk: **high.**
- Recommendation: **replace and remove the permission.** Change the intent to `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` (opens the list, needs no permission and is not restricted by Play) and delete the `uses-permission` line.
- If you keep it and Play asks, the honest text would be:
> Tomatree schedules user-requested timer-end alerts and reminders. On some devices aggressive battery management delays or drops these alarms. The app only opens the system dialog when the user taps "Remove battery restriction" inside the app; it never requests it automatically, and the app works without it.
(Expect a decision to take days and a real chance of "no".)

### 2.6 `RECEIVE_BOOT_COMPLETED`
- Where: `ReminderRestoreReceiver` (BOOT_COMPLETED, MY_PACKAGE_REPLACED, TIME_SET, TIMEZONE_CHANGED, SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED) re-arms reminders because AlarmManager alarms are cleared on reboot.
- Play: normal permission, no declaration. Risk: low.
- Recommendation: keep. Optional hardening: the receiver is `exported="true"`; it only needs system broadcasts, so `exported="false"` is usually enough (test on a device first).

### 2.7 `FOREGROUND_SERVICE_MEDIA_PLAYBACK` (and `FOREGROUND_SERVICE`)
- Where: `FocusSoundService` (`foregroundServiceType="mediaPlayback"`, `startForeground(..., FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)`, `START_NOT_STICKY`), started from `FocusSoundPlayer.android.kt` with `startForegroundService` while a focus sound (rain, white noise, forest, waves) plays; shows a notification; stops when the sound stops.
- Play: for apps targeting 14+ every foreground service type must be declared in Console (Policy > App content > "Foreground service permissions") with a description and a link to a short video that shows the user-visible feature, how it starts, and the persistent notification. `mediaPlayback` is a standard, accepted type for audio that continues in the background.
- Risk: low-medium (the usual failure is a video that does not show the notification or the trigger).
- Recommendation: keep. Record the video.
- Video script (30-60 s screen recording on a real device, upload as unlisted on YouTube, paste the link):
  1. Open Settings, select a focus sound, set volume (shows the feature is user-initiated).
  2. Start a 25 minute focus session; sound starts.
  3. Press Home: pull down the notification shade and show the "focus sound is playing" notification with the app name.
  4. Return to the app and stop the session / sound; show that the notification disappears.

Console text (foreground service declaration, type = Media playback):
> Tomatree plays optional looping ambient sounds (rain, white noise, forest, waves) to help the user concentrate during a focus session. When the user starts a session with a sound selected, the app starts a foreground service of type mediaPlayback so that the audio keeps playing after the user leaves the app or turns the screen off, as with a music player. A notification is shown while it plays and the service stops when the session or the sound stops. It is started only by the user's action in the foreground and does nothing else.

### 2.8 Others
- `POST_NOTIFICATIONS`: requested at runtime through `MainActivity` (Android 13+). Fine.
- `WAKE_LOCK`: no `WakeLock`, no `MediaPlayer.setWakeMode`; screen-on is done with window flags (`FLAG_KEEP_SCREEN_ON`), which need no permission. Remove if you want a cleaner manifest (low value).
- `VIBRATE`: vibration pattern on the completion notification and haptics; keep.

## 3. Other Play-readiness findings from the audit (not permissions)
1. **Fresh installs show developer sample data.** With empty storage `TaskRepositoryImpl.createSampleTasks()` creates three English dev tasks ("Design Calm Architecture & Models", "Write Focus Timer Engine Tests", "Review App Blocking Permissions Flow") and `HabitRepositoryImpl.createSampleHabits()` creates four seeded habits with fake streaks (5, 12, 7, 3 days). A reviewer or new user sees them at first launch. Recommend starting empty (or with a clean onboarding example). Not changed here.
2. **Untranslated strings** on the statistics screen, "Oxirgi sessiyalar" list: preset names and status appear in English ("Long Focus", "Completed") in the Uzbek and Russian UI.
3. **In-app privacy link:** Settings has a "Privacy Policy" section but it shows the offline note and a clear-data button; there is no link to the hosted policy. Play does not require an in-app link, but a link is recommended (and is required if you ever collect data).
4. `android:allowBackup="true"` with no `dataExtractionRules`; see DATA_SAFETY.md.
5. `isMinifyEnabled = false` in release: no R8 mapping file is produced, so nothing to upload. Fine for 1.0. (The AAB contains small native libs from AndroidX; the Console may show a "no native debug symbols" notice, which is only a warning.)
6. Splash/`windowBackground` and the icon are in place; the 512 px store icon is at `store/graphics/app-icon-512.png`.
