import SwiftUI

/// A real analog clock: ticking second hand, sweeping minute and hour hands.
struct AnalogClockView: View {
    let theme: ClockTheme

    var body: some View {
        TimelineView(.periodic(from: .now, by: 1.0)) { context in
            clockFace(at: context.date)
        }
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
                                Color.white.opacity(0.10),
                                Color.black.opacity(0.22)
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
                    let angle = Double(hour) * .pi / 6
                    Text("\(hour)")
                        .font(.system(size: side * 0.080, weight: .heavy, design: .rounded))
                        .foregroundStyle(hour == 12 ? theme.accent : theme.primaryText.opacity(0.92))
                        .position(
                            x: center.x + CGFloat(sin(angle)) * radius * 0.71,
                            y: center.y - CGFloat(cos(angle)) * radius * 0.71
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
            let angle = Double(tick) * .pi / 30
            let outer = radius * 0.94
            let inner = radius * (isMajor ? 0.85 : 0.895)

            var path = Path()
            path.move(to: point(center: center, radius: inner, angle: angle))
            path.addLine(to: point(center: center, radius: outer, angle: angle))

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

        // ClockHandAngles are in degrees; the drawing helpers below work in radians.
        let degreesToRadians = Double.pi / 180

        drawHand(
            in: &context,
            center: center,
            length: radius * 0.48,
            tail: 0,
            angle: angles.hour * degreesToRadians,
            color: theme.primaryText,
            width: radius * 0.052
        )
        drawHand(
            in: &context,
            center: center,
            length: radius * 0.68,
            tail: 0,
            angle: angles.minute * degreesToRadians,
            color: theme.primaryText,
            width: radius * 0.034
        )
        drawHand(
            in: &context,
            center: center,
            length: radius * 0.77,
            tail: radius * 0.16,
            angle: angles.second * degreesToRadians,
            color: theme.accent,
            width: radius * 0.018
        )
    }

    private func drawHand(
        in context: inout GraphicsContext,
        center: CGPoint,
        length: CGFloat,
        tail: CGFloat,
        angle: Double,
        color: Color,
        width: CGFloat
    ) {
        var path = Path()
        path.move(to: point(center: center, radius: -tail, angle: angle))
        path.addLine(to: point(center: center, radius: length, angle: angle))

        context.stroke(
            path,
            with: .color(color),
            style: StrokeStyle(lineWidth: width, lineCap: .round)
        )
    }

    private func point(center: CGPoint, radius: CGFloat, angle: Double) -> CGPoint {
        CGPoint(
            x: center.x + CGFloat(sin(angle)) * radius,
            y: center.y - CGFloat(cos(angle)) * radius
        )
    }
}
