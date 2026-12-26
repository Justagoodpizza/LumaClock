import SwiftUI

/// Glass card showing the active place, current conditions, daily details, and next 24 hours.
struct WeatherCardView: View {
    @ObservedObject var weather: WeatherStore
    let theme: ClockTheme
    let usesFahrenheit: Bool
    let uses24Hour: Bool
    let onSearch: () -> Void
    let onRetry: () -> Void
    /// Tighter spacing and type for the landscape dashboard, where the card lives in a column.
    var compact: Bool = false

    private let columns = [
        GridItem(.flexible(), spacing: 8),
        GridItem(.flexible(), spacing: 8)
    ]

    var body: some View {
        VStack(alignment: .leading, spacing: compact ? 12 : 18) {
            header

            if let snapshot = weather.snapshot {
                forecastContent(snapshot)
                if let message = weather.errorMessage {
                    inlineError(message)
                }
            } else if weather.isLoading {
                loadingView
            } else {
                emptyView
            }
        }
        .padding(compact ? 16 : 20)
        .background {
            RoundedRectangle(cornerRadius: 30, style: .continuous)
                .fill(.ultraThinMaterial)
                .overlay {
                    RoundedRectangle(cornerRadius: 30, style: .continuous)
                        .fill(theme.cardFill)
                }
        }
        .overlay {
            RoundedRectangle(cornerRadius: 30, style: .continuous)
                .stroke(theme.cardStroke, lineWidth: 1)
        }
        .shadow(color: Color.black.opacity(0.22), radius: 26, x: 0, y: 16)
    }

    // MARK: - Header

    private var header: some View {
        HStack(spacing: 10) {
            Button(action: onSearch) {
                HStack(spacing: 8) {
                    Image(systemName: weather.isUsingCurrentLocation ? "location.fill" : "mappin.and.ellipse")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundStyle(theme.accent)

                    VStack(alignment: .leading, spacing: 1) {
                        Text(weather.placeName)
                            .font(.system(size: compact ? 15 : 16, weight: .bold, design: .rounded))
                            .foregroundStyle(theme.primaryText)
                            .lineLimit(1)

                        if !weather.placeSubtitle.isEmpty {
                            Text(weather.placeSubtitle)
                                .font(.system(size: compact ? 11 : 12, weight: .medium, design: .rounded))
                                .foregroundStyle(theme.secondaryText)
                                .lineLimit(1)
                        }
                    }

                    Image(systemName: "chevron.down")
                        .font(.system(size: 10, weight: .heavy))
                        .foregroundStyle(theme.secondaryText)
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Change location. Current place: \(weather.placeName)")

            Spacer(minLength: 8)

            if weather.isLoading && weather.snapshot != nil {
                ProgressView()
                    .controlSize(.small)
                    .tint(theme.accent)
            } else if weather.snapshot != nil {
                HStack(spacing: 5) {
                    Circle()
                        .fill(theme.accent)
                        .frame(width: 6, height: 6)

                    Text("LIVE")
                        .font(.system(size: 10, weight: .heavy, design: .rounded))
                        .tracking(1.3)
                        .foregroundStyle(theme.secondaryText)
                }
                .accessibilityLabel("Weather is up to date")
            }
        }
    }

    // MARK: - Forecast

    private func forecastContent(_ snapshot: WeatherSnapshot) -> some View {
        let condition = WeatherCodeMapper.condition(for: snapshot.weatherCode, isDay: snapshot.isDay)

        return VStack(alignment: .leading, spacing: compact ? 12 : 18) {
            HStack(alignment: .center, spacing: 8) {
                VStack(alignment: .leading, spacing: 4) {
                    Text(WeatherUnits.temperature(snapshot.temperatureC, usesFahrenheit: usesFahrenheit))
                        .font(.system(size: compact ? 44 : 62, weight: .bold, design: .rounded))
                        .monospacedDigit()
                        .foregroundStyle(theme.primaryText)
                        .lineLimit(1)
                        .minimumScaleFactor(0.8)

                    Text(condition.description)
                        .font(.system(size: compact ? 15 : 17, weight: .semibold, design: .rounded))
                        .foregroundStyle(theme.primaryText.opacity(0.94))

                    Text(
                        "Feels like \(WeatherUnits.temperature(snapshot.apparentC, usesFahrenheit: usesFahrenheit))   H \(WeatherUnits.temperature(snapshot.highC, usesFahrenheit: usesFahrenheit))  ·  L \(WeatherUnits.temperature(snapshot.lowC, usesFahrenheit: usesFahrenheit))"
                    )
                    .font(.system(size: compact ? 12 : 13, weight: .medium, design: .rounded))
                    .monospacedDigit()
                    .foregroundStyle(theme.secondaryText)
                    .lineLimit(2)
                    .fixedSize(horizontal: false, vertical: true)
                }

                Spacer(minLength: 4)

                ZStack {
                    Circle()
                        .fill(
                            RadialGradient(
                                colors: [
                                    theme.accent.opacity(0.34),
                                    theme.accent.opacity(0.0)
                                ],
                                center: .center,
                                startRadius: 4,
                                endRadius: compact ? 40 : 60
                            )
                        )
                        .frame(width: compact ? 72 : 116, height: compact ? 72 : 116)

                    Image(systemName: condition.symbolName)
                        .symbolRenderingMode(.hierarchical)
                        .font(.system(size: compact ? 38 : 58, weight: .medium))
                        .foregroundStyle(
                            LinearGradient(
                                colors: [theme.accent, theme.accentSecondary],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            )
                        )
                        .shadow(color: theme.accent.opacity(0.35), radius: compact ? 10 : 14, x: 0, y: 8)
                }
                .frame(width: compact ? 64 : 104, height: compact ? 64 : 104)
                .accessibilityHidden(true)
            }

            LazyVGrid(columns: columns, spacing: 8) {
                MetricTile(
                    icon: "drop.fill",
                    title: "Humidity",
                    value: "\(snapshot.humidity)%",
                    theme: theme,
                    compact: compact
                )
                MetricTile(
                    icon: "wind",
                    title: "Wind",
                    value: WeatherUnits.wind(snapshot.windKph, usesFahrenheit: usesFahrenheit),
                    theme: theme,
                    compact: compact
                )
                MetricTile(
                    icon: "sunrise.fill",
                    title: "Sunrise",
                    value: ClockFormatter.clockTime(snapshot.sunrise, timeZone: snapshot.timeZone, use24Hour: uses24Hour),
                    theme: theme,
                    compact: compact
                )
                MetricTile(
                    icon: "sunset.fill",
                    title: "Sunset",
                    value: ClockFormatter.clockTime(snapshot.sunset, timeZone: snapshot.timeZone, use24Hour: uses24Hour),
                    theme: theme,
                    compact: compact
                )
            }

            if !snapshot.hourly.isEmpty {
                VStack(alignment: .leading, spacing: compact ? 8 : 10) {
                    HStack {
                        Text("NEXT 24 HOURS")
                            .font(.system(size: 11, weight: .heavy, design: .rounded))
                            .tracking(1.6)
                            .foregroundStyle(theme.secondaryText)

                        Spacer()

                        Image(systemName: "clock")
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(theme.secondaryText)
                    }

                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(Array(snapshot.hourly.prefix(24))) { hour in
                                HourlyCell(
                                    hour: hour,
                                    isNow: hour.id == snapshot.hourly.first?.id,
                                    theme: theme,
                                    timeZone: snapshot.timeZone,
                                    usesFahrenheit: usesFahrenheit,
                                    uses24Hour: uses24Hour
                                )
                            }
                        }
                        .padding(.horizontal, 1)
                        .padding(.vertical, 2)
                    }
                }
            }
        }
    }

    // MARK: - States

    private var loadingView: some View {
        VStack(spacing: 12) {
            ProgressView()
                .controlSize(.large)
                .tint(theme.accent)

            Text("Reading the sky…")
                .font(.system(size: 15, weight: .semibold, design: .rounded))
                .foregroundStyle(theme.secondaryText)
        }
        .frame(maxWidth: .infinity, minHeight: compact ? 150 : 220)
        .accessibilityElement(children: .combine)
        .accessibilityLabel("Loading weather")
    }

    private var emptyView: some View {
        VStack(spacing: 12) {
            Image(systemName: "exclamationmark.triangle.fill")
                .font(.system(size: 28, weight: .semibold))
                .foregroundStyle(theme.accent)

            Text(weather.errorMessage ?? "Weather isn't available yet.")
                .font(.system(size: 14, weight: .medium, design: .rounded))
                .foregroundStyle(theme.secondaryText)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)

            HStack(spacing: 10) {
                Button(action: onRetry) {
                    actionLabel("Try Again", icon: "arrow.clockwise", filled: true)
                }
                .buttonStyle(.plain)

                Button(action: onSearch) {
                    actionLabel("Choose City", icon: "magnifyingglass", filled: false)
                }
                .buttonStyle(.plain)
            }
            .padding(.top, 2)
        }
        .frame(maxWidth: .infinity, minHeight: compact ? 150 : 210)
        .padding(.horizontal, 6)
    }

    private func actionLabel(_ title: String, icon: String, filled: Bool) -> some View {
        HStack(spacing: 6) {
            Image(systemName: icon)
                .font(.system(size: 12, weight: .bold))

            Text(title)
                .font(.system(size: 14, weight: .bold, design: .rounded))
        }
        .foregroundStyle(filled ? Color(hex: 0x06131F) : theme.primaryText)
        .padding(.horizontal, 16)
        .padding(.vertical, 11)
        .background(
            Capsule()
                .fill(filled ? theme.accent : Color.white.opacity(0.08))
        )
        .overlay(
            Capsule()
                .stroke(filled ? Color.clear : theme.cardStroke, lineWidth: 1)
        )
    }

    private func inlineError(_ message: String) -> some View {
        HStack(spacing: 8) {
            Image(systemName: "exclamationmark.triangle.fill")
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(theme.accentSecondary)

            Text(message)
                .font(.system(size: 12, weight: .medium, design: .rounded))
                .foregroundStyle(theme.secondaryText)
                .fixedSize(horizontal: false, vertical: true)

            Spacer(minLength: 0)

            Button("Retry", action: onRetry)
                .font(.system(size: 12, weight: .bold, design: .rounded))
                .foregroundStyle(theme.accent)
                .buttonStyle(.plain)
        }
        .padding(12)
        .background(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(Color.black.opacity(0.16))
        )
    }
}

// MARK: - Supporting Views

private struct MetricTile: View {
    let icon: String
    let title: String
    let value: String
    let theme: ClockTheme
    var compact: Bool = false

    var body: some View {
        HStack(spacing: compact ? 7 : 9) {
            Image(systemName: icon)
                .font(.system(size: compact ? 11 : 13, weight: .bold))
                .foregroundStyle(theme.accent)
                .frame(width: compact ? 24 : 28, height: compact ? 24 : 28)
                .background(Circle().fill(theme.accent.opacity(0.15)))

            VStack(alignment: .leading, spacing: 1) {
                Text(title)
                    .font(.system(size: compact ? 10 : 11, weight: .semibold, design: .rounded))
                    .foregroundStyle(theme.secondaryText)
                    .lineLimit(1)

                Text(value)
                    .font(.system(size: compact ? 14 : 15, weight: .bold, design: .rounded))
                    .monospacedDigit()
                    .foregroundStyle(theme.primaryText)
                    .lineLimit(1)
                    .minimumScaleFactor(0.72)
            }

            Spacer(minLength: 0)
        }
        .padding(.horizontal, compact ? 8 : 10)
        .padding(.vertical, compact ? 8 : 10)
        .frame(maxWidth: .infinity, minHeight: compact ? 50 : 58, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: compact ? 14 : 16, style: .continuous)
                .fill(Color.white.opacity(0.07))
        )
        .overlay(
            RoundedRectangle(cornerRadius: compact ? 14 : 16, style: .continuous)
                .stroke(Color.white.opacity(0.09), lineWidth: 1)
        )
        .accessibilityElement(children: .combine)
    }
}

private struct HourlyCell: View {
    let hour: HourlyForecast
    let isNow: Bool
    let theme: ClockTheme
    let timeZone: TimeZone
    let usesFahrenheit: Bool
    let uses24Hour: Bool

    private var condition: WeatherCondition {
        WeatherCodeMapper.condition(for: hour.weatherCode, isDay: hour.isDay)
    }

    private var hourText: String {
        if isNow { return "Now" }
        return ClockFormatter.hourLabel(for: hour.time, timeZone: timeZone, use24Hour: uses24Hour)
    }

    private var accessibilityText: String {
        var text = "\(hourText), \(condition.description), \(WeatherUnits.temperature(hour.temperatureC, usesFahrenheit: usesFahrenheit))"
        if hour.precipitationChance >= 20 {
            text += ", \(hour.precipitationChance) percent chance of precipitation"
        }
        return text
    }

    var body: some View {
        VStack(spacing: 7) {
            Text(hourText)
                .font(.system(size: 11, weight: .bold, design: .rounded))
                .foregroundStyle(isNow ? theme.accent : theme.secondaryText)
                .lineLimit(1)
                .minimumScaleFactor(0.75)

            Image(systemName: condition.symbolName)
                .symbolRenderingMode(.hierarchical)
                .font(.system(size: 21, weight: .semibold))
                .foregroundStyle(isNow ? theme.accent : theme.primaryText)
                .frame(height: 24)
                .accessibilityHidden(true)

            Text(WeatherUnits.temperature(hour.temperatureC, usesFahrenheit: usesFahrenheit))
                .font(.system(size: 14, weight: .bold, design: .rounded))
                .monospacedDigit()
                .foregroundStyle(theme.primaryText)

            HStack(spacing: 2) {
                if hour.precipitationChance >= 20 {
                    Image(systemName: "drop.fill")
                        .font(.system(size: 7, weight: .bold))

                    Text("\(hour.precipitationChance)%")
                        .font(.system(size: 9, weight: .bold, design: .rounded))
                }
            }
            .foregroundStyle(theme.accentSecondary)
            .frame(height: 11)
        }
        .frame(width: 58)
        .padding(.vertical, 10)
        .background(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .fill(isNow ? theme.accent.opacity(0.16) : Color.white.opacity(0.06))
        )
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(isNow ? theme.accent.opacity(0.42) : Color.white.opacity(0.07), lineWidth: 1)
        )
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(accessibilityText)
    }
}
