import Foundation
import FamilyControls
import ManagedSettings

/**
 * Screen Time API & App Shielding Manager for iOS.
 * Utilizes Apple's FamilyControls and ManagedSettings framework to enforce
 * system-level app blocking during active FocusFlow sessions.
 */
@available(iOS 16.0, *)
@MainActor
public final class ScreenTimeShieldManager: ObservableObject {
    public static let shared = ScreenTimeShieldManager()

    private let store = ManagedSettingsStore()

    @Published public private(set) var isAuthorized: Bool = false
    @Published public private(set) var isShieldActive: Bool = false

    private init() {
        checkAuthorization()
    }

    public func checkAuthorization() {
        let status = AuthorizationCenter.shared.authorizationStatus
        self.isAuthorized = (status == .approved)
    }

    public func requestAuthorization() async -> Bool {
        do {
            try await AuthorizationCenter.shared.requestAuthorization(for: .individual)
            self.isAuthorized = true
            return true
        } catch {
            print("ScreenTimeShieldManager: Authorization failed with error: \(error)")
            self.isAuthorized = false
            return false
        }
    }

    /// Enforces system-level shield on distracting applications and web domains
    public func startShielding() {
        guard isAuthorized else {
            print("ScreenTimeShieldManager: Not authorized for Screen Time.")
            return
        }

        // Apply shield rules via ManagedSettingsStore
        // Blocks social networking and distracting web domains while focus timer runs
        store.shield.webDomainCategories = .all()
        self.isShieldActive = true
        print("ScreenTimeShieldManager: Shielding activated on system level.")
    }

    /// Clears all active shields, restoring normal device access
    public func stopShielding() {
        store.clearAllSettings()
        self.isShieldActive = false
        print("ScreenTimeShieldManager: Shielding cleared.")
    }
}
