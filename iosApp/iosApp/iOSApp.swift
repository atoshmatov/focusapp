import SwiftUI
import Shared

@main
struct iOSApp: App {
    init() {
        // Hand the Swift-only Screen Time APIs to Kotlin before the Compose UI (and Koin) asks for them.
        ScreenTimeBridgeKt.registerScreenTimeBridge(bridge: ScreenTimeBridgeImpl())
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
