import SwiftUI

/// Full-screen gradient with slowly drifting color orbs. Respects Reduce Motion.
struct AnimatedThemeBackground: View {
    let theme: ClockTheme

    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var isAnimating = false

    var body: some View {
        GeometryReader { proxy in
            ZStack {
                LinearGradient(
                    colors: theme.background,
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                )

                orb(color: theme.orbs[0], size: proxy.size.width * 0.95)
                    .position(
                        x: proxy.size.width * (isAnimating ? 0.12 : 0.28),
                        y: proxy.size.height * (isAnimating ? 0.18 : 0.10)
                    )

                orb(color: theme.orbs[1], size: proxy.size.width * 0.90)
                    .position(
                        x: proxy.size.width * (isAnimating ? 0.96 : 0.82),
                        y: proxy.size.height * (isAnimating ? 0.34 : 0.24)
                    )

                orb(color: theme.orbs[2], size: proxy.size.width * 1.05)
                    .position(
                        x: proxy.size.width * (isAnimating ? 0.30 : 0.56),
                        y: proxy.size.height * (isAnimating ? 0.88 : 0.78)
                    )

                LinearGradient(
                    colors: [
                        Color.black.opacity(0.02),
                        Color.black.opacity(0.10),
                        Color.black.opacity(0.32)
                    ],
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

    private func orb(color: Color, size: CGFloat) -> some View {
        Circle()
            .fill(
                RadialGradient(
                    colors: [
                        color.opacity(0.68),
                        color.opacity(0.26),
                        color.opacity(0.0)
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
