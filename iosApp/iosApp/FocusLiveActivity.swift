import Foundation
import ActivityKit
import SwiftUI

// MARK: - ActivityKit Attributes for Lock Screen & Dynamic Island
@available(iOS 16.1, *)
public struct FocusTimerAttributes: ActivityAttributes {
    public struct ContentState: Codable, Hashable {
        public var remainingSeconds: Int
        public var totalSeconds: Int
        public var taskTitle: String
        public var isPaused: Bool
        public var targetDate: Date

        public init(
            remainingSeconds: Int,
            totalSeconds: Int,
            taskTitle: String,
            isPaused: Bool,
            targetDate: Date
        ) {
            self.remainingSeconds = remainingSeconds
            self.totalSeconds = totalSeconds
            self.taskTitle = taskTitle
            self.isPaused = isPaused
            self.targetDate = targetDate
        }
    }

    public var sessionId: String
    public var presetName: String

    public init(sessionId: String, presetName: String) {
        self.sessionId = sessionId
        self.presetName = presetName
    }
}

// MARK: - Focus Live Activity & Lock Screen Manager
@available(iOS 16.1, *)
@MainActor
public final class FocusLiveActivityManager: ObservableObject {
    public static let shared = FocusLiveActivityManager()

    private var currentActivity: Activity<FocusTimerAttributes>?

    private init() {}

    public func startLiveActivity(
        sessionId: String,
        taskTitle: String,
        totalSeconds: Int,
        remainingSeconds: Int
    ) {
        guard ActivityAuthorizationInfo().areActivitiesEnabled else {
            print("ActivityKit: Live Activities are disabled by user or system.")
            return
        }

        // End any existing live activity
        endLiveActivity()

        let attributes = FocusTimerAttributes(sessionId: sessionId, presetName: "Deep Focus")
        let targetDate = Date().addingTimeInterval(TimeInterval(remainingSeconds))
        let initialContentState = FocusTimerAttributes.ContentState(
            remainingSeconds: remainingSeconds,
            totalSeconds: totalSeconds,
            taskTitle: taskTitle,
            isPaused: false,
            targetDate: targetDate
        )

        do {
            let activity = try Activity<FocusTimerAttributes>.request(
                attributes: attributes,
                content: .init(state: initialContentState, staleDate: targetDate.addingTimeInterval(60)),
                pushType: nil
            )
            self.currentActivity = activity
            print("ActivityKit: Started Live Activity successfully -> \(activity.id)")
        } catch {
            print("ActivityKit: Error requesting live activity: \(error.localizedDescription)")
        }
    }

    public func updateLiveActivity(
        remainingSeconds: Int,
        isPaused: Bool,
        taskTitle: String? = nil
    ) {
        guard let activity = currentActivity else { return }

        let targetDate = isPaused ? Date() : Date().addingTimeInterval(TimeInterval(remainingSeconds))
        let updatedState = FocusTimerAttributes.ContentState(
            remainingSeconds: remainingSeconds,
            totalSeconds: activity.content.state.totalSeconds,
            taskTitle: taskTitle ?? activity.content.state.taskTitle,
            isPaused: isPaused,
            targetDate: targetDate
        )

        Task {
            await activity.update(
                .init(
                    state: updatedState,
                    staleDate: targetDate.addingTimeInterval(60)
                )
            )
        }
    }

    public func endLiveActivity() {
        guard let activity = currentActivity else { return }
        Task {
            await activity.end(nil, dismissalPolicy: .immediate)
            self.currentActivity = nil
            print("ActivityKit: Ended Live Activity.")
        }
    }
}
