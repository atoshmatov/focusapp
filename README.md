# FocusFlow — Personal Focus Management System

> **Product Philosophy:**  
> *"No pressure. No guilt. Just focus."*  
> *"Spend less time managing productivity. Spend more time doing meaningful work."*

FocusFlow is a premium, cross-platform focus management mobile application built with **Kotlin Multiplatform (KMP)** and **Compose Multiplatform (CMP)** for Android and iOS.

---

## 1. Confirmed Architecture & Technology Stack

- **Core Framework:** Kotlin Multiplatform (Kotlin `2.4.21`)
- **Shared UI:** Compose Multiplatform (`1.12.2`)
- **State & Concurrency:** Kotlin Coroutines (`1.10.2`) & StateFlow
- **Dependency Injection:** Koin Core & Compose (`4.2.2`)
- **Navigation:** Navigation Compose Multiplatform (`2.10.0`)
- **Date & Time Safety:** `kotlinx-datetime` (`0.7.1`)
- **Serialization:** `kotlinx-serialization-json` (`1.8.1`)
- **Local Persistence:** DataStore Preferences & Offline Repositories
- **Design System:** Calm Organic (Warm Ivory, Soft Sage, CalmMint, Forest Ink)

---

## 2. Calm Organic Visual Design Tokens

### Light Theme
- **Warm Ivory:** `#F5F3ED` — Main calm background
- **Soft Sage:** `#DCE8DC` — Card and container surface
- **Muted Green:** `#A9BFA9` — Subtle borders and outlines
- **Forest Ink:** `#253B34` — Primary brand and headline typography
- **Charcoal:** `#30343B` — High contrast body text
- **Calm Mint:** `#7FA87F` — Active circular timer progress ring
- **Supportive Blue:** `#6B8E8E` — Recovery status badge

### Dark Theme
- **Deep Forest:** `#14201C` — Dark background
- **Dark Charcoal:** `#1D2220` — Dark elevated surface
- **Muted Sage Dark:** `#2D3C36` — Subtle dark border
- **Mint Glow:** `#9FC49F` — Dark timer glow

### Design Rules
- Generous whitespace and calming breathing rhythms.
- Rounded corners (`18–24dp`) on cards and interactive surfaces.
- Circular timer as the focal centerpiece of the active screen.
- Bottom Navigation bar (Focus, Tasks, Shield, Insights, Settings).

---

## 3. Core Modules

### A. Focus Dashboard
- Today's cumulative focus time pill.
- Current active task intention snapshot.
- Circular timer preview with instant presets (Quick Focus 15m, Pomodoro 25m, Deep Work 45m, Long Focus 60m).
- App Blocking protection status banner.
- Non-judgmental recovery banner when a session is paused or interrupted.

### B. Authoritative Focus Timer Engine
- **Mathematical Accuracy:** Never relies exclusively on decrementing an in-memory counter.
- **Authoritative Clock:** Stores `startedAtUtc`, `plannedDurationMs`, `accumulatedPausedMs`, `pausedAtUtc`, and `expectedEndAtUtc`.
- **Clock Jump Detection:** Compares UTC instant deltas against device monotonic clocks. If a material clock jump (>2 min or negative drift) occurs, flags timing as `ESTIMATED_AFTER_CLOCK_JUMP` without crashing.
- **Process Death & Reboot Resilience:** Automatically reconciles and completes or preserves sessions upon application relaunch.

### C. Meaningful Task Management
- Create tasks with estimated durations (15m, 25m, 45m, 60m).
- Assign task intentions directly to focus sessions.
- Mark complete, track completed session counters per task, and delete.

### D. Supportive Focus Recovery
- When returning from an interruption, user is greeted with:  
  *"Welcome back. Your progress is safe. Let's continue."*
- Displays elapsed focus time and remaining time.
- Options: **Continue Session**, **Save as Finished Early**, or **Restart Duration**. No penalties, no shame.

### E. Distraction Shield (App Blocking System)
- Common multiplatform contract: `AppBlockingManager`.
- **Modes:**
  - **Soft Block:** Calm breathing prompt before accessing distracting apps.
  - **Strict Block (Default):** Shields selected apps completely during active timer.
  - **Scheduled Block:** Automated protection during working hours.
- **Android Integration:** `UsageStatsManager` and `AccessibilityService` architecture compliant with Google Play policy.
- **iOS Integration:** Screen Time API (`FamilyControls`, `ManagedSettings`, `DeviceActivity`).
- **Graceful Fallback:** If permissions are declined, timer and productivity features remain 100% usable.

### F. Offline Insights & Energy Check-in
- 100% on-device analytics; no external telemetry or tracking.
- Today and 7-day focus minutes.
- 7-day visual focus rhythm bar chart.
- Optional pre/post session Energy Check-in (Low 🌱, Normal 🌿, High ⚡).

---

## 4. Project Directory Structure

```
FocusApp/
├── androidApp/                       # Android application module
│   └── src/main/kotlin/uz/toshmatov/focus/MainActivity.kt
├── iosApp/                           # iOS application target (Xcode & SwiftUI)
│   └── iosApp/iOSApp.swift, ContentView.swift
└── shared/                           # Kotlin Multiplatform Shared Module
    ├── commonMain/kotlin/uz/toshmatov/focus/
    │   ├── core/
    │   │   ├── design/theme/         # Color, Shape, Typography, Theme
    │   │   ├── design/components/    # CircularTimer, FocusCard, FocusButton, BottomNavBar
    │   │   └── navigation/           # Screen routes & FocusNavHost
    │   ├── domain/
    │   │   ├── model/                # FocusSession, TaskItem, AppBlockingConfig, FocusStats
    │   │   ├── repository/           # SessionRepository, TaskRepository, AppBlockingRepository
    │   │   └── usecase/              # TimerEngine, StatsUseCase
    │   ├── data/
    │   │   └── repository/           # Thread-safe offline repository implementations
    │   ├── feature/
    │   │   ├── dashboard/            # DashboardScreen
    │   │   ├── focus/                # ActiveTimerScreen
    │   │   ├── recovery/             # FocusRecoveryScreen, SessionCompleteScreen
    │   │   ├── tasks/                # TaskListScreen
    │   │   ├── blocking/             # AppBlockingScreen
    │   │   ├── analytics/            # AnalyticsScreen
    │   │   ├── settings/             # SettingsScreen
    │   │   └── onboarding/           # WelcomeScreen
    │   └── di/                       # Koin Dependency Injection module
    ├── androidMain/kotlin/uz/toshmatov/focus/platform/
    │   ├── PlatformClock.android.kt
    │   ├── AppBlockingManager.android.kt
    │   └── NotificationScheduler.android.kt
    ├── iosMain/kotlin/uz/toshmatov/focus/platform/
    │   ├── PlatformClock.ios.kt
    │   ├── AppBlockingManager.ios.kt
    │   └── NotificationScheduler.ios.kt
    └── commonTest/kotlin/uz/toshmatov/focus/
        ├── TimerEngineTest.kt        # Unit tests for timer, recovery, and clock jumps
        ├── TaskRepositoryTest.kt     # Unit tests for task management
        └── TestMocks.kt              # Fake platform clocks and managers
```

---

## 5. Build and Execution Instructions

### Prerequisites
- macOS with Apple Silicon or Intel
- JDK 21 (Zulu JDK 21 recommended)
- Android Studio / Android SDK (API 34+)
- Xcode 16+

### Android Build
```bash
# Compile and assemble Android Debug APK
./gradlew :androidApp:assembleDebug

# Run unit tests on Android JVM Host
./gradlew testAndroidHostTest
```

### iOS Simulator Build
```bash
# Compile shared Kotlin framework for iOS Simulator
./gradlew :shared:compileKotlinIosSimulatorArm64

# Build iOS App with Xcode command line
xcodebuild -project iosApp/iosApp.xcodeproj \
           -scheme iosApp \
           -destination "generic/platform=iOS Simulator" \
           build CODE_SIGNING_ALLOWED=NO
```

---

## 6. Definition of Done Checklist

- [x] Android application builds cleanly (`compileDebugSources` / `assembleDebug`).
- [x] iOS application builds cleanly (`xcodebuild` iOS Simulator).
- [x] Shared UI works seamlessly on both platforms using Compose Multiplatform.
- [x] Authoritative timer survives backgrounding, restarts, and clock jumps.
- [x] Task management persists offline.
- [x] Focus Recovery welcomes user back without guilt or shame.
- [x] App Blocking architecture defined with platform-specific adapters.
- [x] Offline analytics and energy check-in implemented.
- [x] Unit tests written and passing.
- [x] Comprehensive documentation provided.
