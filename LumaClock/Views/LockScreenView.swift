import SwiftUI
import UIKit

/// Full-screen, lock-screen-style clock: digital time and an analog dial on one side, weather on the other.
/// The panel order, sizes, and stacking order come from `layout` so the user can tune them from the settings menu.
struct LockScreenView: View {
    @ObservedObject var weather: WeatherStore
    let theme: ClockTheme
    let uses24Hour: Bool
    let usesFahrenheit: Bool
    let layout: LockScreenLayout
    let onUnlock: () -> Void
    let onChooseCity: () -> Void
    let onRetry: () -> Void

    var body: some View {
        GeometryReader { proxy in
            let insets = proxy.safeAreaInsets
            let availableWidth = max(240, proxy.size.width - insets.leading - insets.trailing)
            let availableHeight = max(240, proxy.size.height - insets.top - insets.bottom)

            layout(availableWidth: availableWidth, availableHeight: availableHeight)
                .padding(.leading, insets.leading)
                .padding(.trailing, insets.trailing)
                .padding(.top, insets.top + 2)
                .padding(.bottom, insets.bottom + 6)
                .frame(width: proxy.size.width, height: proxy.size.height, alignment: .center)
        }
        .onAppear {
            UIApplication.shared.isIdleTimerDisabled = true
        }
        .onDisappear {
            UIApplication.shared.isIdleTimerDisabled = false
        }
    }

    // MARK: - Layout

    private func layout(availableWidth: CGFloat, availableHeight: CGFloat) -> some View {
        let landscape = availableWidth > availableHeight
        let horizontalPadding: CGFloat = landscape ? 14 : 12
        let columnSpacing: CGFloat = landscape ? 12 : 10
        let headerHeight: CGFloat = landscape ? 32 : 36
        let verticalSpacing: CGFloat = landscape ? 6 : 10

        // Cap the content width so the lock screen stays readable on tablets.
        let contentWidth: CGFloat = min(max(220, availableWidth - horizontalPadding * 2), landscape ? 1240 : 760)
        let contentHeight = max(160, availableHeight - headerHeight - verticalSpacing - 8)
        let clockWidth = (contentWidth - columnSpacing) * (landscape ? 0.46 : 0.47)
        let weatherWidth = contentWidth - columnSpacing - clockWidth
        let clockSideLeft = layout.clockSide == .left

        return VStack(spacing: verticalSpacing) {
            header(landscape: landscape)
                .frame(width: contentWidth, height: headerHeight)

            HStack(alignment: .center, spacing: columnSpacing) {
                if clockSideLeft {
                    clockPanel(width: clockWidth, height: contentHeight, landscape: landscape)
                    weatherPanel(width: weatherWidth, height: contentHeight, landscape: landscape)
                } else {
                    weatherPanel(width: weatherWidth, height: contentHeight, landscape: landscape)
                    clockPanel(width: clockWidth, height: contentHeight, landscape: landscape)
                }
            }
            .frame(width: contentWidth, height: contentHeight)
        }
    }

    private func header(landscape: Bool) -> some View {
        HStack(spacing: 8) {
            Image(systemName: "lock.fill")
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(theme.accent)

            Text("LOCK SCREEN")
                .font(.system(size: 12, weight: .heavy, design: .rounded))
                .tracking(2.0)
                .foregroundStyle(theme.primaryText.opacity(0.92))
                .lineLimit(1)

            Spacer(minLength: 8)

            Button(action: onUnlock) {
                HStack(spacing: 5) {
                    Image(systemName: "lock.open.fill")
                        .font(.system(size: 10, weight: .bold))

                    Text("Unlock")
                        .font(.system(size: 13, weight: .bold, design: .rounded))
                }
                .foregroundStyle(theme.primaryText)
                .padding(.horizontal, 13)
                .padding(.vertical, landscape ? 6 : 8)
                .background(Capsule().fill(theme.cardFill))
                .overlay(Capsule().stroke(theme.cardStroke, lineWidth: 1))
                .contentShape(Capsule())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Exit Lock Screen")
            .accessibilityIdentifier("unlock-button")
        }
        .padding(.horizontal, 4)
    }

    // MARK: - Clock panel

    private func clockPanel(width: CGFloat, height: CGFloat, landscape: Bool) -> some View {
        let horizontalPadding: CGFloat = landscape ? 16 : 8
        let verticalPadding: CGFloat = landscape ? 10 : 16
        let innerWidth = max(64, width - horizontalPadding * 2)
        let innerHeight = max(120, height - verticalPadding * 2)
        // Developer mode relaxes the hard pixel caps so the developer sliders can
        // push the clocks past the Small/Medium/Large limits.
        let timeCap: CGFloat = layout.relaxesSizeCaps ? 240 : 70
        let timeSize = min(max(innerWidth * (landscape ? 0.22 : 0.36) * layout.digitalTimeScale, 36), timeCap)
        let spacing: CGFloat = landscape ? 8 : 20
        let estimatedDigitalHeight = 46 + timeSize * 1.2
        let analogBudget = innerHeight - estimatedDigitalHeight - spacing
        let cap: CGFloat = layout.relaxesSizeCaps ? 600 : (landscape ? 190 : 210)
        let analogSide = max(64, min(innerWidth * layout.analogScale, analogBudget, cap))

        // A single timeline drives both clocks so the analog hands and digital
        // readout always show the exact same instant.
        return TimelineView(.periodic(from: .now, by: 1.0)) { context in
            VStack(spacing: spacing) {
                if layout.digitalOrder == .aboveAnalog {
                    digitalClock(
                        date: context.date,
                        width: innerWidth,
                        timeSize: timeSize,
                        landscape: landscape
                    )

                    analogClock(side: analogSide, date: context.date)
                } else {
                    analogClock(side: analogSide, date: context.date)

                    digitalClock(
                        date: context.date,
                        width: innerWidth,
                        timeSize: timeSize,
                        landscape: landscape
                    )
                }
            }
            .padding(.horizontal, horizontalPadding)
            .padding(.vertical, verticalPadding)
            .frame(width: width, height: height)
        }
    }

    private func analogClock(side: CGFloat, date: Date) -> some View {
        AnalogClockView(theme: theme, date: date)
            .frame(width: side, height: side)
    }

    private func digitalClock(date: Date, width: CGFloat, timeSize: CGFloat, landscape: Bool) -> some View {
        let dateText = ClockFormatter.dateString(for: date).uppercased()
        let timeText = ClockFormatter.timeString(for: date, use24Hour: uses24Hour)
        let secondsText = ClockFormatter.secondsString(for: date)
        let period = ClockFormatter.periodString(for: date)

        return VStack(alignment: .leading, spacing: landscape ? 2 : 5) {
            Text(dateText)
                .font(.system(size: landscape ? 11 : 10, weight: .heavy, design: .rounded))
                .tracking(landscape ? 1.2 : 1.4)
                .foregroundStyle(theme.secondaryText)
                .lineLimit(1)
                .minimumScaleFactor(0.5)

            Text(timeText)
                .font(.system(size: timeSize, weight: .bold, design: .rounded))
                .monospacedDigit()
                .foregroundStyle(theme.primaryText)
                .lineLimit(1)
                .minimumScaleFactor(0.45)
                .shadow(color: theme.accent.opacity(0.35), radius: 18, x: 0, y: 8)

            HStack(spacing: 6) {
                if !uses24Hour {
                    Text(period)
                        .font(.system(size: 11, weight: .heavy, design: .rounded))
                        .foregroundStyle(theme.primaryText)
                        .padding(.horizontal, 7)
                        .padding(.vertical, 3)
                        .background(Capsule().fill(Color.white.opacity(0.14)))
                }

                Text(secondsText)
                    .font(.system(size: landscape ? 19 : 20, weight: .bold, design: .rounded))
                    .monospacedDigit()
                    .foregroundStyle(theme.accent)

                Text("SEC")
                    .font(.system(size: 9, weight: .heavy, design: .rounded))
                    .tracking(1.1)
                    .foregroundStyle(theme.secondaryText)
            }
        }
        .frame(width: width, alignment: .leading)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(
            Text(verbatim: "\(dateText), \(ClockFormatter.clockTime(date, use24Hour: uses24Hour)) and \(secondsText) seconds")
        )
    }

    // MARK: - Weather panel

    private func weatherPanel(width: CGFloat, height: CGFloat, landscape: Bool) -> some View {
        let horizontalPadding: CGFloat = landscape ? 20 : 11
        let verticalPadding: CGFloat = landscape ? 12 : 16
        let innerWidth = max(80, width - horizontalPadding * 2)
        let isWide = innerWidth >= 260 && layout.weatherShowsFourColumns
        let spacing: CGFloat = (isWide ? 10 : 14) * layout.weatherSpacingScale
        let fontScale = layout.weatherFontScale

        return VStack(alignment: .leading, spacing: spacing) {
            placeButton(isWide: isWide)

            if let snapshot = weather.snapshot {
                conditionsView(snapshot, isWide: isWide, innerWidth: innerWidth, layout: layout)
                feelsAndRange(snapshot, isWide: isWide, fontScale: fontScale)
                metricsGrid(snapshot, isWide: isWide, fontScale: fontScale)

                if let message = weather.errorMessage {
                    Text(message)
                        .font(.system(size: 10.5 * fontScale, weight: .medium, design: .rounded))
                        .foregroundStyle(theme.accentSecondary)
                        .lineLimit(2)
                        .fixedSize(horizontal: false, vertical: true)
                }
            } else if weather.isLoading {
                weatherLoadingView
            } else {
                weatherEmptyView(isWide: isWide)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, horizontalPadding)
        .padding(.vertical, verticalPadding)
        .frame(width: width, height: height)
    }

    private func placeButton(isWide: Bool) -> some View {
        Button(action: onChooseCity) {
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 5) {
                    Image(systemName: weather.isUsingCurrentLocation ? "location.fill" : "mappin.and.ellipse")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundStyle(theme.accent)

                    Text(weather.placeName)
                        .font(.system(size: isWide ? 16 : 14, weight: .bold, design: .rounded))
                        .foregroundStyle(theme.primaryText)
                        .lineLimit(1)
                        .minimumScaleFactor(0.7)

                    Image(systemName: "chevron.down")
                        .font(.system(size: 8, weight: .heavy))
                        .foregroundStyle(theme.secondaryText)
                }

                if !weather.placeSubtitle.isEmpty {
                    Text(weather.placeSubtitle)
                        .font(.system(size: 11, weight: .medium, design: .rounded))
                        .foregroundStyle(theme.secondaryText)
                        .lineLimit(1)
                        .minimumScaleFactor(0.75)
                        .padding(.leading, 16)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Change location. Current place: \(weather.placeName)")
    }

    private func conditionsView(_ snapshot: WeatherSnapshot, isWide: Bool, innerWidth: CGFloat, layout: LockScreenLayout) -> some View {
        let fontScale = layout.weatherFontScale
        let condition = WeatherCodeMapper.condition(for: snapshot.weatherCode, isDay: snapshot.isDay)
        // Developer mode raises the temperature caps so the weather slider keeps working past the tier limits.
        let wideTemperatureCap: CGFloat = layout.relaxesSizeCaps ? 220 : 92
        let narrowTemperatureCap: CGFloat = layout.relaxesSizeCaps ? 180 : 72
        let temperatureSize: CGFloat = isWide
            ? min(max(innerWidth * 0.19 * fontScale, 56), wideTemperatureCap)
            : min(max(innerWidth * 0.34 * fontScale, 44), narrowTemperatureCap)
        let iconBox: CGFloat = (isWide ? min(max(innerWidth * 0.21, 52), 76) : 56) * fontScale
        let conditionSize: CGFloat = (isWide ? 19 : 15) * fontScale

        return HStack(alignment: .center, spacing: 4) {
            VStack(alignment: .leading, spacing: 1) {
                Text(WeatherUnits.temperature(snapshot.temperatureC, usesFahrenheit: usesFahrenheit))
                    .font(.system(size: temperatureSize, weight: .bold, design: .rounded))
                    .monospacedDigit()
                    .foregroundStyle(theme.primaryText)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)

                Text(condition.description)
                    .font(.system(size: conditionSize, weight: .semibold, design: .rounded))
                    .foregroundStyle(theme.primaryText.opacity(0.94))
                    .lineLimit(2)
                    .minimumScaleFactor(0.8)
                    .fixedSize(horizontal: false, vertical: true)
            }

            Spacer(minLength: 2)

            ZStack {
                Circle()
                    .fill(
                        RadialGradient(
                            colors: [
                                theme.accent.opacity(0.30),
                                theme.accent.opacity(0.0)
                            ],
                            center: .center,
                            startRadius: 4,
                            endRadius: iconBox * 0.62
                        )
                    )

                Image(systemName: condition.symbolName)
                    .symbolRenderingMode(.hierarchical)
                    .font(.system(size: iconBox * 0.55, weight: .medium))
                    .foregroundStyle(
                        LinearGradient(
                            colors: [theme.accent, theme.accentSecondary],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    .shadow(color: theme.accent.opacity(0.35), radius: 10, x: 0, y: 6)
            }
            .frame(width: iconBox, height: iconBox)
            .accessibilityHidden(true)
        }
    }

    private func feelsAndRange(_ snapshot: WeatherSnapshot, isWide: Bool, fontScale: CGFloat) -> some View {
        let feels = "Feels like \(WeatherUnits.temperature(snapshot.apparentC, usesFahrenheit: usesFahrenheit))"
        let range = "H \(WeatherUnits.temperature(snapshot.highC, usesFahrenheit: usesFahrenheit))  ·  L \(WeatherUnits.temperature(snapshot.lowC, usesFahrenheit: usesFahrenheit))"

        return Group {
            if isWide {
                HStack(spacing: 8) {
                    infoText(feels, isWide: isWide, fontScale: fontScale)
                    Spacer(minLength: 4)
                    infoText(range, isWide: isWide, fontScale: fontScale)
                }
            } else {
                VStack(alignment: .leading, spacing: 3) {
                    infoText(feels, isWide: isWide, fontScale: fontScale)
                    infoText(range, isWide: isWide, fontScale: fontScale)
                }
            }
        }
    }

    private func infoText(_ string: String, isWide: Bool, fontScale: CGFloat) -> some View {
        Text(string)
            .font(.system(size: (isWide ? 13.5 : 12.5) * fontScale, weight: .semibold, design: .rounded))
            .monospacedDigit()
            .foregroundStyle(theme.secondaryText)
            .lineLimit(1)
            .minimumScaleFactor(0.75)
    }

    private func metricsGrid(_ snapshot: WeatherSnapshot, isWide: Bool, fontScale: CGFloat) -> some View {
        let columns = Array(
            repeating: GridItem(.flexible(), spacing: 6),
            count: isWide ? 4 : 2
        )

        return LazyVGrid(columns: columns, spacing: 6) {
            metricTile(
                icon: "drop.fill",
                value: "\(snapshot.humidity)%",
                label: "Humidity",
                fontScale: fontScale
            )
            metricTile(
                icon: "wind",
                value: WeatherUnits.wind(snapshot.windKph, usesFahrenheit: usesFahrenheit),
                label: "Wind",
                fontScale: fontScale
            )
            metricTile(
                icon: "sunrise.fill",
                value: ClockFormatter.clockTime(snapshot.sunrise, timeZone: snapshot.timeZone, use24Hour: uses24Hour),
                label: "Sunrise",
                fontScale: fontScale
            )
            metricTile(
                icon: "sunset.fill",
                value: ClockFormatter.clockTime(snapshot.sunset, timeZone: snapshot.timeZone, use24Hour: uses24Hour),
                label: "Sunset",
                fontScale: fontScale
            )
        }
    }

    private func metricTile(icon: String, value: String, label: String, fontScale: CGFloat) -> some View {
        VStack(spacing: 3) {
            Image(systemName: icon)
                .font(.system(size: 11 * fontScale, weight: .bold))
                .foregroundStyle(theme.accent)

            Text(value)
                .font(.system(size: 14 * fontScale, weight: .bold, design: .rounded))
                .monospacedDigit()
                .foregroundStyle(theme.primaryText)
                .lineLimit(1)
                .minimumScaleFactor(0.65)

            Text(label.uppercased())
                .font(.system(size: 8.5 * fontScale, weight: .heavy, design: .rounded))
                .tracking(0.8)
                .foregroundStyle(theme.secondaryText)
                .lineLimit(1)
                .minimumScaleFactor(0.7)
        }
        .padding(.horizontal, 4)
        .padding(.vertical, 8)
        .frame(maxWidth: .infinity)
        .accessibilityElement(children: .combine)
    }

    private var weatherLoadingView: some View {
        VStack(spacing: 12) {
            ProgressView()
                .controlSize(.large)
                .tint(theme.accent)

            Text("Reading the sky…")
                .font(.system(size: 14, weight: .semibold, design: .rounded))
                .foregroundStyle(theme.secondaryText)
        }
        .frame(maxWidth: .infinity, minHeight: 160)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("Loading weather")
    }

    private func weatherEmptyView(isWide: Bool) -> some View {
        VStack(spacing: 10) {
            Image(systemName: "exclamationmark.triangle.fill")
                .font(.system(size: 24, weight: .semibold))
                .foregroundStyle(theme.accent)

            Text(weather.errorMessage ?? "Weather isn't available yet.")
                .font(.system(size: 12.5, weight: .medium, design: .rounded))
                .foregroundStyle(theme.secondaryText)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)

            if isWide {
                HStack(spacing: 8) {
                    retryButton
                    chooseCityButton
                }
            } else {
                VStack(spacing: 8) {
                    retryButton
                    chooseCityButton
                }
            }
        }
        .frame(maxWidth: .infinity, minHeight: 150)
    }

    private var retryButton: some View {
        Button(action: onRetry) {
            Text("Try Again")
                .font(.system(size: 12.5, weight: .bold, design: .rounded))
                .foregroundStyle(Color(hex: 0x06131F))
                .padding(.horizontal, 14)
                .padding(.vertical, 9)
                .background(Capsule().fill(theme.accent))
        }
        .buttonStyle(.plain)
    }

    private var chooseCityButton: some View {
        Button(action: onChooseCity) {
            Text("Choose City")
                .font(.system(size: 12.5, weight: .bold, design: .rounded))
                .foregroundStyle(theme.primaryText)
                .padding(.horizontal, 14)
                .padding(.vertical, 9)
                .background(Capsule().fill(Color.white.opacity(0.08)))
                .overlay(Capsule().stroke(theme.cardStroke, lineWidth: 1))
        }
        .buttonStyle(.plain)
    }
}
