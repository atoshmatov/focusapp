<p align="center">
  <img src="store/graphics/app-icon-512.png" width="112" alt="Tomatree">
</p>

<h1 align="center">Tomatree</h1>
<p align="center"><i>No pressure. No guilt. Just focus.</i></p>

<p align="center">
  Pomodoro focus timer + daily habits + tasks, with a growing neighborhood ("Mahalla") that rewards your focus.<br>
  Kotlin Multiplatform · Compose Multiplatform · Android &amp; iOS · offline, no account, no ads.
</p>

<p align="center">
  <img src="store/graphics/screenshots/uz/01-dashboard.png" width="19%">
  <img src="store/graphics/screenshots/uz/03-focus-timer.png" width="19%">
  <img src="store/graphics/screenshots/uz/05-mahalla.png" width="19%">
  <img src="store/graphics/screenshots/uz/06-stats-calendar.png" width="19%">
  <img src="store/graphics/screenshots/uz/07-achievements.png" width="19%">
</p>

## Features

- **Focus timer** (Pomodoro) with session sounds, notifications and a mini-tree that grows while you focus
- **Habits** with streaks, a streak shield and confetti on milestones
- **Tasks** linked to focus sessions
- **Mahalla**: every finished session builds your neighborhood; it fades gently if you stay away (never destroys buildings) and a single, polite daily reminder brings you back
- **Statistics calendar**, **achievements**, light/dark themes with accent palettes
- **Home-screen widgets** (Android Glance; iOS WidgetKit prepared)
- **Backup / export** of all data; fully local, no INTERNET permission
- Languages: Uzbek, Russian, English

## Tech stack

| Area | Choice |
|---|---|
| Language / UI | Kotlin 2.4, Compose Multiplatform 1.12 (shared UI) |
| Architecture | MVI, clean layers (`domain` / `data` / `feature`) |
| DI | Koin |
| Navigation | Type-safe Navigation Compose (`@Serializable` routes) |
| State | Coroutines + StateFlow |
| Storage | DataStore + local repositories |
| Time / serialization | kotlinx-datetime, kotlinx-serialization |
| Android extras | Jetpack Glance widgets, AlarmManager reminders |

## Project structure

```
shared/      KMP module: core (design, brand, navigation, localization), domain, data, feature/*
androidApp/  Android application (widgets, receivers, services)
iosApp/      iOS application (SwiftUI host, WidgetKit extension)
store/       Google Play listing, graphics, policies, audits
docs/        GitHub Pages (privacy policy)
```

## Build & run

```bash
# Android
./gradlew :androidApp:installDebug

# iOS: open iosApp/iosApp.xcodeproj in Xcode, pick a device, Run
```

Requires JDK 21 and Android SDK; iOS needs Xcode 16+.

### Release signing (Android)

Secrets stay out of git. Copy `keystore.properties.example` to `keystore.properties` (git-ignored), fill it in, then:

```bash
./gradlew :androidApp:bundleRelease
```

Without `keystore.properties` the release build is simply unsigned.

## Design

Calm Organic palette: Warm Ivory `#F5F3ED`, Soft Sage `#DCE8DC`, Calm Mint `#7FA87F`, Forest Ink `#253B34`; dark theme Deep Forest `#14201C`.

## Privacy

All data stays on the device. See the [privacy policy](https://atoshmatov.github.io/focusapp/privacy/).
