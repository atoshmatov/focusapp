import SwiftUI
import UIKit
import FamilyControls
import ManagedSettings
import Shared

/// Swift side of the Kotlin `ScreenTimeBridge` protocol (shared/src/iosMain/.../ScreenTimeBridge.kt).
///
/// Android analogy: like an Android `AccessibilityService`/`UsageStatsManager` wrapper that Kotlin calls through an
/// interface - except here the OS never tells us *which* apps were picked. FamilyActivitySelection holds opaque
/// tokens; we persist them as JSON and only hand counts back to Kotlin.
final class ScreenTimeBridgeImpl: NSObject, ScreenTimeBridge {
    private let store = ManagedSettingsStore()
    private let selectionKey = "focus_screen_time_selection"

    // MARK: Selection (FamilyActivitySelection is Codable -> UserDefaults JSON, like a DataStore entry)

    private var selection: FamilyActivitySelection {
        get {
            guard let data = UserDefaults.standard.data(forKey: selectionKey),
                  let saved = try? JSONDecoder().decode(FamilyActivitySelection.self, from: data) else {
                return FamilyActivitySelection()
            }
            return saved
        }
        set {
            if let data = try? JSONEncoder().encode(newValue) {
                UserDefaults.standard.set(data, forKey: selectionKey)
            }
        }
    }

    func selectedAppCount() -> Int32 { Int32(selection.applicationTokens.count) }
    func selectedCategoryCount() -> Int32 { Int32(selection.categoryTokens.count) }

    // MARK: Authorization  (0 notDetermined, 1 denied, 2 approved, 3 restricted/unavailable)

    func authorizationStatus() -> Int32 {
        switch AuthorizationCenter.shared.authorizationStatus {
        case .notDetermined: return 0
        case .denied: return 1
        // .approved, and on newer iOS .approvedWithDataAccess: both allow shielding.
        default: return 2
        }
    }

    func requestAuthorization(onDone: @escaping (KotlinInt) -> Void) {
        Task { @MainActor in
            do {
                try await AuthorizationCenter.shared.requestAuthorization(for: .individual)
                onDone(KotlinInt(int: self.authorizationStatus()))
            } catch {
                // Missing com.apple.developer.family-controls entitlement, simulator, parental restrictions, or the
                // user tapped "Don't Allow": never crash, just report a non-approved status.
                print("ScreenTime: authorization failed: \(error)")
                let code: Int32
                if let fcError = error as? FamilyControlsError, fcError == .restricted || fcError == .unavailable {
                    code = 3
                } else {
                    code = 1
                }
                onDone(KotlinInt(int: code))
            }
        }
    }

    // MARK: Picker (SwiftUI FamilyActivityPicker hosted in a UIHostingController)

    func presentPicker(onDone: @escaping () -> Void) {
        guard let presenter = Self.topViewController() else {
            onDone()
            return
        }
        var host: UIHostingController<ActivityPickerSheet>?
        let sheet = ActivityPickerSheet(initial: selection) { [weak self] result in
            if let result { self?.selection = result }
            host?.dismiss(animated: true)
            onDone()
        }
        host = UIHostingController(rootView: sheet)
        // Swipe-down would skip our callback and leave the Kotlin coroutine waiting: require Cancel/Done.
        host?.isModalInPresentation = true
        presenter.present(host!, animated: true)
    }

    // MARK: Shield (ManagedSettings - survives app termination until cleared)

    func startShield() -> Bool {
        guard authorizationStatus() == 2 else { return false }
        let current = selection
        if current.applicationTokens.isEmpty && current.categoryTokens.isEmpty && current.webDomainTokens.isEmpty {
            return false
        }
        store.shield.applications = current.applicationTokens.isEmpty ? nil : current.applicationTokens
        store.shield.applicationCategories = current.categoryTokens.isEmpty
            ? nil : .specific(current.categoryTokens)
        store.shield.webDomains = current.webDomainTokens.isEmpty ? nil : current.webDomainTokens
        return true
    }

    func stopShield() {
        store.clearAllSettings()
    }

    func isShieldActive() -> Bool {
        store.shield.applications != nil || store.shield.applicationCategories != nil || store.shield.webDomains != nil
    }

    private static func topViewController() -> UIViewController? {
        let window = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap { $0.windows }
            .first { $0.isKeyWindow }
        var top = window?.rootViewController
        while let presented = top?.presentedViewController { top = presented }
        return top
    }
}

/// Like a Compose `ModalBottomSheet` wrapping a system-provided chooser. `onFinish(nil)` = cancelled.
struct ActivityPickerSheet: View {
    @State private var selection: FamilyActivitySelection
    private let onFinish: (FamilyActivitySelection?) -> Void

    init(initial: FamilyActivitySelection, onFinish: @escaping (FamilyActivitySelection?) -> Void) {
        _selection = State(initialValue: initial)
        self.onFinish = onFinish
    }

    var body: some View {
        NavigationStack {
            FamilyActivityPicker(selection: $selection)
                .navigationBarTitleDisplayMode(.inline)
                .toolbar {
                    ToolbarItem(placement: .cancellationAction) {
                        Button { onFinish(nil) } label: { Image(systemName: "xmark") }
                    }
                    ToolbarItem(placement: .confirmationAction) {
                        Button { onFinish(selection) } label: { Image(systemName: "checkmark") }
                            .fontWeight(.semibold)
                    }
                }
        }
    }
}
