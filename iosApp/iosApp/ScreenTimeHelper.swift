import Foundation
import FamilyControls

@available(iOS 16.0, *)
public class ScreenTimeHelper {
    public static func requestAuth() async -> Bool {
        do {
            try await AuthorizationCenter.shared.requestAuthorization(for: .individual)
            return true
        } catch {
            print("FamilyControls auth error: \(error)")
            return false
        }
    }
}
