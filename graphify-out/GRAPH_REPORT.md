# Graph Report - FocusApp  (2026-11-29)

## Corpus Check
- 77 files · ~27,318 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .xml 7, .properties 3, (none) 1)

## Summary
- 618 nodes · 1544 edges · 34 communities (18 shown, 16 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 28 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- AppBlockingScreen.kt
- FocusSession
- FocusPreset
- AndroidPlatformKeyValueStorage
- TaskItem
- Screen
- CircularTimer.kt
- AppBlockingConfig
- BlockingAuthorizationStatus
- FakeAppBlockingManager
- 3. Core Modules
- ContentView.swift
- CalmPrimaryButton
- AppModule.kt
- NotificationScheduler
- PlatformClock
- Platform
- AndroidAppBlockingManager
- FocusMainApp
- FocusCard
- PlatformClock.ios.kt
- FocusStats
- AppLanguage
- Theme.kt
- IosNotificationScheduler
- TaskListScreen
- MainViewController.kt
- SettingsScreen

## God Nodes (most connected - your core abstractions)
1. `FocusSession` - 43 edges
2. `FocusMainApp()` - 29 edges
3. `TimerEngine` - 26 edges
4. `BlockingAuthorizationStatus` - 25 edges
5. `FocusCard()` - 23 edges
6. `AppBlockingConfig` - 23 edges
7. `SessionRepositoryImpl` - 21 edges
8. `TaskItem` - 21 edges
9. `CalmPrimaryButton()` - 19 edges
10. `Screen` - 19 edges

## Surprising Connections (you probably didn't know these)
- `E. Distraction Shield (App Blocking System)` --references--> `AppBlockingManager`  [INFERRED]
  README.md → shared/src/commonMain/kotlin/uz/toshmatov/focus/platform/AppBlockingManager.kt
- `AppAndroidPreview()` --calls--> `App()`  [INFERRED]
  androidApp/src/main/kotlin/uz/toshmatov/focus/MainActivity.kt → shared/src/commonMain/kotlin/uz/toshmatov/focus/App.kt
- `MainViewController()` --calls--> `App()`  [INFERRED]
  shared/src/iosMain/kotlin/uz/toshmatov/focus/MainViewController.kt → shared/src/commonMain/kotlin/uz/toshmatov/focus/App.kt
- `App()` --calls--> `createPlatformAppBlockingManager()`  [INFERRED]
  shared/src/commonMain/kotlin/uz/toshmatov/focus/App.kt → shared/src/commonMain/kotlin/uz/toshmatov/focus/platform/AppBlockingManager.kt
- `App()` --calls--> `createPlatformNotificationScheduler()`  [INFERRED]
  shared/src/commonMain/kotlin/uz/toshmatov/focus/App.kt → shared/src/commonMain/kotlin/uz/toshmatov/focus/platform/NotificationScheduler.kt

## Import Cycles
- None detected.

## Communities (34 total, 16 thin omitted)

### Community 0 - "AppBlockingScreen.kt"
Cohesion: 0.11
Nodes (4): FocusDialog(), FocusSwitch(), FocusTextField(), FocusIcons

### Community 1 - "FocusSession"
Cohesion: 0.06
Nodes (22): SessionRepositoryImpl, EnergyLevel, HIGH, LOW, NORMAL, FocusSession, SessionPhase, FOCUS (+14 more)

### Community 2 - "FocusPreset"
Cohesion: 0.06
Nodes (13): PreferencesRepositoryImpl, FocusPreset, CLASSIC_POMODORO, CUSTOM, DEEP_WORK, LONG_FOCUS, QUICK_FOCUS, UserPreferences (+5 more)

### Community 3 - "AndroidPlatformKeyValueStorage"
Cohesion: 0.07
Nodes (8): AppAndroidPreview(), MainActivity, AndroidPlatformContext, AndroidPlatformKeyValueStorage, createPlatformKeyValueStorage(), findActivity(), SystemBarsEffect(), SystemBarsEffect()

### Community 4 - "TaskItem"
Cohesion: 0.09
Nodes (4): TaskRepositoryImpl, TaskItem, TaskRepository, TaskRepositoryTest

### Community 5 - "Screen"
Cohesion: 0.06
Nodes (27): CalmBottomNavBar(), FocusTabItem, AboutPrivacy, ActiveTimer, Analytics, AppBlocking, AppearanceSettings, AppSelection (+19 more)

### Community 7 - "AppBlockingConfig"
Cohesion: 0.13
Nodes (8): AppBlockingRepositoryImpl, AppBlockingConfig, BlockableApp, BlockingMode, SCHEDULED, SOFT, STRICT, AppBlockingRepository

### Community 8 - "BlockingAuthorizationStatus"
Cohesion: 0.11
Nodes (8): BlockingAuthorizationStatus, AUTHORIZED, DENIED, NOT_DETERMINED, RESTRICTED, AppBlockingManager, createPlatformAppBlockingManager(), IosAppBlockingManager

### Community 9 - "FakeAppBlockingManager"
Cohesion: 0.14
Nodes (4): FakeAppBlockingManager, FakeNotificationScheduler, FakePlatformClock, TimerEngineTest

### Community 10 - "3. Core Modules"
Cohesion: 0.10
Nodes (19): 1. Confirmed Architecture & Technology Stack, 2. Calm Organic Visual Design Tokens, 3. Core Modules, 4. Project Directory Structure, 5. Build and Execution Instructions, 6. Definition of Done Checklist, A. Focus Dashboard, Android Build (+11 more)

### Community 11 - "ContentView.swift"
Cohesion: 0.14
Nodes (8): ComposeView, ContentView, .body, iOSApp, .body, Shared, SwiftUI, UIKit

### Community 13 - "CalmPrimaryButton"
Cohesion: 0.24
Nodes (7): CalmPrimaryButton(), CalmSecondaryButton(), CalmTextButton(), ActiveTimerScreen(), WelcomeScreen(), FocusRecoveryScreen(), SessionCompleteScreen()

### Community 14 - "AppModule.kt"
Cohesion: 0.24
Nodes (3): App(), initKoin(), StatsUseCase

### Community 15 - "NotificationScheduler"
Cohesion: 0.21
Nodes (4): AndroidNotificationScheduler, createPlatformNotificationScheduler(), createPlatformNotificationScheduler(), NotificationScheduler

### Community 16 - "PlatformClock"
Cohesion: 0.24
Nodes (4): AndroidPlatformClock, createPlatformClock(), createPlatformClock(), PlatformClock

### Community 17 - "Platform"
Cohesion: 0.27
Nodes (6): AndroidPlatform, getPlatform(), getPlatform(), Platform, getPlatform(), IosPlatform

### Community 19 - "FocusMainApp"
Cohesion: 0.24
Nodes (5): FocusMainApp(), AnalyticsScreen(), AppBlockingScreen(), createPlatformAppBlockingManager(), SystemBarsEffect()

### Community 23 - "AppLanguage"
Cohesion: 0.32
Nodes (6): AppLanguage, EN, RU, UZ, FocusStrings, getStrings()

## Knowledge Gaps
- **40 isolated node(s):** `UIKit`, `Shared`, `UZ`, `RU`, `EN` (+35 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 206 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AppBlockingManager` connect `BlockingAuthorizationStatus` to `FocusSession`, `FakeAppBlockingManager`, `3. Core Modules`, `AppModule.kt`, `AndroidAppBlockingManager`, `FocusMainApp`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `FocusMainApp()` (e.g. with `createPlatformAppBlockingManager()` and `createPlatformClock()`) actually correct?**
  _`FocusMainApp()` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `UIKit`, `Shared`, `UZ` to the rest of the system?**
  _40 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AppBlockingScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10915750915750916 - nodes in this community are weakly interconnected._
- **Why does `TimerEngine` connect `FocusSession` to `TaskItem`, `AppBlockingConfig`, `BlockingAuthorizationStatus`, `FakeAppBlockingManager`, `FocusNavHost.kt`, `AppModule.kt`, `NotificationScheduler`, `PlatformClock`, `FocusMainApp`?**
  _High betweenness centrality (0.105) - this node is a cross-community bridge._
- **Should `FocusSession` be split into smaller, more focused modules?**
  _Cohesion score 0.06493506493506493 - nodes in this community are weakly interconnected._
- **Why does `FocusMainApp()` connect `FocusMainApp` to `FocusSession`, `FocusPreset`, `TaskItem`, `Screen`, `AppBlockingConfig`, `FocusNavHost.kt`, `CalmPrimaryButton`, `AppModule.kt`, `PlatformClock`, `FocusCard`, `FocusStats`, `AppLanguage`, `Theme.kt`, `TaskListScreen`, `SettingsScreen`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._