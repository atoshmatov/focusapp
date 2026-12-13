import WidgetKit
import SwiftUI

@main
struct HomeWidgetBundle: WidgetBundle {
    var body: some Widget {
        TodayWidget()
        HabitsWidget()   // kind "HabitsWidget" kept, so widgets already on a home screen survive the update
        FocusWidget()
        MahallaWidget()
        StreakWidget()
    }
}
