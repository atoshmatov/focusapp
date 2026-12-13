import WidgetKit
import SwiftUI

// MARK: - Shared data (written by the Kotlin side, see HomeWidgetSink.ios.kt / HomeWidgetSnapshot.kt)

/// Keep in sync with HomeWidgetSnapshot.IOS_APP_GROUP / STORAGE_KEY in shared/.../HomeWidgetSnapshot.kt.
private let appGroupId = "group.uz.toshmatov.focus.FocusApp"
private let storageKey = "uz.toshmatov.focus.home_widget"

struct WidgetHabit: Codable, Hashable {
    let title: String
    let done: Bool
}

struct HabitsSnapshot: Codable {
    let date: String
    let done: Int
    let total: Int
    let streakDays: Int
    let habits: [WidgetHabit]
    let title: String
    let streakLabel: String
    let emptyLabel: String

    static func load() -> HabitsSnapshot? {
        guard let json = UserDefaults(suiteName: appGroupId)?.string(forKey: storageKey),
              let data = json.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(HabitsSnapshot.self, from: data)
    }

    /// Same rule as HomeWidgetSnapshot.forToday on the Kotlin side: a past day resets the ticks, a broken streak drops to 0.
    func forToday(_ now: Date) -> HabitsSnapshot {
        let fmt = DateFormatter()
        fmt.calendar = Calendar(identifier: .gregorian)
        fmt.locale = Locale(identifier: "en_US_POSIX")
        fmt.dateFormat = "yyyy-MM-dd"
        guard let built = fmt.date(from: date) else { return self }
        let cal = Calendar.current
        let today = cal.startOfDay(for: now)
        if cal.startOfDay(for: built) >= today { return self }
        let yesterday = cal.date(byAdding: .day, value: -1, to: today) ?? today
        let kept = cal.startOfDay(for: built) >= yesterday
        return HabitsSnapshot(
            date: fmt.string(from: today),
            done: 0,
            total: total,
            streakDays: kept ? streakDays : 0,
            habits: habits.map { WidgetHabit(title: $0.title, done: false) },
            title: title,
            streakLabel: streakLabel,
            emptyLabel: emptyLabel
        )
    }
}

// MARK: - Timeline

struct HabitsEntry: TimelineEntry {
    let date: Date
    let snapshot: HabitsSnapshot?
}

struct HabitsProvider: TimelineProvider {
    func placeholder(in context: Context) -> HabitsEntry {
        HabitsEntry(date: Date(), snapshot: HabitsSnapshot(
            date: "", done: 1, total: 3, streakDays: 5,
            habits: [WidgetHabit(title: "Habit", done: false), WidgetHabit(title: "Habit", done: true)],
            title: "Today's habits", streakLabel: "5-day streak", emptyLabel: ""
        ))
    }

    func getSnapshot(in context: Context, completion: @escaping (HabitsEntry) -> Void) {
        completion(makeEntry(Date()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<HabitsEntry>) -> Void) {
        let now = Date()
        // The app asks for a reload on every change; this refresh only rolls the widget over to the next day.
        let nextMidnight = Calendar.current.nextDate(after: now, matching: DateComponents(hour: 0, minute: 1), matchingPolicy: .nextTime)
            ?? now.addingTimeInterval(3600)
        completion(Timeline(entries: [makeEntry(now)], policy: .after(nextMidnight)))
    }

    private func makeEntry(_ now: Date) -> HabitsEntry {
        HabitsEntry(date: now, snapshot: HabitsSnapshot.load()?.forToday(now))
    }
}

// MARK: - Views

struct HabitsWidgetView: View {
    @Environment(\.widgetFamily) private var family
    let entry: HabitsEntry

    var body: some View {
        if let s = entry.snapshot {
            VStack(alignment: .leading, spacing: 4) {
                Text(s.title).font(.caption).foregroundStyle(.secondary)
                HStack(alignment: .firstTextBaseline, spacing: 8) {
                    Text("\(s.done)/\(s.total)")
                        .font(.system(size: 30, weight: .bold, design: .rounded))
                        .foregroundStyle(Color.accentColor)
                    Text(s.streakLabel).font(.footnote.weight(.medium)).lineLimit(1)
                }
                if s.habits.isEmpty {
                    Text(s.emptyLabel).font(.footnote).foregroundStyle(.secondary)
                } else {
                    ForEach(Array(s.habits.prefix(family == .systemSmall ? 2 : 4).enumerated()), id: \.offset) { _, habit in
                        Label(habit.title, systemImage: habit.done ? "checkmark.circle.fill" : "circle")
                            .font(.footnote)
                            .lineLimit(1)
                            .foregroundStyle(habit.done ? .secondary : .primary)
                    }
                }
                Spacer(minLength: 0)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        } else {
            // No data yet: the app has not run since install, or the App Group is not set up (see the build notes).
            VStack(spacing: 6) {
                Image(systemName: "checkmark.circle")
                Text("FocusApp").font(.footnote.weight(.semibold))
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
    }
}

struct HabitsWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "HabitsWidget", provider: HabitsProvider()) { entry in
            HabitsWidgetView(entry: entry)
                .containerBackground(.fill.tertiary, for: .widget)
        }
        .configurationDisplayName("FocusApp")
        .description("Habits done today and your current streak")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
