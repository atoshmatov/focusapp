import SwiftUI
import Shared
import WidgetKit

@main
struct iOSApp: App {
    init() {
        // Notification taps that cold-start the app are delivered to this delegate, so it must exist this early.
        NotificationScheduler_iosKt.installNotificationDelegate()
        // Hand the Swift-only Screen Time APIs to Kotlin before the Compose UI (and Koin) asks for them.
        ScreenTimeBridgeKt.registerScreenTimeBridge(bridge: ScreenTimeBridgeImpl())
        // Kotlin writes the home-screen widget data; WidgetKit itself can only be reloaded from Swift.
        HomeWidgetSink_iosKt.registerHomeWidgetReloader(reload: { WidgetCenter.shared.reloadAllTimelines() })
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                // Home-screen widget taps: focusapp://widget/<target> (see WidgetBrand.url in the widget extension).
                .onOpenURL { url in
                    guard url.scheme == "focusapp", url.host == "widget" else { return }
                    LaunchRequests.shared.openFromWidget(target: url.lastPathComponent)
                }
        }
    }
}
