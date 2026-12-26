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

    /// The developer slider range, deliberately wider than the Small/Medium/Large tiers.
    /// The settings sheet sliders must stay in sync with this range.
    static let developerScaleRange: ClosedRange<CGFloat> = 0.5...2.0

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
    /// Developer options toggle; when on, one slider per element replaces the tier pickers.
    var developerMode: Bool
    /// Continuous per-element scales used in developer mode, clamped to `developerScaleRange`.
    var developerDigitalScale: CGFloat
    var developerAnalogScale: CGFloat
    var developerWeatherScale: CGFloat

    init(
        clockSide: ClockSide = .left,
        digitalOrder: DigitalOrder = .aboveAnalog,
        digitalSize: Size = .medium,
        analogSize: Size = .medium,
        weatherSize: Size = .medium,
        developerMode: Bool = false,
        developerDigitalScale: CGFloat = 1.0,
        developerAnalogScale: CGFloat = 1.0,
        developerWeatherScale: CGFloat = 1.0
    ) {
        self.clockSide = clockSide
        self.digitalOrder = digitalOrder
        self.digitalSize = digitalSize
        self.analogSize = analogSize
        self.weatherSize = weatherSize
        self.developerMode = developerMode
        self.developerDigitalScale = Self.clampedScale(developerDigitalScale)
        self.developerAnalogScale = Self.clampedScale(developerAnalogScale)
        self.developerWeatherScale = Self.clampedScale(developerWeatherScale)
    }

    /// Parses persisted strings; unknown values fall back to the classic layout.
    init(
        rawClockSide rawClockSide: String,
        rawDigitalOrder rawDigitalOrder: String,
        rawDigitalSize rawDigitalSize: String,
        rawAnalogSize rawAnalogSize: String,
        rawWeatherSize rawWeatherSize: String,
        developerMode: Bool = false,
        developerDigitalScale: CGFloat = 1.0,
        developerAnalogScale: CGFloat = 1.0,
        developerWeatherScale: CGFloat = 1.0
    ) {
        clockSide = ClockSide(rawValue: rawClockSide) ?? .left
        digitalOrder = DigitalOrder(rawValue: rawDigitalOrder) ?? .aboveAnalog
        digitalSize = Size(rawValue: rawDigitalSize) ?? .medium
        analogSize = Size(rawValue: rawAnalogSize) ?? .medium
        weatherSize = Size(rawValue: rawWeatherSize) ?? .medium
        self.developerMode = developerMode
        self.developerDigitalScale = Self.clampedScale(developerDigitalScale)
        self.developerAnalogScale = Self.clampedScale(developerAnalogScale)
        self.developerWeatherScale = Self.clampedScale(developerWeatherScale)
    }

    private static func clampedScale(_ scale: CGFloat) -> CGFloat {
        min(max(scale, developerScaleRange.lowerBound), developerScaleRange.upperBound)
    }

    /// Scales applied to the built-in size math. In developer mode each tier
    /// collapses to its slider value.
    var digitalTimeScale: CGFloat {
        if developerMode { return developerDigitalScale }
        switch digitalSize {
        case .small: return 0.84
        case .medium: return 1.0
        case .large: return 1.22
        }
    }

    var analogScale: CGFloat {
        if developerMode { return developerAnalogScale }
        switch analogSize {
        case .small: return 0.78
        case .medium: return 1.0
        case .large: return 1.18
        }
    }

    var weatherFontScale: CGFloat {
        if developerMode { return developerWeatherScale }
        switch weatherSize {
        case .small: return 0.88
        case .medium: return 1.0
        case .large: return 1.15
        }
    }

    var weatherSpacingScale: CGFloat {
        if developerMode { return developerWeatherScale }
        switch weatherSize {
        case .small: return 0.78
        case .medium: return 1.0
        case .large: return 1.22
        }
    }

    /// Whether the hard pixel caps in the lock-screen size math relax in developer mode.
    var relaxesSizeCaps: Bool { developerMode }

    /// Whether the weather panel shows the four-column metric grid when wide.
    /// Developer mode ignores the (hidden) weather tier so the grid stays visible.
    var weatherShowsFourColumns: Bool { developerMode || weatherSize != .small }
}
