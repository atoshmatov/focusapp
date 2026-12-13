import WidgetKit
import SwiftUI
import AppIntents

// MARK: - Shared data (written by the Kotlin side, see HomeWidgetSink.ios.kt / HomeWidgetSnapshot.kt)

/// Keep in sync with HomeWidgetSnapshot.IOS_APP_GROUP / STORAGE_KEY / PENDING_KEY in shared/.../HomeWidgetSnapshot.kt.
private let appGroupId = "group.uz.toshmatov.focus.FocusApp"
private let storageKey = "uz.toshmatov.focus.home_widget"
private let pendingKey = "uz.toshmatov.focus.home_widget_pending"

struct WidgetHabit: Codable, Hashable {
    let title: String
    let done: Bool
    /// Empty for snapshots written by an older app version (no tick button then).
    let id: String

    init(title: String, done: Bool, id: String = "") {
        self.title = title
        self.done = done
        self.id = id
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        title = try c.decode(String.self, forKey: .title)
        done = try c.decode(Bool.self, forKey: .done)
        id = try c.decodeIfPresent(String.self, forKey: .id) ?? ""
    }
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
    let allDoneLabel: String

    init(date: String, done: Int, total: Int, streakDays: Int, habits: [WidgetHabit],
         title: String, streakLabel: String, emptyLabel: String, allDoneLabel: String = "") {
        self.date = date; self.done = done; self.total = total; self.streakDays = streakDays
        self.habits = habits; self.title = title; self.streakLabel = streakLabel
        self.emptyLabel = emptyLabel; self.allDoneLabel = allDoneLabel
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        date = try c.decode(String.self, forKey: .date)
        done = try c.decode(Int.self, forKey: .done)
        total = try c.decode(Int.self, forKey: .total)
        streakDays = try c.decode(Int.self, forKey: .streakDays)
        habits = try c.decode([WidgetHabit].self, forKey: .habits)
        title = try c.decode(String.self, forKey: .title)
        streakLabel = try c.decode(String.self, forKey: .streakLabel)
        emptyLabel = try c.decode(String.self, forKey: .emptyLabel)
        allDoneLabel = try c.decodeIfPresent(String.self, forKey: .allDoneLabel) ?? ""
    }

    var isAllDone: Bool { total > 0 && done >= total }

    static func load() -> HabitsSnapshot? {
        guard let json = UserDefaults(suiteName: appGroupId)?.string(forKey: storageKey),
              let data = json.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(HabitsSnapshot.self, from: data)
    }

    func save() {
        guard let data = try? JSONEncoder().encode(self), let json = String(data: data, encoding: .utf8) else { return }
        UserDefaults(suiteName: appGroupId)?.set(json, forKey: storageKey)
    }

    /// Optimistic update after a tick from the widget; the app applies the real change next time it runs.
    func markingDone(_ habitId: String) -> HabitsSnapshot {
        guard let target = habits.first(where: { $0.id == habitId }), !target.done else { return self }
        let updated = habits
            .map { $0.id == habitId ? WidgetHabit(title: $0.title, done: true, id: $0.id) : $0 }
            .sorted { !$0.done && $1.done }   // pending first (stable enough for a short list)
        return HabitsSnapshot(date: date, done: min(done + 1, total), total: total, streakDays: streakDays,
                              habits: updated, title: title, streakLabel: streakLabel,
                              emptyLabel: emptyLabel, allDoneLabel: allDoneLabel)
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
            habits: habits.map { WidgetHabit(title: $0.title, done: false, id: $0.id) },
            title: title,
            streakLabel: streakLabel,
            emptyLabel: emptyLabel,
            allDoneLabel: allDoneLabel
        )
    }
}

// MARK: - Tick from the widget (iOS 17+ interactive widgets)

/// The widget extension cannot write the app's habit storage (it lives in the app's own UserDefaults), so a tick
/// updates the shared snapshot right away and queues the habit id in the App Group; the app applies the queue on
/// its next launch / return to foreground (HomeWidgetPublisher.applyPending on the Kotlin side).
struct CompleteHabitIntent: AppIntent {
    static let title: LocalizedStringResource = "Complete habit"
    static let isDiscoverable = false

    @Parameter(title: "Habit id")
    var habitId: String

    init() {}
    init(habitId: String) { self.habitId = habitId }

    func perform() async throws -> some IntentResult {
        if let suite = UserDefaults(suiteName: appGroupId) {
            var queue: [String] = []
            if let raw = suite.string(forKey: pendingKey), let data = raw.data(using: .utf8),
               let ids = try? JSONDecoder().decode([String].self, from: data) {
                queue = ids
            }
            if !queue.contains(habitId) { queue.append(habitId) }
            if let data = try? JSONEncoder().encode(queue), let raw = String(data: data, encoding: .utf8) {
                suite.set(raw, forKey: pendingKey)
            }
        }
        HabitsSnapshot.load()?.forToday(Date()).markingDone(habitId).save()
        return .result()
    }
}

// MARK: - Palette (Calm Organic tokens from shared/.../core/design/theme/Color.kt)

private extension Color {
    init(hex: UInt32) {
        self.init(.sRGB,
                  red: Double((hex >> 16) & 0xFF) / 255,
                  green: Double((hex >> 8) & 0xFF) / 255,
                  blue: Double(hex & 0xFF) / 255,
                  opacity: 1)
    }
}

private struct Palette {
    let background, backgroundDone, surface, text, muted, doneText, accent, track, checkEmpty, amber: Color

    static func forScheme(_ scheme: ColorScheme) -> Palette {
        if scheme == .dark {
            return Palette(
                background: Color(hex: 0x0D1613), backgroundDone: Color(hex: 0x1D2F28), surface: Color(hex: 0x15221D),
                text: Color(hex: 0xF4F7F5), muted: Color(hex: 0xA3B2A9), doneText: Color(hex: 0x7D8E85),
                accent: Color(hex: 0x58C982), track: Color(hex: 0x24362E), checkEmpty: Color(hex: 0xA3B2A9),
                amber: Color(hex: 0xE5943B))
        }
        return Palette(
            background: Color(hex: 0xF1F4EE), backgroundDone: Color(hex: 0xDEEFE2), surface: Color.white,
            text: Color(hex: 0x102119), muted: Color(hex: 0x2C3B33), doneText: Color(hex: 0x6B8071),
            accent: Color(hex: 0x297346), track: Color(hex: 0xDFE9DF), checkEmpty: Color(hex: 0x7E9E83),
            amber: Color(hex: 0xC46A18))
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
            habits: [WidgetHabit(title: "Habit", done: false), WidgetHabit(title: "Habit", done: false), WidgetHabit(title: "Habit", done: true)],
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

// MARK: - Pieces

private struct ProgressRing: View {
    let snapshot: HabitsSnapshot
    let palette: Palette
    var size: CGFloat
    var lineWidth: CGFloat
    var numberSize: CGFloat

    private var fraction: Double { snapshot.total == 0 ? 0 : min(1, Double(snapshot.done) / Double(snapshot.total)) }

    var body: some View {
        ZStack {
            Circle().stroke(palette.track, lineWidth: lineWidth)
            Circle()
                .trim(from: 0, to: fraction)
                .stroke(palette.accent, style: StrokeStyle(lineWidth: lineWidth, lineCap: .round))
                .rotationEffect(.degrees(-90))
            HStack(alignment: .firstTextBaseline, spacing: 0) {
                Text("\(snapshot.done)")
                    .font(.system(size: numberSize, weight: .bold, design: .rounded))
                    .foregroundStyle(palette.text)
                if snapshot.total > 0 {
                    Text("/\(snapshot.total)")
                        .font(.system(size: numberSize * 0.6, weight: .medium, design: .rounded))
                        .foregroundStyle(palette.muted)
                }
            }
            .minimumScaleFactor(0.6)
            .lineLimit(1)
        }
        .frame(width: size, height: size)
        .padding(lineWidth / 2)
    }
}

private struct StreakChip: View {
    let label: String
    let palette: Palette

    var body: some View {
        HStack(spacing: 3) {
            Image(systemName: "flame.fill").font(.system(size: 11, weight: .bold))
            Text(label).font(.system(size: 12, weight: .bold, design: .rounded)).lineLimit(1)
        }
        .foregroundStyle(palette.amber)
        .padding(.horizontal, 8)
        .padding(.vertical, 3)
        .background(palette.amber.opacity(0.14), in: Capsule())
    }
}

private struct HabitRow: View {
    let habit: WidgetHabit
    let palette: Palette
    var height: CGFloat

    var body: some View {
        HStack(spacing: 0) {
            checkbox
            Text(habit.title)
                .font(.system(size: 13, weight: .medium))
                .strikethrough(habit.done)
                .foregroundStyle(habit.done ? palette.doneText : palette.text)
                .lineLimit(1)
                .padding(.trailing, 10)
            Spacer(minLength: 0)
        }
        .frame(height: height)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(palette.surface, in: RoundedRectangle(cornerRadius: 14, style: .continuous))
    }

    @ViewBuilder private var checkbox: some View {
        let icon = Image(systemName: habit.done ? "checkmark.circle.fill" : "circle")
            .font(.system(size: 19, weight: .regular))
            .foregroundStyle(habit.done ? palette.accent : palette.checkEmpty)
            .frame(width: 34, height: height)
        if habit.done || habit.id.isEmpty {
            icon
        } else {
            // Interactive widgets (iOS 17+): ticking works without opening the app.
            Button(intent: CompleteHabitIntent(habitId: habit.id)) { icon.contentShape(Rectangle()) }
                .buttonStyle(.plain)
        }
    }
}

private struct AllDoneBanner: View {
    let text: String
    let palette: Palette

    var body: some View {
        HStack(spacing: 10) {
            Image(systemName: "checkmark.circle.fill").font(.system(size: 20)).foregroundStyle(palette.accent)
            Text(text).font(.system(size: 13, weight: .medium)).foregroundStyle(palette.text).lineLimit(2)
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 10)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(palette.surface, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
    }
}

private struct HabitList: View {
    let habits: [WidgetHabit]
    let maxRows: Int
    let rowHeight: CGFloat
    let palette: Palette

    var body: some View {
        VStack(spacing: 4) {
            ForEach(Array(habits.prefix(maxRows).enumerated()), id: \.offset) { _, habit in
                HabitRow(habit: habit, palette: palette, height: rowHeight)
            }
        }
    }
}

private struct EmptyMessage: View {
    let text: String
    let palette: Palette
    var centered = true

    var body: some View {
        Text(text)
            .font(.system(size: 13, weight: .medium))
            .foregroundStyle(palette.muted)
            .multilineTextAlignment(centered ? .center : .leading)
            .lineLimit(4)
    }
}

// MARK: - Layouts

struct HabitsWidgetView: View {
    @Environment(\.widgetFamily) private var family
    @Environment(\.colorScheme) private var scheme
    let entry: HabitsEntry

    var body: some View {
        let palette = Palette.forScheme(scheme)
        if let s = entry.snapshot {
            switch family {
            case .accessoryCircular:
                accessory(s)
            case .systemMedium:
                medium(s, palette)
            case .systemLarge:
                large(s, palette)
            default:
                small(s, palette)
            }
        } else if family == .accessoryCircular {
            Image(systemName: "checkmark.circle")
        } else {
            // No data yet: the app has not run since install, or the App Group is not set up (see the build notes).
            VStack(spacing: 6) {
                Image(systemName: "checkmark.circle").foregroundStyle(palette.accent)
                Text("FocusApp").font(.footnote.weight(.semibold)).foregroundStyle(palette.text)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
    }

    // Lock screen: the ring as a system gauge.
    private func accessory(_ s: HabitsSnapshot) -> some View {
        Gauge(value: Double(s.done), in: 0...Double(max(s.total, 1))) {
            Image(systemName: "checkmark")
        } currentValueLabel: {
            Text("\(s.done)")
        }
        .gaugeStyle(.accessoryCircularCapacity)
    }

    private func small(_ s: HabitsSnapshot, _ p: Palette) -> some View {
        Group {
            if s.total == 0 {
                EmptyMessage(text: s.emptyLabel, palette: p)
            } else {
                VStack(spacing: 8) {
                    ProgressRing(snapshot: s, palette: p, size: 70, lineWidth: 7, numberSize: 22)
                    if s.streakDays > 0 { StreakChip(label: "\(s.streakDays)", palette: p) }
                }
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private func medium(_ s: HabitsSnapshot, _ p: Palette) -> some View {
        HStack(spacing: 14) {
            VStack(spacing: 6) {
                ProgressRing(snapshot: s, palette: p, size: 62, lineWidth: 6, numberSize: 20)
                if s.total > 0 && s.streakDays > 0 { StreakChip(label: "\(s.streakDays)", palette: p) }
            }
            if s.total == 0 {
                EmptyMessage(text: s.emptyLabel, palette: p, centered: false)
                Spacer(minLength: 0)
            } else if s.isAllDone {
                AllDoneBanner(text: s.allDoneLabel.isEmpty ? s.title : s.allDoneLabel, palette: p)
            } else {
                HabitList(habits: s.habits, maxRows: 3, rowHeight: 28, palette: p)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private func large(_ s: HabitsSnapshot, _ p: Palette) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 12) {
                ProgressRing(snapshot: s, palette: p, size: 54, lineWidth: 6, numberSize: 17)
                VStack(alignment: .leading, spacing: 4) {
                    Text(s.title).font(.system(size: 16, weight: .bold)).foregroundStyle(p.text).lineLimit(1)
                    if s.streakDays > 0 { StreakChip(label: s.streakLabel, palette: p) }
                }
                Spacer(minLength: 0)
            }
            if s.total == 0 {
                Spacer(minLength: 0)
                HStack { Spacer(minLength: 0); EmptyMessage(text: s.emptyLabel, palette: p); Spacer(minLength: 0) }
                Spacer(minLength: 0)
            } else if s.isAllDone {
                AllDoneBanner(text: s.allDoneLabel.isEmpty ? s.title : s.allDoneLabel, palette: p)
                HabitList(habits: s.habits, maxRows: 5, rowHeight: 28, palette: p)
                Spacer(minLength: 0)
            } else {
                HabitList(habits: s.habits, maxRows: 7, rowHeight: 28, palette: p)
                Spacer(minLength: 0)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
    }
}

struct HabitsWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "HabitsWidget", provider: HabitsProvider()) { entry in
            HabitsWidgetBackground(entry: entry)
        }
        .configurationDisplayName("FocusApp")
        .description("Habits done today and your current streak")
        .supportedFamilies([.systemSmall, .systemMedium, .systemLarge, .accessoryCircular])
        .contentMarginsDisabled()
    }
}

/// Adds the Calm Organic background (a mint tint once everything is done) and the content margins.
private struct HabitsWidgetBackground: View {
    @Environment(\.widgetFamily) private var family
    @Environment(\.colorScheme) private var scheme
    let entry: HabitsEntry

    var body: some View {
        let palette = Palette.forScheme(scheme)
        let tint = (entry.snapshot?.isAllDone ?? false) ? palette.backgroundDone : palette.background
        HabitsWidgetView(entry: entry)
            .padding(family == .systemSmall ? 12 : 14)
            .containerBackground(for: .widget) {
                if family == .accessoryCircular { Color.clear } else { tint }
            }
    }
}
