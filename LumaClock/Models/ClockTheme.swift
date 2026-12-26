import SwiftUI
import UIKit

extension Color {
    /// Creates a color from a 24-bit RGB hex value such as `0x6EF7C5`.
    init(hex: UInt32, alpha: Double = 1.0) {
        let red = Double((hex >> 16) & 0xFF) / 255.0
        let green = Double((hex >> 8) & 0xFF) / 255.0
        let blue = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: red, green: green, blue: blue, opacity: alpha)
    }

    /// Multiplies the red, green, and blue components by `factor` while preserving alpha.
    /// Used to build the deeper backdrops for dark mode without changing a theme's hue.
    func darkened(by factor: Double) -> Color {
        let resolved = UIColor(self)
        var red: CGFloat = 0
        var green: CGFloat = 0
        var blue: CGFloat = 0
        var alpha: CGFloat = 0
        guard resolved.getRed(&red, green: &green, blue: &blue, alpha: &alpha) else { return self }
        return Color(
            .sRGB,
            red: Double(red) * factor,
            green: Double(green) * factor,
            blue: Double(blue) * factor,
            opacity: Double(alpha)
        )
    }
}

/// A complete color mood for the app: backdrop, glowing orbs, glass tint, and accents.
struct ClockTheme: Identifiable {
    let id: String
    let name: String
    let tagline: String
    let background: [Color]
    let orbs: [Color]
    let accent: Color
    let accentSecondary: Color
    let primaryText: Color
    let secondaryText: Color
    let cardFill: Color
    let cardStroke: Color
    let swatch: [Color]
    /// True for the darker rendering of a mood; keeps the same id, name, and accents.
    let isDark: Bool

    static let all: [ClockTheme] = [.aurora, .sunset, .midnight, .tidal, .blossom, .ember]

    static func theme(for id: String, darkMode: Bool = false) -> ClockTheme {
        let base = all.first(where: { $0.id == id }) ?? .aurora
        return darkMode ? base.darkVariant : base
    }

    /// The same mood in dark mode: deeper backdrop, ink-dark surfaces, and the original
    /// accent colors so each theme still reads as itself.
    var darkVariant: ClockTheme {
        guard !isDark else { return self }
        return ClockTheme(
            id: id,
            name: name,
            tagline: tagline,
            background: background.map { $0.darkened(by: 0.48) },
            orbs: orbs,
            accent: accent,
            accentSecondary: accentSecondary,
            primaryText: .white,
            secondaryText: Color.white.opacity(0.62),
            cardFill: Color(hex: 0x05070D, alpha: 0.58),
            cardStroke: Color.white.opacity(0.11),
            swatch: swatch,
            isDark: true
        )
    }

    static let aurora = ClockTheme(
        id: "aurora",
        name: "Aurora",
        tagline: "Northern lights",
        background: [Color(hex: 0x061826), Color(hex: 0x0B2B3A), Color(hex: 0x151A46)],
        orbs: [Color(hex: 0x35F2B2), Color(hex: 0x6A6CFF), Color(hex: 0x20C7E0)],
        accent: Color(hex: 0x6EF7C5),
        accentSecondary: Color(hex: 0x8DA6FF),
        primaryText: .white,
        secondaryText: Color.white.opacity(0.68),
        cardFill: Color.white.opacity(0.08),
        cardStroke: Color.white.opacity(0.16),
        swatch: [Color(hex: 0x35F2B2), Color(hex: 0x6A6CFF)],
        isDark: false
    )

    static let sunset = ClockTheme(
        id: "sunset",
        name: "Sunset",
        tagline: "Golden hour",
        background: [Color(hex: 0x2A103B), Color(hex: 0x6D2247), Color(hex: 0xB8452F)],
        orbs: [Color(hex: 0xFF8A5B), Color(hex: 0xFFC15E), Color(hex: 0xD95B8A)],
        accent: Color(hex: 0xFFC36B),
        accentSecondary: Color(hex: 0xFF8D7A),
        primaryText: .white,
        secondaryText: Color.white.opacity(0.72),
        cardFill: Color.white.opacity(0.1),
        cardStroke: Color.white.opacity(0.18),
        swatch: [Color(hex: 0xFFC36B), Color(hex: 0xD95B8A)],
        isDark: false
    )

    static let midnight = ClockTheme(
        id: "midnight",
        name: "Midnight",
        tagline: "Quiet indigo",
        background: [Color(hex: 0x03040B), Color(hex: 0x0B0F24), Color(hex: 0x1A2147)],
        orbs: [Color(hex: 0x4F63FF), Color(hex: 0x8C9BFF), Color(hex: 0x3C2A85)],
        accent: Color(hex: 0xC7D2FF),
        accentSecondary: Color(hex: 0x8AA0FF),
        primaryText: .white,
        secondaryText: Color.white.opacity(0.62),
        cardFill: Color.white.opacity(0.065),
        cardStroke: Color.white.opacity(0.14),
        swatch: [Color(hex: 0xC7D2FF), Color(hex: 0x4F63FF)],
        isDark: false
    )

    static let tidal = ClockTheme(
        id: "tidal",
        name: "Tidal",
        tagline: "Deep sea blue",
        background: [Color(hex: 0x031826), Color(hex: 0x06324A), Color(hex: 0x0A4E63)],
        orbs: [Color(hex: 0x22D3EE), Color(hex: 0x3B82F6), Color(hex: 0x2DD4BF)],
        accent: Color(hex: 0x7DEBFF),
        accentSecondary: Color(hex: 0x76B5FF),
        primaryText: .white,
        secondaryText: Color.white.opacity(0.68),
        cardFill: Color.white.opacity(0.08),
        cardStroke: Color.white.opacity(0.16),
        swatch: [Color(hex: 0x7DEBFF), Color(hex: 0x3B82F6)],
        isDark: false
    )

    static let blossom = ClockTheme(
        id: "blossom",
        name: "Blossom",
        tagline: "Soft dusk pink",
        background: [Color(hex: 0x22102E), Color(hex: 0x4C1F4F), Color(hex: 0x8E3A68)],
        orbs: [Color(hex: 0xFF8FC7), Color(hex: 0xC084FC), Color(hex: 0xFF6B9A)],
        accent: Color(hex: 0xFFD0E4),
        accentSecondary: Color(hex: 0xF5A3FF),
        primaryText: .white,
        secondaryText: Color.white.opacity(0.72),
        cardFill: Color.white.opacity(0.1),
        cardStroke: Color.white.opacity(0.18),
        swatch: [Color(hex: 0xFFD0E4), Color(hex: 0xC084FC)],
        isDark: false
    )

    static let ember = ClockTheme(
        id: "ember",
        name: "Ember",
        tagline: "Warm firelight",
        background: [Color(hex: 0x140A09), Color(hex: 0x3A1510), Color(hex: 0x6E2A12)],
        orbs: [Color(hex: 0xFF6B35), Color(hex: 0xF59E0B), Color(hex: 0xE11D48)],
        accent: Color(hex: 0xFFCD75),
        accentSecondary: Color(hex: 0xFF8A5B),
        primaryText: .white,
        secondaryText: Color.white.opacity(0.68),
        cardFill: Color.white.opacity(0.08),
        cardStroke: Color.white.opacity(0.16),
        swatch: [Color(hex: 0xFFCD75), Color(hex: 0xFF6B35)],
        isDark: false
    )
}
