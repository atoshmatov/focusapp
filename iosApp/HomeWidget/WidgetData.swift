import WidgetKit
import SwiftUI
import AppIntents

// MARK: - Brand (name / logo still being decided: change them only here)

enum WidgetBrand {
    static let name = "FocusApp"
    /// SF Symbol used as the brand mark in widget headers.
    static let logoSymbol = "leaf.fill"
    /// URL scheme the app handles (iosApp/Info.plist CFBundleURLTypes, iOSApp.onOpenURL).
    static let scheme = "focusapp"

    static func url(_ target: String) -> URL { URL(string: "\(scheme)://widget/\(target)")! }
}

// MARK: - Shared data (written by the Kotlin side, see HomeWidgetSink.ios.kt / HomeWidgetSnapshot.kt)

/// Keep in sync with HomeWidgetSnapshot.IOS_APP_GROUP / STORAGE_KEY / PENDING_KEY in shared/.../HomeWidgetSnapshot.kt.
let appGroupId = "group.uz.toshmatov.focus.FocusApp"
private let storageKey = "uz.toshmatov.focus.home_widget"
private let pendingKey = "uz.toshmatov.focus.home_widget_pending"

private extension KeyedDecodingContainer {
    func value<T: Decodable>(_ key: Key, _ fallback: T) -> T { ((try? decodeIfPresent(T.self, forKey: key)) ?? nil) ?? fallback }
}

struct WidgetHabit: Codable, Hashable {
    var title: String
    var done: Bool
    /// Empty for snapshots written by an older app version (no tick button then).
    var id: String = ""
    /// HabitIcons id and HabitTone name, as in the app (empty for older snapshots).
    var icon: String = ""
    var tone: String = ""

    init(title: String, done: Bool, id: String = "", icon: String = "", tone: String = "") {
        self.title = title; self.done = done; self.id = id; self.icon = icon; self.tone = tone
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        title = try c.decode(String.self, forKey: .title)
        done = try c.decode(Bool.self, forKey: .done)
        id = c.value(.id, "")
        icon = c.value(.icon, "")
        tone = c.value(.tone, "")
    }
}

/// One day of the streak widget's mini week: dow 1 = Monday ... 7 = Sunday.
struct WidgetDay: Codable, Hashable {
    var dow: Int
    var minutes: Int
    var shielded: Bool = false
    var focused: Bool { minutes > 0 }

    init(dow: Int, minutes: Int, shielded: Bool = false) { self.dow = dow; self.minutes = minutes; self.shielded = shielded }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        dow = c.value(.dow, 1); minutes = c.value(.minutes, 0); shielded = c.value(.shielded, false)
    }
}

/// Mirrors WidgetExtraStrings (texts of the focus / mahalla / streak widgets).
struct WidgetExtraStrings: Codable, Hashable {
    var focusTitle = "", focusCta = "", minutesShort = "", goalTemplate = "", mahallaTitle = "", buildingsTemplate = ""
    var mahallaFresh = "", mahallaEmpty = "", mahallaFadedTitle = "", mahallaFadedBody = "", streakTitle = ""
    var daysUnit = "", shieldsTemplate = "", weekTitle = "", streakEmpty = ""

    init() {}

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        focusTitle = c.value(.focusTitle, ""); focusCta = c.value(.focusCta, ""); minutesShort = c.value(.minutesShort, "")
        goalTemplate = c.value(.goalTemplate, ""); mahallaTitle = c.value(.mahallaTitle, "")
        buildingsTemplate = c.value(.buildingsTemplate, ""); mahallaFresh = c.value(.mahallaFresh, "")
        mahallaEmpty = c.value(.mahallaEmpty, ""); mahallaFadedTitle = c.value(.mahallaFadedTitle, "")
        mahallaFadedBody = c.value(.mahallaFadedBody, ""); streakTitle = c.value(.streakTitle, "")
        daysUnit = c.value(.daysUnit, ""); shieldsTemplate = c.value(.shieldsTemplate, "")
        weekTitle = c.value(.weekTitle, ""); streakEmpty = c.value(.streakEmpty, "")
    }
}

/// Mirrors HomeWidgetSnapshot. Every field is kept (and re-encoded on save) so nothing written by Kotlin is lost.
struct HabitsSnapshot: Codable {
    var date: String
    var done: Int
    var total: Int
    var streakDays: Int
    var habits: [WidgetHabit]
    var title: String
    var streakLabel: String
    var emptyLabel: String
    var allDoneLabel = ""
    var todayLabel = ""
    var progressTemplate = ""
    var addHabitLabel = ""
    var focusMinutesToday = 0
    var dailyGoalMinutes = 0
    var shields = 0
    var week: [WidgetDay] = []
    var weekdayLabels: [String] = []
    var mahallaBuildings = 0
    var lastFocusDate: String? = nil
    var decayEnabled = true
    var shieldDays = 0
    var mahallaDecay = "NONE"
    var extra = WidgetExtraStrings()

    init(date: String, done: Int, total: Int, streakDays: Int, habits: [WidgetHabit],
         title: String, streakLabel: String, emptyLabel: String) {
        self.date = date; self.done = done; self.total = total; self.streakDays = streakDays
        self.habits = habits; self.title = title; self.streakLabel = streakLabel; self.emptyLabel = emptyLabel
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
        allDoneLabel = c.value(.allDoneLabel, ""); todayLabel = c.value(.todayLabel, "")
        progressTemplate = c.value(.progressTemplate, ""); addHabitLabel = c.value(.addHabitLabel, "")
        focusMinutesToday = c.value(.focusMinutesToday, 0); dailyGoalMinutes = c.value(.dailyGoalMinutes, 0)
        shields = c.value(.shields, 0); week = c.value(.week, []); weekdayLabels = c.value(.weekdayLabels, [])
        mahallaBuildings = c.value(.mahallaBuildings, 0); lastFocusDate = c.value(.lastFocusDate, nil)
        decayEnabled = c.value(.decayEnabled, true); shieldDays = c.value(.shieldDays, 0)
        mahallaDecay = c.value(.mahallaDecay, "NONE"); extra = c.value(.extra, WidgetExtraStrings())
    }

    var isAllDone: Bool { total > 0 && done >= total }
    var progressLabel: String {
        progressTemplate.replacingOccurrences(of: "{done}", with: "\(done)").replacingOccurrences(of: "{total}", with: "\(total)")
    }
    var fraction: Double { total == 0 ? 0 : min(1, Double(done) / Double(total)) }
    var focusFraction: Double { dailyGoalMinutes <= 0 ? 0 : min(1, Double(focusMinutesToday) / Double(dailyGoalMinutes)) }
    var isDecayed: Bool { mahallaDecay != "NONE" }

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
        var copy = self
        copy.habits = habits
            .map { $0.id == habitId ? WidgetHabit(title: $0.title, done: true, id: $0.id, icon: $0.icon, tone: $0.tone) : $0 }
            .sorted { !$0.done && $1.done }   // pending first (stable enough for a short list)
        copy.done = min(done + 1, total)
        return copy
    }

    /// Same rule as HomeWidgetSnapshot.forToday on the Kotlin side: a past day resets the ticks and today's focus,
    /// a broken streak drops to 0, the mini week rolls forward and the mahalla decay is re-evaluated.
    func forToday(_ now: Date) -> HabitsSnapshot {
        let fmt = Self.dayFormatter
        guard let built = fmt.date(from: date) else { return self }
        let cal = Calendar(identifier: .gregorian)
        let today = cal.startOfDay(for: now)
        let builtDay = cal.startOfDay(for: built)
        if builtDay >= today { return self }
        let gap = min(7, cal.dateComponents([.day], from: builtDay, to: today).day ?? 0)
        var copy = self
        copy.date = fmt.string(from: today)
        copy.done = 0
        copy.habits = habits.map { WidgetHabit(title: $0.title, done: false, id: $0.id, icon: $0.icon, tone: $0.tone) }
        copy.streakDays = gap <= 1 ? streakDays : 0
        copy.focusMinutesToday = 0
        if !week.isEmpty {
            let added = (0..<gap).reversed().map { back -> WidgetDay in
                let day = cal.date(byAdding: .day, value: -back, to: today) ?? today
                let weekday = cal.component(.weekday, from: day) // 1 = Sunday
                return WidgetDay(dow: weekday == 1 ? 7 : weekday - 1, minutes: 0)
            }
            copy.week = Array(week.dropFirst(gap)) + added
        }
        copy.mahallaDecay = Self.decay(lastFocusDate, today: today, enabled: decayEnabled, shieldDays: shieldDays)
        return copy
    }

    /// Mirrors decayLevelFor (feature/mahalla/MahallaDecay.kt): 0-2 days fresh, 3-5 faded, 6+ overgrown.
    static func decay(_ last: String?, today: Date, enabled: Bool, shieldDays: Int) -> String {
        guard enabled, let last, let lastDate = dayFormatter.date(from: last) else { return "NONE" }
        let cal = Calendar(identifier: .gregorian)
        let days = max(0, (cal.dateComponents([.day], from: cal.startOfDay(for: lastDate), to: today).day ?? 0) - max(0, shieldDays))
        return days >= 6 ? "OVERGROWN" : days >= 3 ? "FADED" : "NONE"
    }

    static let dayFormatter: DateFormatter = {
        let fmt = DateFormatter()
        fmt.calendar = Calendar(identifier: .gregorian)
        fmt.locale = Locale(identifier: "en_US_POSIX")
        fmt.dateFormat = "yyyy-MM-dd"
        return fmt
    }()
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

// MARK: - Timeline

struct HabitsEntry: TimelineEntry {
    let date: Date
    /// nil = the app has not published anything yet (or the App Group is not provisioned).
    let snapshot: HabitsSnapshot?
    /// Widget gallery / placeholder: draw [WidgetSamples.snapshot] instead.
    var isSample = false
}

struct HabitsProvider: TimelineProvider {
    func placeholder(in context: Context) -> HabitsEntry {
        HabitsEntry(date: Date(), snapshot: WidgetSamples.snapshot(), isSample: true)
    }

    func getSnapshot(in context: Context, completion: @escaping (HabitsEntry) -> Void) {
        // The gallery shows a lively sample until the app has real data to show.
        let real = makeEntry(Date())
        completion(context.isPreview && real.snapshot == nil ? placeholder(in: context) : real)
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

/// Localized sample data for the widget gallery and placeholders (device language: uz / ru / en).
enum WidgetSamples {
    static var lang: String {
        let code = Locale.preferredLanguages.first?.prefix(2) ?? "en"
        return ["uz", "ru"].contains(String(code)) ? String(code) : "en"
    }

    static func snapshot() -> HabitsSnapshot {
        let names: [String]
        switch lang {
        case "uz": names = ["Kitob oʻqish", "Ertalabki mashq", "8 stakan suv", "Meditatsiya"]
        case "ru": names = ["Чтение", "Зарядка", "8 стаканов воды", "Медитация"]
        default: names = ["Read 20 minutes", "Morning workout", "Drink water", "Meditate"]
        }
        let icons = [("book", "TEAL"), ("dumbbell", "CORAL"), ("water", "SKY"), ("meditation", "LAVENDER")]
        var s = HabitsSnapshot(
            date: HabitsSnapshot.dayFormatter.string(from: Date()), done: 2, total: 4, streakDays: 12,
            habits: zip(names, icons).enumerated().map { i, p in WidgetHabit(title: p.0, done: i >= 2, id: "", icon: p.1.0, tone: p.1.1) },
            title: text(uz: "Bugungi odatlar", ru: "Привычки на сегодня", en: "Today's habits"),
            streakLabel: text(uz: "12 kunlik streak", ru: "Серия: 12 дн.", en: "12-day streak"),
            emptyLabel: ""
        )
        s.todayLabel = text(uz: "bugun", ru: "сегодня", en: "today")
        s.progressTemplate = text(uz: "{done} / {total} bajarildi", ru: "Выполнено {done} из {total}", en: "{done} of {total} done")
        s.focusMinutesToday = 75
        s.dailyGoalMinutes = 120
        s.shields = 1
        s.week = [7, 1, 2, 3, 4, 5, 6].enumerated().map { i, d in WidgetDay(dow: d, minutes: i == 3 ? 0 : 25, shielded: i == 3) }
        s.weekdayLabels = lang == "ru" ? ["Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"]
            : lang == "uz" ? ["Du", "Se", "Ch", "Pa", "Ju", "Sh", "Ya"] : ["Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"]
        s.mahallaBuildings = 7
        s.extra = noDataExtra()
        return s
    }

    /// Texts used when the app has not published a snapshot yet.
    static func noDataExtra() -> WidgetExtraStrings {
        var x = WidgetExtraStrings()
        x.focusTitle = text(uz: "Fokus", ru: "Фокус", en: "Focus")
        x.focusCta = text(uz: "Boshlash", ru: "Начать", en: "Start")
        x.minutesShort = text(uz: "daq", ru: "мин", en: "min")
        x.goalTemplate = text(uz: "Maqsad: {n} daq", ru: "Цель: {n} мин", en: "Goal: {n} min")
        x.mahallaTitle = text(uz: "Mening mahallam", ru: "Моя махалля", en: "My mahalla")
        x.buildingsTemplate = text(uz: "{n} ta bino", ru: "Зданий: {n}", en: "{n} buildings")
        x.mahallaFresh = text(uz: "Mahalla gullab-yashnamoqda", ru: "Махалля процветает", en: "Your mahalla is thriving")
        x.mahallaEmpty = text(uz: "Birinchi pomodoro — birinchi bino", ru: "Первый помодоро — первое здание", en: "First pomodoro, first building")
        x.mahallaFadedTitle = text(uz: "Sizni sogʻindik", ru: "Мы по вам скучали", en: "We missed you")
        x.mahallaFadedBody = text(uz: "Bitta pomodoro, mahalla yana jonlanadi", ru: "Один помодоро, и махалля оживёт", en: "One pomodoro and the mahalla comes alive again")
        x.streakTitle = text(uz: "Streak", ru: "Серия", en: "Streak")
        x.daysUnit = text(uz: "kun", ru: "дн.", en: "days")
        x.weekTitle = text(uz: "Bu hafta", ru: "Эта неделя", en: "This week")
        x.streakEmpty = text(uz: "Bugun boshlang — streak shu yerdan", ru: "Начните сегодня — серия начнётся здесь", en: "Start today — your streak begins here")
        return x
    }

    /// Call to action of the no-data state ("open today's habits").
    static var openToday: String { text(uz: "Bugungi odatlaringizni oching", ru: "Откройте привычки на сегодня", en: "Open today's habits") }
    static var openTodayShort: String { text(uz: "Bugunni ochish", ru: "Открыть день", en: "Open today") }

    static func text(uz: String, ru: String, en: String) -> String { lang == "uz" ? uz : lang == "ru" ? ru : en }
}
