import SwiftUI
import Shared

@main
struct iOSApp: App {
    init() {
        // Notification taps that cold-start the app are delivered to this delegate, so it must exist this early.
        NotificationScheduler_iosKt.installNotificationDelegate()
        // Hand the Swift-only Screen Time APIs to Kotlin before the Compose UI (and Koin) asks for them.
        ScreenTimeBridgeKt.registerScreenTimeBridge(bridge: ScreenTimeBridgeImpl())
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
