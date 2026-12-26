import SwiftUI

/// Full-screen gradient with slowly drifting color orbs. Respects Reduce Motion.
struct AnimatedThemeBackground: View {
    let theme: ClockTheme

    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var isAnimating = false

    var body: some View {
        let orbStops: [Double] = theme.isDark ? [0.42, 0.16, 0.0] : [0.68, 0.26, 0.0]
        let shadeStops: [Double] = theme.isDark ? [0.10, 0.30, 0.56] : [0.02, 0.10, 0.32]

        GeometryReader { proxy in
            ZStack {
                LinearGradient(
                    colors: theme.background,
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                )

                orb(color: theme.orbs[0], stops: orbStops, size: proxy.size.width * 0.95)
                    .position(
                        x: proxy.size.width * (isAnimating ? 0.12 : 0.28),
                        y: proxy.size.height * (isAnimating ? 0.18 : 0.10)
                    )

                orb(color: theme.orbs[1], stops: orbStops, size: proxy.size.width * 0.90)
                    .position(
                        x: proxy.size.width * (isAnimating ? 0.96 : 0.82),
                        y: proxy.size.height * (isAnimating ? 0.34 : 0.24)
                    )

                orb(color: theme.orbs[2], stops: orbStops, size: proxy.size.width * 1.05)
                    .position(
                        x: proxy.size.width * (isAnimating ? 0.30 : 0.56),
                        y: proxy.size.height * (isAnimating ? 0.88 : 0.78)
                    )

                LinearGradient(
                    colors: shadeStops.map { Color.black.opacity($0) },
                    startPoint: .top,
                    endPoint: .bottom
                )
            }
            .frame(width: proxy.size.width, height: proxy.size.height)
        }
        .ignoresSafeArea()
        .onAppear {
            guard !reduceMotion else { return }
            withAnimation(.easeInOut(duration: 11).repeatForever(autoreverses: true)) {
                isAnimating = true
            }
        }
    }

    private func orb(color: Color, stops: [Double], size: CGFloat) -> some View {
        Circle()
            .fill(
                RadialGradient(
                    colors: [
                        color.opacity(stops[0]),
                        color.opacity(stops[1]),
                        color.opacity(stops[2])
                    ],
                    center: .center,
                    startRadius: 0,
                    endRadius: size * 0.5
                )
            )
            .frame(width: size, height: size)
            .blur(radius: 24)
            .allowsHitTesting(false)
    }
}
