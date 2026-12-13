import SwiftUI
import WidgetKit

// MARK: - Palette (Calm Organic tokens from shared/.../core/design/theme/Color.kt; same pairs as the Android widgets)

extension Color {
    init(hex: UInt32, alpha: Double = 1) {
        self.init(.sRGB,
                  red: Double((hex >> 16) & 0xFF) / 255,
                  green: Double((hex >> 8) & 0xFF) / 255,
                  blue: Double(hex & 0xFF) / 255,
                  opacity: alpha)
    }
}

struct Palette {
    let dark: Bool
    var text: Color { dark ? Color(hex: 0xF4F7F5) : Color(hex: 0x102119) }
    var muted: Color { dark ? Color(hex: 0xA3B2A9) : Color(hex: 0x4A5C52) }
    var doneText: Color { dark ? Color(hex: 0x8DA597) : Color(hex: 0x557060) }
    var accent: Color { dark ? Color(hex: 0x58C982) : Color(hex: 0x297346) }
    var accentSoft: Color { dark ? Color(hex: 0x2A6343) : Color(hex: 0xA6D8B4) }
    var track: Color { dark ? Color(hex: 0x1E3028) : Color(hex: 0xD3E2D4) }
    var ringFace: Color { dark ? Color(hex: 0x111D18) : Color.white.opacity(0.7) }
    var checkEmpty: Color { dark ? Color(hex: 0x6C8A78) : Color(hex: 0x7E9E83) }
    var amber: Color { dark ? Color(hex: 0xE5943B) : Color(hex: 0xA8560F) }
    var amberStrong: Color { dark ? Color(hex: 0xF2B25C) : Color(hex: 0xC46A18) }
    var amberSoft: Color { dark ? Color(hex: 0x5A3A17) : Color(hex: 0xF5C98F) }
    var pillStreak: Color { dark ? Color(hex: 0x33261A) : Color(hex: 0xFBEBD9) }
    var cta: Color { dark ? Color(hex: 0x58C982) : Color(hex: 0x102119) }
    var ctaText: Color { dark ? Color(hex: 0x0D1613) : .white }
    var chip: Color { dark ? Color(hex: 0x15221D) : Color.white.opacity(0.97) }
    var chipDone: Color { dark ? Color(hex: 0x173527) : Color(hex: 0xDCEEDF) }
    var chipStroke: Color { dark ? Color(hex: 0x22352C) : Color.clear }
    var shield: Color { dark ? Color(hex: 0x7FB8C9) : Color(hex: 0x336C7C) }
    var bgTop: Color { dark ? Color(hex: 0x16261F) : Color(hex: 0xF8FAF4) }
    var bgBottom: Color { dark ? Color(hex: 0x0A120F) : Color(hex: 0xE1EBE0) }
    var bgDoneTop: Color { dark ? Color(hex: 0x1A3A2A) : Color(hex: 0xF1F8EF) }
    var bgDoneBottom: Color { dark ? Color(hex: 0x0B1912) : Color(hex: 0xC9E4CF) }
    var blob: Color { dark ? Color(hex: 0x14271F) : Color(hex: 0xD9ECDD) }
    var leaf: Color { dark ? Color(hex: 0x58C982, alpha: 0.14) : Color(hex: 0x7E9E83, alpha: 0.24) }
    var leaf2: Color { dark ? Color(hex: 0x9BD8B0, alpha: 0.10) : Color(hex: 0x297346, alpha: 0.18) }

    static func of(_ scheme: ColorScheme) -> Palette { Palette(dark: scheme == .dark) }
}

/// HabitTone pairs (shared/.../core/design/icon/HabitIcons.kt): (container, content) per theme.
enum ToneColors {
    static func colors(_ tone: String, dark: Bool) -> (Color, Color) {
        let t: (UInt32, UInt32, UInt32, UInt32)
        switch tone {
        case "MINT": t = (0xDDF0E3, 0x236F46, 0x173A28, 0x6FD39A)
        case "TEAL": t = (0xD9EEEC, 0x1F6B66, 0x15383A, 0x6CCBC2)
        case "SKY": t = (0xDDEAF4, 0x2F6589, 0x1A3144, 0x8DBEE3)
        case "LAVENDER": t = (0xE8E4F3, 0x5B4E8C, 0x2B2843, 0xB7AAE8)
        case "ROSE": t = (0xF6E1E4, 0x9A3F55, 0x3F2229, 0xEFA3B4)
        case "CORAL": t = (0xF8E3D9, 0xA14B2A, 0x432719, 0xF2A585)
        case "AMBER": t = (0xF6EBD3, 0x85570D, 0x3E3012, 0xE8C06A)
        case "OLIVE": t = (0xE9ECD6, 0x5B6322, 0x31341A, 0xC6CF80)
        default: t = (0xE3ECE3, 0x3F5E4A, 0x22332B, 0xA9C7B2) // SAGE
        }
        return dark ? (Color(hex: t.2), Color(hex: t.3)) : (Color(hex: t.0), Color(hex: t.1))
    }
}

/// HabitIcons id -> closest SF Symbol (the Android widget draws the app's own glyph paths).
enum HabitSymbols {
    private static let map: [String: String] = [
        "water": "drop.fill", "run": "figure.run", "sleep": "moon.zzz.fill", "vitamin": "pills.fill", "heart": "heart.fill",
        "heart_pulse": "waveform.path.ecg", "apple": "apple.logo", "steps": "shoeprints.fill", "tooth": "mouth.fill",
        "no_smoking": "nosign", "meditation": "figure.mind.and.body", "lotus": "camera.macro", "journal": "book.closed.fill",
        "breathe": "wind", "sunrise": "sunrise.fill", "digital_detox": "iphone.slash", "sparkle": "sparkles", "smile": "face.smiling",
        "book": "book.fill", "globe": "globe", "language": "character.bubble.fill", "code": "chevron.left.forwardslash.chevron.right",
        "write": "pencil.and.outline", "graduation": "graduationcap.fill", "lightbulb": "lightbulb.fill", "brain": "brain.head.profile",
        "headphones": "headphones", "dumbbell": "dumbbell.fill", "bicycle": "bicycle", "swim": "figure.pool.swim", "yoga": "figure.yoga",
        "ball": "soccerball", "jump_rope": "figure.jumprope", "mountain": "mountain.2.fill", "walk": "figure.walk", "clean": "sparkles",
        "cooking": "frying.pan.fill", "plant": "leaf.fill", "piggy_bank": "banknote.fill", "coins": "dollarsign.circle.fill",
        "laundry": "washer.fill", "cart": "cart.fill", "bed": "bed.double.fill", "home": "house.fill", "music": "music.note",
        "guitar": "guitars.fill", "palette": "paintpalette.fill", "camera": "camera.fill", "brush": "paintbrush.fill", "mic": "mic.fill",
        "pencil": "pencil", "call": "phone.fill", "family": "figure.2.and.child.holdinghands", "gift": "gift.fill",
        "chat": "bubble.left.and.bubble.right.fill", "kindness": "hand.raised.fill", "pet": "pawprint.fill", "tasbeh": "circle.dotted",
        "moon_star": "moon.stars.fill", "mosque": "building.columns.fill", "quran": "book.closed.fill", "kaaba": "cube.fill",
        "lantern": "lamp.table.fill", "charity": "hands.sparkles.fill", "laptop": "laptopcomputer", "target": "target",
        "calendar": "calendar", "checklist": "checklist", "timer": "timer", "mail": "envelope.fill", "briefcase": "briefcase.fill",
        "chart": "chart.bar.fill",
    ]
    static func symbol(_ id: String) -> String { map[id] ?? "sparkles" }
}

// MARK: - Shapes

/// Pointed almond leaf along +x, base at the left-middle of its rect.
struct LeafShape: Shape {
    func path(in r: CGRect) -> Path {
        var p = Path()
        let w = r.width, h = r.height
        p.move(to: CGPoint(x: r.minX, y: r.midY))
        p.addCurve(to: CGPoint(x: r.minX + w, y: r.midY - h * 0.05),
                   control1: CGPoint(x: r.minX + w * 0.18, y: r.midY - h * 0.6), control2: CGPoint(x: r.minX + w * 0.62, y: r.midY - h * 0.55))
        p.addCurve(to: CGPoint(x: r.minX, y: r.midY),
                   control1: CGPoint(x: r.minX + w * 0.62, y: r.midY + h * 0.5), control2: CGPoint(x: r.minX + w * 0.18, y: r.midY + h * 0.5))
        return p
    }
}

/// Organic background: soft diagonal gradient, a glow, two blobs, a leaf spray from the bottom-right corner, seeds.
struct OrganicBackground: View {
    let palette: Palette
    var done = false

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width, h = geo.size.height, u = min(w, h) / 170
            ZStack {
                LinearGradient(colors: done ? [palette.bgDoneTop, palette.bgDoneBottom] : [palette.bgTop, palette.bgBottom],
                               startPoint: .topLeading, endPoint: .bottomTrailing)
                RadialGradient(colors: [Color.white.opacity(palette.dark ? 0.05 : 0.6), .clear],
                               center: UnitPoint(x: 0.12, y: 0.05), startRadius: 0, endRadius: max(w, h) * 0.55)
                Circle().fill(palette.blob).frame(width: 124 * u, height: 124 * u).position(x: w * 0.96, y: h * 1.02)
                Circle().fill(palette.blob.opacity(0.5)).frame(width: 52 * u, height: 52 * u).position(x: w * 1.04, y: h * 0.06)
                Group {
                    leaf(42 * u, angle: -150).position(x: w - 20 * u, y: h - 20 * u)
                    leaf(36 * u, angle: -112, color: palette.leaf2).position(x: w - 32 * u, y: h - 40 * u)
                    leaf(30 * u, angle: -62).position(x: w - 26 * u, y: h - 30 * u)
                    leaf(14 * u, angle: 28, color: palette.leaf2).position(x: w * 0.86, y: h * 0.2)
                }
                ForEach(Array([(0.95, 0.62, 2.2), (0.05, 0.9, 2.6), (0.58, 0.97, 1.8)].enumerated()), id: \.offset) { _, d in
                    Circle().fill(palette.accent.opacity(0.3)).frame(width: d.2 * 2 * u, height: d.2 * 2 * u).position(x: w * d.0, y: h * d.1)
                }
                if done {
                    ForEach(Array([(0.3, 0.1, 20.0), (0.52, 0.06, -40.0), (0.08, 0.45, 70.0), (0.82, 0.48, -15.0), (0.4, 0.95, 50.0)].enumerated()), id: \.offset) { i, d in
                        Capsule().fill((i % 2 == 0 ? palette.amberStrong : Color(hex: 0xF2B8A0)).opacity(0.45))
                            .frame(width: 6 * u, height: 10 * u).rotationEffect(.degrees(d.2)).position(x: w * d.0, y: h * d.1)
                    }
                }
            }
        }
    }

    private func leaf(_ length: CGFloat, angle: Double, color: Color? = nil) -> some View {
        LeafShape().fill(color ?? palette.leaf).frame(width: length, height: length * 0.55).rotationEffect(.degrees(angle))
    }
}

/// The "nihol" ring: soft gradient arc that ends in a leaf, on a face disk; [warm] = amber for the focus widget.
struct NiholRing<Center: View>: View {
    let fraction: Double
    let size: CGFloat
    let palette: Palette
    var warm = false
    @ViewBuilder let center: () -> Center

    var body: some View {
        let stroke = max(6, min(11, size / 12))
        let inset = stroke * 1.4
        let deep = warm ? palette.amberStrong : palette.accent
        let soft = warm ? palette.amberSoft : palette.accentSoft
        let f = max(0, min(1, fraction))
        ZStack {
            Circle().fill(palette.ringFace).padding(inset + stroke * 0.9)
            Circle().stroke(palette.track, lineWidth: stroke).padding(inset)
            if f > 0 {
                Circle()
                    .trim(from: 0, to: f)
                    .stroke(AngularGradient(colors: [soft, deep], center: .center, startAngle: .degrees(0), endAngle: .degrees(360 * f)),
                            style: StrokeStyle(lineWidth: stroke, lineCap: .round))
                    .rotationEffect(.degrees(-90))
                    .padding(inset)
            }
            // The leaf at the tip of the arc (alone at 12 o'clock when nothing is done yet).
            let r = (size - 2 * inset) / 2
            let a = (-90 + 360 * f) * .pi / 180
            LeafShape().fill(deep)
                .frame(width: stroke * 2.9, height: stroke * 1.9)
                .offset(x: stroke * 1.45)
                .rotationEffect(.degrees(360 * f - 38))
                .offset(x: r * cos(a), y: r * sin(a))
            Circle().fill(deep).frame(width: stroke * 0.96).offset(x: r * cos(a), y: r * sin(a))
            center()
        }
        .frame(width: size, height: size)
    }
}

struct SproutArt: View {
    let palette: Palette
    var body: some View {
        GeometryReader { g in
            let s = min(g.size.width, g.size.height) / 120
            ZStack {
                Circle().fill(RadialGradient(colors: [palette.dark ? Color(hex: 0x1B3A2B) : Color(hex: 0xDEEFE2), .clear], center: .center, startRadius: 0, endRadius: 46 * s))
                    .frame(width: 92 * s, height: 92 * s).position(x: 60 * s, y: 58 * s)
                Ellipse().fill(palette.dark ? Color(hex: 0x22382E) : Color(hex: 0xCFE0D0)).frame(width: 84 * s, height: 16 * s).position(x: 60 * s, y: 99 * s)
                Path { p in p.move(to: CGPoint(x: 60 * s, y: 95 * s)); p.addCurve(to: CGPoint(x: 62 * s, y: 56 * s), control1: CGPoint(x: 60 * s, y: 82 * s), control2: CGPoint(x: 59 * s, y: 70 * s)) }
                    .stroke(palette.accent, style: StrokeStyle(lineWidth: 4 * s, lineCap: .round))
                LeafShape().fill(palette.dark ? Color(hex: 0x9BD8B0) : Color(hex: 0x7FBF8E)).frame(width: 34 * s, height: 20 * s)
                    .offset(x: 17 * s).rotationEffect(.degrees(-160)).position(x: 61 * s, y: 76 * s)
                LeafShape().fill(palette.accent).frame(width: 40 * s, height: 24 * s)
                    .offset(x: 20 * s).rotationEffect(.degrees(-38)).position(x: 62 * s, y: 58 * s)
                Image(systemName: "sparkle").font(.system(size: 10 * s)).foregroundStyle(palette.amberStrong).position(x: 86 * s, y: 34 * s)
            }
        }
        .aspectRatio(1, contentMode: .fit)
    }
}

struct BloomArt: View {
    let palette: Palette
    var body: some View {
        GeometryReader { g in
            let s = min(g.size.width, g.size.height) / 120
            ZStack {
                Circle().fill(RadialGradient(colors: [palette.dark ? Color(hex: 0x1B3A2B) : Color(hex: 0xDEEFE2), .clear], center: .center, startRadius: 0, endRadius: 50 * s))
                    .frame(width: 100 * s, height: 100 * s).position(x: 60 * s, y: 52 * s)
                Ellipse().fill(palette.dark ? Color(hex: 0x22382E) : Color(hex: 0xCFE0D0)).frame(width: 72 * s, height: 14 * s).position(x: 60 * s, y: 104 * s)
                Path { p in p.move(to: CGPoint(x: 60 * s, y: 101 * s)); p.addCurve(to: CGPoint(x: 60 * s, y: 50 * s), control1: CGPoint(x: 60 * s, y: 86 * s), control2: CGPoint(x: 58 * s, y: 70 * s)) }
                    .stroke(palette.accent, style: StrokeStyle(lineWidth: 4 * s, lineCap: .round))
                LeafShape().fill(palette.dark ? Color(hex: 0x9BD8B0) : Color(hex: 0x7FBF8E)).frame(width: 34 * s, height: 20 * s)
                    .offset(x: 17 * s).rotationEffect(.degrees(-158)).position(x: 60 * s, y: 86 * s)
                LeafShape().fill(palette.accent).frame(width: 36 * s, height: 21 * s)
                    .offset(x: 18 * s).rotationEffect(.degrees(-26)).position(x: 60 * s, y: 74 * s)
                ForEach(0..<7, id: \.self) { i in
                    Capsule().fill(palette.dark ? Color(hex: 0xF4F7F5) : .white)
                        .overlay(Capsule().stroke(palette.dark ? Color(hex: 0x9BBFA8) : Color(hex: 0xCFE3D4), lineWidth: 1))
                        .frame(width: 24 * s, height: 10 * s).offset(x: 12 * s)
                        .rotationEffect(.degrees(Double(i) * 360 / 7 - 90)).position(x: 60 * s, y: 40 * s)
                }
                Circle().fill(Color(hex: 0xE5943B)).frame(width: 15 * s).position(x: 60 * s, y: 40 * s)
                Image(systemName: "sparkle").font(.system(size: 11 * s)).foregroundStyle(palette.amberStrong).position(x: 92 * s, y: 22 * s)
                Image(systemName: "sparkle").font(.system(size: 8 * s)).foregroundStyle(palette.amberStrong).position(x: 26 * s, y: 30 * s)
            }
        }
        .aspectRatio(1, contentMode: .fit)
    }
}

struct FlameArt: View {
    let palette: Palette
    var size: CGFloat
    var body: some View {
        Image(systemName: "flame.fill")
            .font(.system(size: size, weight: .regular))
            .foregroundStyle(LinearGradient(colors: [Color(hex: 0xF2B25C), Color(hex: 0xE5943B), Color(hex: 0xC46A18)], startPoint: .top, endPoint: .bottom))
            .shadow(color: Color(hex: 0xE5943B, alpha: palette.dark ? 0.45 : 0.25), radius: size * 0.25)
    }
}

/// One mahalla building drawn from shapes (house, choyxona, bazaar, garden tree, domed building).
struct BuildingView: View {
    enum Kind: CaseIterable { case house, garden, tea, dome, bazaar }
    let kind: Kind
    let palette: Palette
    var width: CGFloat

    var body: some View {
        let s = width / 56
        let dark = palette.dark
        let wall = dark ? Color(hex: 0x2B3B33) : Color(hex: 0xF6EEDF)
        let roof = dark ? Color(hex: 0x7A5238) : Color(hex: 0xC9875A)
        let win = dark ? Color(hex: 0xF0C46A) : Color(hex: 0x7FA6B8)
        let door = dark ? Color(hex: 0x1A2620) : Color(hex: 0x8A6A4C)
        ZStack(alignment: .bottom) {
            Ellipse().fill(Color.black.opacity(dark ? 0.25 : 0.08)).frame(width: 48 * s, height: 5 * s).offset(y: 2 * s)
            switch kind {
            case .house:
                VStack(spacing: 0) {
                    Triangle().fill(roof).frame(width: 44 * s, height: 18 * s)
                    ZStack(alignment: .bottomTrailing) {
                        RoundedRectangle(cornerRadius: 2 * s).fill(wall)
                        RoundedRectangle(cornerRadius: 4 * s).fill(door).frame(width: 9 * s, height: 18 * s).padding(.trailing, 6 * s)
                        RoundedRectangle(cornerRadius: 1.5 * s).fill(win).frame(width: 8 * s, height: 8 * s).padding(.trailing, 21 * s).padding(.bottom, 14 * s)
                    }.frame(width: 36 * s, height: 30 * s)
                }
            case .garden:
                VStack(spacing: -4 * s) {
                    ZStack {
                        Circle().fill(dark ? Color(hex: 0x2E6B43) : Color(hex: 0x3F8A57)).frame(width: 32 * s)
                        Circle().fill(dark ? Color(hex: 0x3F8A57) : Color(hex: 0x6FB07F)).frame(width: 20 * s).offset(x: -6 * s, y: -4 * s)
                        Circle().fill(Color(hex: 0xE0785A)).frame(width: 4 * s).offset(x: 6 * s, y: 4 * s)
                    }
                    RoundedRectangle(cornerRadius: 2 * s).fill(door).frame(width: 5 * s, height: 22 * s)
                }
            case .tea:
                VStack(spacing: 0) {
                    RoundedRectangle(cornerRadius: 2 * s).fill(roof.opacity(0.85)).frame(width: 50 * s, height: 6 * s)
                    ZStack(alignment: .bottom) {
                        RoundedRectangle(cornerRadius: 2 * s).fill(wall)
                        UnevenRoundedRectangle(topLeadingRadius: 6 * s, topTrailingRadius: 6 * s).fill(door).frame(width: 12 * s, height: 16 * s)
                        HStack(spacing: 20 * s) {
                            UnevenRoundedRectangle(topLeadingRadius: 4 * s, topTrailingRadius: 4 * s).fill(win)
                            UnevenRoundedRectangle(topLeadingRadius: 4 * s, topTrailingRadius: 4 * s).fill(win)
                        }.frame(width: 36 * s, height: 10 * s).padding(.bottom, 14 * s)
                    }.frame(width: 44 * s, height: 30 * s)
                }
            case .dome:
                VStack(spacing: 0) {
                    Circle().fill(Color(hex: 0xE5B04A)).frame(width: 4 * s)
                    Rectangle().fill(Color(hex: 0xE5B04A)).frame(width: 2 * s, height: 6 * s)
                    UnevenRoundedRectangle(topLeadingRadius: 16 * s, topTrailingRadius: 16 * s).fill(dark ? Color(hex: 0x2F6F85) : Color(hex: 0x4F9BB5)).frame(width: 32 * s, height: 14 * s)
                    ZStack(alignment: .bottom) {
                        RoundedRectangle(cornerRadius: 2 * s).fill(wall)
                        UnevenRoundedRectangle(topLeadingRadius: 5 * s, topTrailingRadius: 5 * s).fill(door).frame(width: 10 * s, height: 12 * s)
                    }.frame(width: 36 * s, height: 26 * s)
                }
            case .bazaar:
                VStack(spacing: 0) {
                    RoundedRectangle(cornerRadius: 2 * s).fill(roof).frame(width: 44 * s, height: 6 * s)
                    HStack(spacing: 0) {
                        ForEach(0..<5, id: \.self) { i in
                            UnevenRoundedRectangle(bottomLeadingRadius: 4 * s, bottomTrailingRadius: 4 * s)
                                .fill(i % 2 == 0 ? Color(hex: dark ? 0xB55A42 : 0xE0785A) : wall)
                        }
                    }.frame(width: 40 * s, height: 7 * s)
                    ZStack(alignment: .bottom) {
                        Rectangle().fill(wall)
                        RoundedRectangle(cornerRadius: 2 * s).fill(door).frame(width: 12 * s, height: 14 * s)
                    }.frame(width: 40 * s, height: 22 * s)
                }
            }
        }
        .frame(width: width, height: width * 64 / 56, alignment: .bottom)
    }
}

struct Triangle: Shape {
    func path(in r: CGRect) -> Path {
        Path { p in p.move(to: CGPoint(x: r.midX, y: r.minY)); p.addLine(to: CGPoint(x: r.maxX, y: r.maxY)); p.addLine(to: CGPoint(x: r.minX, y: r.maxY)); p.closeSubpath() }
    }
}

// MARK: - Pieces

struct StreakPill: View {
    let label: String
    let palette: Palette
    var body: some View {
        HStack(spacing: 4) {
            Image(systemName: "flame.fill").font(.system(size: 11, weight: .bold)).foregroundStyle(palette.amberStrong)
            Text(label).font(.system(size: 12, weight: .bold, design: .rounded)).foregroundStyle(palette.amber).lineLimit(1)
        }
        .padding(.horizontal, 10).padding(.vertical, 5)
        .background(palette.pillStreak, in: Capsule())
        .overlay(Capsule().stroke(palette.amberStrong.opacity(0.25), lineWidth: 1))
    }
}

/// Dark (light theme) / mint (dark theme) call to action, 44pt tall.
struct CtaPill: View {
    let label: String
    let symbol: String
    let palette: Palette
    var fill = false
    var body: some View {
        HStack(spacing: 6) {
            Image(systemName: symbol).font(.system(size: 13, weight: .bold))
            Text(label).font(.system(size: 14, weight: .bold)).lineLimit(1).minimumScaleFactor(0.8)
        }
        .foregroundStyle(palette.ctaText)
        .padding(.horizontal, fill ? 10 : 16)
        .frame(height: 44)
        .frame(maxWidth: fill ? .infinity : nil)
        .background(palette.cta, in: Capsule())
    }
}

struct WidgetHeader<Trailing: View>: View {
    let title: String
    let size: CGFloat
    let palette: Palette
    @ViewBuilder var trailing: () -> Trailing
    var body: some View {
        HStack(spacing: 6) {
            Image(systemName: WidgetBrand.logoSymbol).font(.system(size: 12, weight: .semibold)).foregroundStyle(palette.accent)
                .accessibilityLabel(WidgetBrand.name)
            Text(title).font(.system(size: size, weight: .semibold, design: .serif)).foregroundStyle(palette.text).lineLimit(1)
            Spacer(minLength: 4)
            trailing()
        }
    }
}

extension WidgetHeader where Trailing == EmptyView {
    init(title: String, size: CGFloat, palette: Palette) { self.init(title: title, size: size, palette: palette) { EmptyView() } }
}

/// Big serif counter with a smaller suffix on the same baseline ("3" + "/5").
struct SerifNumber: View {
    let main: String
    var suffix: String? = nil
    let size: CGFloat
    let palette: Palette
    var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: 1) {
            Text(main).font(.system(size: size, weight: .bold, design: .serif)).foregroundStyle(palette.text)
            if let suffix, !suffix.isEmpty {
                Text(suffix).font(.system(size: size * 0.46, weight: .semibold, design: .serif)).foregroundStyle(palette.muted)
            }
        }
        .lineLimit(1).minimumScaleFactor(0.6)
    }
}

struct HabitBadge: View {
    let habit: WidgetHabit
    let size: CGFloat
    let palette: Palette
    var body: some View {
        let (container, content) = ToneColors.colors(habit.tone, dark: palette.dark)
        ZStack {
            Circle().fill(habit.done ? content : container)
            Image(systemName: HabitSymbols.symbol(habit.icon)).font(.system(size: size * 0.46, weight: .semibold))
                .foregroundStyle(habit.done ? container : content)
        }
        .frame(width: size, height: size)
    }
}

/// A habit as a soft chip; the whole chip ticks it (iOS 17 interactive widget).
struct HabitChip: View {
    let habit: WidgetHabit
    let height: CGFloat
    let palette: Palette
    var showCheck = true

    var body: some View {
        let row = HStack(spacing: 10) {
            HabitBadge(habit: habit, size: min(32, max(22, height - 14)), palette: palette)
            Text(habit.title).font(.system(size: 14, weight: .medium)).foregroundStyle(habit.done ? palette.doneText : palette.text).lineLimit(1)
            Spacer(minLength: 4)
            if showCheck {
                Image(systemName: habit.done ? "checkmark.circle.fill" : "circle").font(.system(size: 20))
                    .foregroundStyle(habit.done ? palette.accent : palette.checkEmpty)
            }
        }
        .padding(.leading, 6).padding(.trailing, 12)
        .frame(height: height)
        .frame(maxWidth: .infinity)
        .background(habit.done ? palette.chipDone : palette.chip, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: 18, style: .continuous).stroke(palette.chipStroke, lineWidth: 1))
        .shadow(color: Color.black.opacity(palette.dark ? 0.25 : 0.05), radius: 1.5, y: 1.5)

        if habit.done || habit.id.isEmpty {
            row
        } else {
            Button(intent: CompleteHabitIntent(habitId: habit.id)) { row.contentShape(Rectangle()) }.buttonStyle(.plain)
        }
    }
}
