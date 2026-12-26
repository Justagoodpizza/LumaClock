import Foundation

/// User-adjustable layout for the Lock Screen view. Persisted via @AppStorage.
///
/// Defaults match the classic two-panel layout: digital clock above an analog dial
/// on the left, weather on the right.
struct LockScreenLayout: Equatable, Hashable {
    /// Which side of the lock screen the clock panel occupies.
    enum ClockSide: String, Codable, CaseIterable {
        case left, right

        var label: String {
            self == .left ? "Clock left" : "Clock right"
        }
    }

    /// Which side of the digital readout the analog dial sits on inside the clock panel.
    enum DigitalOrder: String, Codable, CaseIterable {
        case aboveAnalog, belowAnalog

        var label: String {
            self == .aboveAnalog ? "Above analog clock" : "Below analog clock"
        }
    }

    /// Size tier for one element. Distinct scale factors are computed below.
    enum Size: String, Codable, CaseIterable {
        case small, medium, large

        var label: String {
            self == .small ? "Small" : (self == .medium ? "Medium" : "Large")
        }
    }

    static let `default` = LockScreenLayout(
        clockSide: .left,
        digitalOrder: .aboveAnalog,
        digitalSize: .medium,
        analogSize: .medium,
        weatherSize: .medium
    )

    var clockSide: ClockSide
    var digitalOrder: DigitalOrder
    var digitalSize: Size
    var analogSize: Size
    var weatherSize: Size

    init(
        clockSide: ClockSide = .left,
        digitalOrder: DigitalOrder = .aboveAnalog,
        digitalSize: Size = .medium,
        analogSize: Size = .medium,
        weatherSize: Size = .medium
    ) {
        self.clockSide = clockSide
        self.digitalOrder = digitalOrder
        self.digitalSize = digitalSize
        self.analogSize = analogSize
        self.weatherSize = weatherSize
    }

    /// Parses persisted strings; unknown values fall back to the classic layout.
    init(
        rawClockSide rawClockSide: String,
        rawDigitalOrder rawDigitalOrder: String,
        rawDigitalSize rawDigitalSize: String,
        rawAnalogSize rawAnalogSize: String,
        rawWeatherSize rawWeatherSize: String
    ) {
        clockSide = ClockSide(rawValue: rawClockSide) ?? .left
        digitalOrder = DigitalOrder(rawValue: rawDigitalOrder) ?? .aboveAnalog
        digitalSize = Size(rawValue: rawDigitalSize) ?? .medium
        analogSize = Size(rawValue: rawAnalogSize) ?? .medium
        weatherSize = Size(rawValue: rawWeatherSize) ?? .medium
    }

    /// Scales applied to the built-in size math.
    var digitalTimeScale: CGFloat {
        switch digitalSize {
        case .small: return 0.84
        case .medium: return 1.0
        case .large: return 1.22
        }
    }

    var analogScale: CGFloat {
        switch analogSize {
        case .small: return 0.78
        case .medium: return 1.0
        case .large: return 1.18
        }
    }

    var weatherFontScale: CGFloat {
        switch weatherSize {
        case .small: return 0.88
        case .medium: return 1.0
        case .large: return 1.15
        }
    }

    var weatherSpacingScale: CGFloat {
        switch weatherSize {
        case .small: return 0.78
        case .medium: return 1.0
        case .large: return 1.22
        }
    }

    /// Whether the weather panel shows the four-column metric grid when wide.
    var weatherShowsFourColumns: Bool { weatherSize != .small }
}
