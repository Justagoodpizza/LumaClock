import SwiftUI

/// The hero clock. TimelineView ticks once per second without a manually managed Timer.
struct ClockSection: View {
    let theme: ClockTheme
    let uses24Hour: Bool
    /// Slightly smaller type used in the landscape dashboard.
    var compact: Bool = false

    var body: some View {
        TimelineView(.periodic(from: .now, by: 1.0)) { context in
            let date = context.date

            VStack(spacing: compact ? 6 : 10) {
                Text(ClockFormatter.dateString(for: date))
                    .font(.system(size: compact ? 14 : 16, weight: .semibold, design: .rounded))
                    .foregroundStyle(theme.secondaryText)
                    .lineLimit(1)
                    .minimumScaleFactor(0.8)

                HStack(alignment: .center, spacing: 8) {
                    Text(ClockFormatter.timeString(for: date, use24Hour: uses24Hour))
                        .font(.system(size: compact ? 68 : 88, weight: .bold, design: .rounded))
                        .monospacedDigit()
                        .foregroundStyle(theme.primaryText)
                        .lineLimit(1)
                        .minimumScaleFactor(0.55)
                        .layoutPriority(1)
                        .shadow(color: theme.accent.opacity(0.30), radius: compact ? 18 : 22, x: 0, y: 8)

                    VStack(alignment: .leading, spacing: 2) {
                        if !uses24Hour {
                            Text(ClockFormatter.periodString(for: date))
                                .font(.system(size: compact ? 12 : 14, weight: .heavy, design: .rounded))
                                .foregroundStyle(theme.primaryText)
                                .padding(.horizontal, 8)
                                .padding(.vertical, 3)
                                .background(Capsule().fill(Color.white.opacity(0.14)))
                        }

                        Text(ClockFormatter.secondsString(for: date))
                            .font(.system(size: compact ? 19 : 22, weight: .bold, design: .rounded))
                            .monospacedDigit()
                            .foregroundStyle(theme.accent)
                    }
                    .frame(minWidth: 34, alignment: .leading)
                }
            }
            .frame(maxWidth: .infinity)
            .padding(.top, compact ? 2 : 12)
            .padding(.bottom, 2)
            .accessibilityElement(children: .ignore)
            .accessibilityLabel(
                "\(ClockFormatter.clockTime(date, use24Hour: uses24Hour)), \(ClockFormatter.dateString(for: date))"
            )
        }
    }
}
