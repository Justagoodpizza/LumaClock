import SwiftUI

/// A real analog clock: ticking second hand, sweeping hour and minute hands.
/// The caller supplies the date so the dial always shows the exact instant the
/// digital clock is displaying.
struct AnalogClockView: View {
    let theme: ClockTheme
    let date: Date

    var body: some View {
        clockFace(at: date)
            .aspectRatio(1, contentMode: .fit)
    }

    private func clockFace(at date: Date) -> some View {
        let angles = ClockHandAngles(date: date)

        return GeometryReader { proxy in
            let side = min(proxy.size.width, proxy.size.height)
            let center = CGPoint(x: proxy.size.width / 2, y: proxy.size.height / 2)
            let radius = side / 2

            ZStack {
                Circle()
                    .fill(
                        RadialGradient(
                            colors: [
                                Color.white.opacity(theme.isDark ? 0.06 : 0.10),
                                Color.black.opacity(theme.isDark ? 0.30 : 0.22)
                            ],
                            center: .center,
                            startRadius: 0,
                            endRadius: radius
                        )
                    )

                Circle()
                    .stroke(theme.cardStroke, lineWidth: 1.5)
                    .padding(1)

                Circle()
                    .stroke(theme.accent.opacity(0.20), lineWidth: 1)
                    .padding(side * 0.055)

                Canvas { context, size in
                    drawTicks(in: &context, size: size)
                    drawHands(in: &context, size: size, angles: angles)
                }

                ForEach(1...12, id: \.self) { hour in
                    Text("\(hour)")
                        .font(.system(size: side * 0.080, weight: .heavy, design: .rounded))
                        .foregroundStyle(hour == 12 ? theme.accent : theme.primaryText.opacity(0.92))
                        .position(
                            ClockDialGeometry.point(
                                center: center,
                                radius: radius * 0.71,
                                degrees: Double(hour) * 30
                            )
                        )
                }

                Circle()
                    .fill(theme.accent)
                    .frame(width: side * 0.056, height: side * 0.056)
                    .position(center)
                    .shadow(color: theme.accent.opacity(0.6), radius: side * 0.025)

                Circle()
                    .fill(theme.primaryText)
                    .frame(width: side * 0.022, height: side * 0.022)
                    .position(center)
            }
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(Text("Analog clock"))
        .accessibilityValue(Text(ClockFormatter.clockTime(date, use24Hour: true)))
    }

    private func drawTicks(in context: inout GraphicsContext, size: CGSize) {
        let center = CGPoint(x: size.width / 2, y: size.height / 2)
        let radius = min(size.width, size.height) / 2

        for tick in 0..<60 {
            let isMajor = tick % 5 == 0
            let degrees = Double(tick) * 6
            let outer = radius * 0.94
            let inner = radius * (isMajor ? 0.85 : 0.895)

            var path = Path()
            path.move(
                to: ClockDialGeometry.point(center: center, radius: inner, degrees: degrees)
            )
            path.addLine(
                to: ClockDialGeometry.point(center: center, radius: outer, degrees: degrees)
            )

            context.stroke(
                path,
                with: .color(isMajor ? theme.primaryText.opacity(0.75) : theme.secondaryText.opacity(0.32)),
                style: StrokeStyle(lineWidth: isMajor ? 2.2 : 1.1, lineCap: .round)
            )
        }
    }

    private func drawHands(in context: inout GraphicsContext, size: CGSize, angles: ClockHandAngles) {
        let center = CGPoint(x: size.width / 2, y: size.height / 2)
        let radius = min(size.width, size.height) / 2

        // ClockHandAngles are already in degrees clockwise from 12 o'clock, the same
        // unit ClockDialGeometry expects.
        drawHand(
            in: &context,
            center: center,
            length: radius * 0.48,
            tail: 0,
            degrees: angles.hour,
            color: theme.primaryText,
            width: radius * 0.052
        )
        drawHand(
            in: &context,
            center: center,
            length: radius * 0.68,
            tail: 0,
            degrees: angles.minute,
            color: theme.primaryText,
            width: radius * 0.034
        )
        drawHand(
            in: &context,
            center: center,
            length: radius * 0.77,
            tail: radius * 0.16,
            degrees: angles.second,
            color: theme.accent,
            width: radius * 0.018
        )
    }

    private func drawHand(
        in context: inout GraphicsContext,
        center: CGPoint,
        length: CGFloat,
        tail: CGFloat,
        degrees: Double,
        color: Color,
        width: CGFloat
    ) {
        var path = Path()
        path.move(
            to: ClockDialGeometry.point(center: center, radius: -tail, degrees: degrees)
        )
        path.addLine(
            to: ClockDialGeometry.point(center: center, radius: length, degrees: degrees)
        )

        context.stroke(
            path,
            with: .color(color),
            style: StrokeStyle(lineWidth: width, lineCap: .round)
        )
    }
}
