import WidgetKit
import SwiftUI

// Five widgets, one design language (see WidgetArt.swift), same characters as the Android Glance widgets:
// Bugun (ring + streak), Odatlar (interactive list), Pomodoro (focus minutes + start), Mahalla (street), Streak.

private func config<V: View>(_ kind: String, _ name: String, _ description: String, _ families: [WidgetFamily],
                             @ViewBuilder _ content: @escaping (HabitsEntry) -> V) -> some WidgetConfiguration {
    StaticConfiguration(kind: kind, provider: HabitsProvider()) { entry in content(entry) }
        .configurationDisplayName(name)
        .description(description)
        .supportedFamilies(families)
        .contentMarginsDisabled()
}

private func t(_ uz: String, _ ru: String, _ en: String) -> String { WidgetSamples.text(uz: uz, ru: ru, en: en) }

/// Background + padding + deep link shared by every widget.
struct Shell<Content: View>: View {
    @Environment(\.colorScheme) private var scheme
    let family: WidgetFamily
    var done = false
    let target: String
    @ViewBuilder let content: (Palette) -> Content

    var body: some View {
        let p = Palette.of(scheme)
        content(p)
            .padding(family == .systemSmall ? 14 : 16)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .widgetURL(WidgetBrand.url(target))
            .containerBackground(for: .widget) {
                if family == .accessoryCircular { Color.clear } else { OrganicBackground(palette: p, done: done) }
            }
    }
}

/// No data yet (app not opened since install, or App Group not provisioned): an invitation, never a bare name.
private struct NoDataView: View {
    let family: WidgetFamily
    let palette: Palette
    var message = WidgetSamples.openToday
    var cta = WidgetSamples.openTodayShort
    var symbol = "arrow.up.forward"

    var body: some View {
        if family == .systemSmall {
            VStack(spacing: 6) {
                SproutArt(palette: palette).frame(maxHeight: .infinity)
                CtaPill(label: cta, symbol: symbol, palette: palette, fill: true)
            }
        } else {
            HStack(spacing: 14) {
                SproutArt(palette: palette).frame(maxWidth: 110)
                VStack(alignment: .leading, spacing: 10) {
                    Text(message).font(.system(size: 16, weight: .semibold, design: .serif)).foregroundStyle(palette.text).lineLimit(3)
                    CtaPill(label: cta, symbol: symbol, palette: palette)
                }
                Spacer(minLength: 0)
            }
        }
    }
}

/// Reads the widget family from the environment and hands it to a view.
struct FamilyReader<V: View>: View {
    @Environment(\.widgetFamily) private var family
    @ViewBuilder let content: (WidgetFamily) -> V
    var body: some View { content(family) }
}

private func snap(_ e: HabitsEntry) -> HabitsSnapshot? { e.isSample ? WidgetSamples.snapshot() : e.snapshot }

// MARK: - Bugun

private struct RingCenter: View {
    let s: HabitsSnapshot
    let size: CGFloat
    let palette: Palette
    var body: some View {
        if s.total == 0 {
            SproutArt(palette: palette).frame(width: size * 0.62)
        } else if s.isAllDone {
            BloomArt(palette: palette).frame(width: size * 0.66)
        } else {
            VStack(spacing: 0) {
                SerifNumber(main: "\(s.done)", suffix: "/\(s.total)", size: max(18, min(40, size * 0.3)), palette: palette)
                if size >= 84, !s.todayLabel.isEmpty {
                    Text(s.todayLabel).font(.system(size: 11, weight: .medium)).foregroundStyle(palette.muted)
                }
            }
        }
    }
}

struct TodayWidgetView: View {
    let entry: HabitsEntry
    let family: WidgetFamily

    var body: some View {
        let s = snap(entry)
        Shell(family: family, done: s?.isAllDone ?? false, target: "home") { p in
            if family == .accessoryCircular {
                Gauge(value: Double(s?.done ?? 0), in: 0...Double(max(s?.total ?? 1, 1))) {
                    Image(systemName: WidgetBrand.logoSymbol)
                } currentValueLabel: { Text("\(s?.done ?? 0)") }
                .gaugeStyle(.accessoryCircularCapacity)
            } else if let s {
                if family == .systemSmall {
                    VStack(spacing: 6) {
                        NiholRing(fraction: s.fraction, size: 104, palette: p) { RingCenter(s: s, size: 104, palette: p) }
                        if s.total == 0 {
                            Text(s.addHabitLabel.isEmpty ? s.title : s.addHabitLabel).font(.system(size: 12, weight: .bold)).foregroundStyle(p.accent).lineLimit(1)
                        } else if s.streakDays > 0 {
                            StreakPill(label: "\(s.streakDays)", palette: p)
                        } else {
                            Text(s.progressLabel).font(.system(size: 12, weight: .medium)).foregroundStyle(p.muted).lineLimit(1)
                        }
                    }
                } else {
                    HStack(spacing: 16) {
                        NiholRing(fraction: s.fraction, size: 126, palette: p) { RingCenter(s: s, size: 126, palette: p) }
                        VStack(alignment: .leading, spacing: 6) {
                            Text(s.title).font(.system(size: 18, weight: .semibold, design: .serif)).foregroundStyle(p.text).lineLimit(1)
                            Text(s.total == 0 ? s.emptyLabel : s.isAllDone ? (s.allDoneLabel.isEmpty ? s.progressLabel : s.allDoneLabel) : s.progressLabel)
                                .font(.system(size: 13, weight: .medium)).foregroundStyle(p.muted).lineLimit(2)
                            if s.streakDays > 0 { StreakPill(label: s.streakLabel, palette: p).padding(.top, 4) }
                        }
                        Spacer(minLength: 0)
                    }
                }
            } else {
                NoDataView(family: family, palette: p)
            }
        }
    }
}

struct TodayWidget: Widget {
    var body: some WidgetConfiguration {
        config("TodayWidget", t("Bugun", "Сегодня", "Today"), t("Kun bir qarashda: odatlar halqasi va streak", "День одним взглядом: кольцо привычек и серия", "Your day at a glance: habit ring and streak"),
               [.systemSmall, .systemMedium, .accessoryCircular]) { e in FamilyReader { TodayWidgetView(entry: e, family: $0) } }
    }
}

// MARK: - Odatlar

struct HabitsWidgetView: View {
    let entry: HabitsEntry
    let family: WidgetFamily

    var body: some View {
        let s = snap(entry)
        Shell(family: family, done: s?.isAllDone ?? false, target: "habits") { p in
            if let s { content(s, p) } else { NoDataView(family: family, palette: p) }
        }
    }

    @ViewBuilder private func content(_ s: HabitsSnapshot, _ p: Palette) -> some View {
        switch family {
        case .systemSmall:
            VStack(alignment: .leading, spacing: 8) {
                WidgetHeader(title: s.title, size: 13, palette: p)
                if s.total == 0 { empty(s, p, compact: true) }
                else if s.isAllDone { celebrate(s, p, compact: true) }
                else { list(s, p, rows: 2, height: 40, check: false); Spacer(minLength: 0) }
            }
        case .systemLarge:
            VStack(alignment: .leading, spacing: 14) {
                HStack(spacing: 16) {
                    NiholRing(fraction: s.fraction, size: 96, palette: p) { RingCenter(s: s, size: 96, palette: p) }
                    VStack(alignment: .leading, spacing: 4) {
                        WidgetHeader(title: s.title, size: 19, palette: p)
                        Text(s.total == 0 ? s.emptyLabel : s.isAllDone ? s.allDoneLabel : s.progressLabel)
                            .font(.system(size: 13, weight: .medium)).foregroundStyle(p.muted).lineLimit(2)
                        if s.streakDays > 0 { StreakPill(label: s.streakLabel, palette: p).padding(.top, 4) }
                    }
                }
                if s.total == 0 { empty(s, p, compact: false) } else { list(s, p, rows: 5, height: 44, check: true) }
                Spacer(minLength: 0)
            }
        default:
            HStack(spacing: 14) {
                NiholRing(fraction: s.fraction, size: 118, palette: p) { RingCenter(s: s, size: 118, palette: p) }
                VStack(alignment: .leading, spacing: 8) {
                    WidgetHeader(title: s.title, size: 14, palette: p) { if s.streakDays > 0 { StreakPill(label: "\(s.streakDays)", palette: p) } }
                    if s.total == 0 {
                        Text(s.emptyLabel).font(.system(size: 12, weight: .medium)).foregroundStyle(p.muted).lineLimit(2)
                        Link(destination: WidgetBrand.url("habits")) { CtaPill(label: s.addHabitLabel, symbol: "plus", palette: p) }
                    } else if s.isAllDone {
                        HStack(spacing: 8) {
                            BloomArt(palette: p).frame(width: 40)
                            Text(s.allDoneLabel).font(.system(size: 13, weight: .bold)).foregroundStyle(p.text).lineLimit(2)
                        }
                        .padding(12).frame(maxWidth: .infinity, alignment: .leading)
                        .background(p.chip, in: RoundedRectangle(cornerRadius: 20, style: .continuous))
                    } else {
                        list(s, p, rows: 2, height: 40, check: true)
                    }
                    Spacer(minLength: 0)
                }
            }
        }
    }

    private func list(_ s: HabitsSnapshot, _ p: Palette, rows: Int, height: CGFloat, check: Bool) -> some View {
        VStack(spacing: 6) {
            ForEach(Array(s.habits.prefix(rows).enumerated()), id: \.offset) { _, h in
                HabitChip(habit: h, height: height, palette: p, showCheck: check)
            }
        }
    }

    private func empty(_ s: HabitsSnapshot, _ p: Palette, compact: Bool) -> some View {
        VStack(spacing: compact ? 4 : 10) {
            SproutArt(palette: p).frame(maxHeight: compact ? .infinity : 120)
            if !compact { Text(s.emptyLabel).font(.system(size: 13, weight: .medium)).foregroundStyle(p.muted).multilineTextAlignment(.center) }
            CtaPill(label: s.addHabitLabel.isEmpty ? "+" : s.addHabitLabel, symbol: "plus", palette: p, fill: compact)
        }
        .frame(maxWidth: .infinity)
    }

    private func celebrate(_ s: HabitsSnapshot, _ p: Palette, compact: Bool) -> some View {
        let text = s.allDoneLabel.isEmpty ? s.title : s.allDoneLabel
        let shown = compact && text.contains("!") ? String(text[...text.firstIndex(of: "!")!]) : text
        return VStack(spacing: 2) {
            BloomArt(palette: p).frame(maxHeight: .infinity)
            Text(shown).font(.system(size: 13, weight: .bold)).foregroundStyle(p.text).lineLimit(1)
        }
        .frame(maxWidth: .infinity)
    }
}

struct HabitsWidget: Widget {
    var body: some WidgetConfiguration {
        config("HabitsWidget", t("Odatlar", "Привычки", "Habits"), t("Bugungi odatlarni bosh ekrandan belgilang", "Отмечайте привычки прямо с главного экрана", "Tick today's habits right from the home screen"),
               [.systemSmall, .systemMedium, .systemLarge]) { e in FamilyReader { HabitsWidgetView(entry: e, family: $0) } }
    }
}

// MARK: - Pomodoro

struct FocusWidgetView: View {
    let entry: HabitsEntry
    let family: WidgetFamily

    var body: some View {
        let s = snap(entry)
        let x = s?.extra ?? WidgetSamples.noDataExtra()
        Shell(family: family, done: (s?.focusFraction ?? 0) >= 1, target: "focus") { p in
            let minutes = s?.focusMinutesToday ?? 0
            let center = VStack(spacing: 0) {
                SerifNumber(main: "\(minutes)", size: family == .systemSmall ? 28 : 36, palette: p)
                Text(x.minutesShort).font(.system(size: 11, weight: .medium)).foregroundStyle(p.muted)
            }
            if family == .systemSmall {
                VStack(spacing: 8) {
                    NiholRing(fraction: s?.focusFraction ?? 0, size: 88, palette: p, warm: true) { center }
                    CtaPill(label: x.focusCta, symbol: "play.fill", palette: p, fill: true)
                }
            } else {
                HStack(spacing: 16) {
                    NiholRing(fraction: s?.focusFraction ?? 0, size: 126, palette: p, warm: true) { center }
                    VStack(alignment: .leading, spacing: 6) {
                        Text(x.focusTitle).font(.system(size: 18, weight: .semibold, design: .serif)).foregroundStyle(p.text)
                        if let s, s.dailyGoalMinutes > 0, !x.goalTemplate.isEmpty {
                            Text(x.goalTemplate.replacingOccurrences(of: "{n}", with: "\(s.dailyGoalMinutes)"))
                                .font(.system(size: 13, weight: .medium)).foregroundStyle(p.muted)
                        }
                        CtaPill(label: x.focusCta, symbol: "play.fill", palette: p).padding(.top, 4)
                    }
                    Spacer(minLength: 0)
                }
            }
        }
    }
}

struct FocusWidget: Widget {
    var body: some WidgetConfiguration {
        config("FocusWidget", "Pomodoro", t("Bugungi fokus daqiqalari va boshlash tugmasi", "Минуты фокуса за сегодня и кнопка старта", "Today's focus minutes and a start button"),
               [.systemSmall, .systemMedium]) { e in FamilyReader { FocusWidgetView(entry: e, family: $0) } }
    }
}

// MARK: - Mahalla

struct MahallaWidgetView: View {
    let entry: HabitsEntry
    let family: WidgetFamily

    var body: some View {
        let s = snap(entry)
        let x = s?.extra ?? WidgetSamples.noDataExtra()
        let count = s?.mahallaBuildings ?? 0
        Shell(family: family, target: count == 0 || (s?.isDecayed ?? false) ? "focus" : "mahalla") { p in
            VStack(alignment: .leading, spacing: 6) {
                if family == .systemSmall {
                    HStack(alignment: .firstTextBaseline, spacing: 6) {
                        SerifNumber(main: "\(count)", size: 26, palette: p)
                        Text(x.buildingsTemplate.replacingOccurrences(of: "{n}", with: "").trimmingCharacters(in: .whitespaces))
                            .font(.system(size: 12, weight: .medium)).foregroundStyle(p.muted).lineLimit(1)
                    }
                } else {
                    WidgetHeader(title: x.mahallaTitle, size: 16, palette: p) {
                        if count > 0 {
                            Text(x.buildingsTemplate.replacingOccurrences(of: "{n}", with: "\(count)"))
                                .font(.system(size: 12, weight: .bold)).foregroundStyle(p.muted)
                        }
                    }
                }
                if count == 0 {
                    VStack(spacing: 6) {
                        if family != .systemMedium { SproutArt(palette: p).frame(maxHeight: family == .systemLarge ? 120 : .infinity) }
                        if family != .systemSmall { Text(x.mahallaEmpty).font(.system(size: 13, weight: .medium)).foregroundStyle(p.muted) }
                        CtaPill(label: x.focusCta, symbol: "play.fill", palette: p, fill: family == .systemSmall)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                } else {
                    ZStack {
                        street(count, p).frame(maxHeight: .infinity, alignment: .bottom)
                        if s?.isDecayed ?? false {
                            RoundedRectangle(cornerRadius: 18, style: .continuous).fill(p.dark ? Color(hex: 0x0D1613, alpha: 0.7) : Color(hex: 0xF1F4EE, alpha: 0.6))
                            VStack(spacing: 6) {
                                if family != .systemSmall {
                                    Text(x.mahallaFadedTitle).font(.system(size: 15, weight: .semibold, design: .serif)).foregroundStyle(p.text)
                                }
                                if family == .systemLarge {
                                    Text(x.mahallaFadedBody).font(.system(size: 12, weight: .medium)).foregroundStyle(p.muted).multilineTextAlignment(.center)
                                }
                                CtaPill(label: x.focusCta, symbol: "play.fill", palette: p)
                            }
                        }
                    }
                    if !(s?.isDecayed ?? false), family != .systemSmall {
                        Text(x.mahallaFresh).font(.system(size: 12, weight: .medium)).foregroundStyle(p.muted).lineLimit(1)
                    }
                }
            }
        }
    }

    private func street(_ count: Int, _ p: Palette) -> some View {
        let slots = family == .systemSmall ? 3 : 5
        let ladder: [BuildingView.Kind] = [.house, .garden, .tea, .dome, .bazaar]
        let width: CGFloat = family == .systemSmall ? 38 : family == .systemLarge ? 58 : 50
        return VStack(spacing: 0) {
            if family == .systemLarge && count > slots {
                HStack(alignment: .bottom, spacing: 2) {
                    ForEach(Array(ladder.reversed().prefix(min(5, count - slots)).enumerated()), id: \.offset) { _, k in
                        BuildingView(kind: k, palette: p, width: width * 0.78).opacity(0.9)
                    }
                }
                .padding(.bottom, -18) // tucked behind the front row, further down the street
            }
            HStack(alignment: .bottom, spacing: 4) {
                ForEach(Array(ladder.prefix(min(count, slots)).enumerated()), id: \.offset) { _, k in
                    BuildingView(kind: k, palette: p, width: width)
                }
            }
            Capsule().fill(p.dark ? Color(hex: 0x1C3027) : Color(hex: 0xCFE3CF)).frame(height: 8)
                .overlay(alignment: .bottom) {
                    if (snap(entry)?.mahallaDecay ?? "NONE") == "OVERGROWN" {
                        HStack(spacing: 10) { ForEach(0..<14, id: \.self) { _ in Image(systemName: "leaf.fill").font(.system(size: 8)).foregroundStyle(Color(hex: p.dark ? 0x5F7A4E : 0x9FB27A)).rotationEffect(.degrees(-50)) } }
                            .offset(y: -4)
                    }
                }
        }
        .frame(maxWidth: .infinity)
    }
}

struct MahallaWidget: Widget {
    var body: some WidgetConfiguration {
        config("MahallaWidget", "Mahalla", t("Har bir fokus sessiyasi bilan mahallangiz oʻsadi", "Ваша махалля растёт с каждой сессией фокуса", "Your mahalla grows with every focus session"),
               [.systemSmall, .systemMedium, .systemLarge]) { e in FamilyReader { MahallaWidgetView(entry: e, family: $0) } }
    }
}

// MARK: - Streak

struct StreakWidgetView: View {
    let entry: HabitsEntry
    let family: WidgetFamily

    var body: some View {
        let s = snap(entry)
        let x = s?.extra ?? WidgetSamples.noDataExtra()
        let streak = s?.streakDays ?? 0
        Shell(family: family, target: "achievements") { p in
            if family == .systemSmall {
                VStack(spacing: 4) {
                    FlameArt(palette: p, size: 40)
                    HStack(alignment: .firstTextBaseline, spacing: 4) {
                        SerifNumber(main: "\(streak)", size: 30, palette: p)
                        Text(x.daysUnit).font(.system(size: 13, weight: .semibold, design: .serif)).foregroundStyle(p.muted)
                    }
                    if streak == 0 { Text(x.streakEmpty).font(.system(size: 11, weight: .medium)).foregroundStyle(p.muted).multilineTextAlignment(.center).lineLimit(2) }
                    else { shields(s?.shields ?? 0, p) }
                }
            } else {
                HStack(spacing: 12) {
                    VStack(spacing: 2) {
                        FlameArt(palette: p, size: 42)
                        SerifNumber(main: "\(streak)", size: 32, palette: p)
                        Text(x.daysUnit).font(.system(size: 12, weight: .medium)).foregroundStyle(p.muted)
                    }
                    .frame(width: 92)
                    VStack(alignment: .leading, spacing: 10) {
                        HStack {
                            Text(x.weekTitle).font(.system(size: 12, weight: .bold)).foregroundStyle(p.muted)
                            Spacer()
                            shields(s?.shields ?? 0, p)
                        }
                        week(s, p)
                        if streak == 0 { Text(x.streakEmpty).font(.system(size: 12, weight: .medium)).foregroundStyle(p.muted).lineLimit(2) }
                    }
                }
            }
        }
    }

    private func shields(_ n: Int, _ p: Palette) -> some View {
        HStack(spacing: 3) {
            ForEach(0..<2, id: \.self) { i in
                Image(systemName: i < n ? "shield.fill" : "shield").font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(i < n ? p.shield : p.checkEmpty)
            }
        }
    }

    private func week(_ s: HabitsSnapshot?, _ p: Palette) -> some View {
        let days = s?.week ?? []
        return HStack(spacing: 0) {
            ForEach(Array(days.enumerated()), id: \.offset) { i, d in
                let today = i == days.count - 1
                VStack(spacing: 4) {
                    Text(s?.weekdayLabels.indices.contains(d.dow - 1) == true ? String(s!.weekdayLabels[d.dow - 1].prefix(2)) : "")
                        .font(.system(size: 11, weight: .medium)).foregroundStyle(today ? p.accent : p.muted)
                    ZStack {
                        if d.focused {
                            Circle().fill(p.accent)
                            Image(systemName: "checkmark").font(.system(size: 11, weight: .heavy)).foregroundStyle(p.ctaText)
                        } else if d.shielded {
                            Image(systemName: "shield.fill").font(.system(size: 20)).foregroundStyle(p.shield)
                        } else if today {
                            Circle().stroke(p.accent, lineWidth: 2)
                        } else {
                            Circle().fill(p.track).padding(2)
                        }
                    }
                    .frame(width: 24, height: 24)
                }
                .frame(maxWidth: .infinity)
            }
        }
    }
}

struct StreakWidget: Widget {
    var body: some WidgetConfiguration {
        config("StreakWidget", "Streak", t("Streak, qalqonlar va haftalik fokus kunlari", "Серия, щиты и дни фокуса за неделю", "Streak, shields and this week's focus days"),
               [.systemSmall, .systemMedium]) { e in FamilyReader { StreakWidgetView(entry: e, family: $0) } }
    }
}
