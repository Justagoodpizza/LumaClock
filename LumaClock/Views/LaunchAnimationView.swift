import SwiftUI

/// Launch-time brand animation, shown once per app open before the main UI.
///
/// The mark assembles itself on the theme background: the sun icon springs in, the
/// "LUMA CLOCK" wordmark staggers up letter by letter, and a mini analog dial winds
/// from 12:00 to the current time — then the whole overlay dissolves into the app.
/// Tap anywhere to skip. Under Reduce Motion it becomes a short fade with no movement.
///
/// Draft — not wired into ContentView yet, pending review.
struct LaunchAnimationView: View {
    let theme: ClockTheme
    let onFinished: () -> Void

    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    private static let wordmark = Array("LUMA CLOCK")

    /// Where each hand points, captured once when the view is created.
    private let handAngles = ClockHandAngles(date: .now)

    @State private var iconShown = false
    @State private var shownLetterCount = 0
    @State private var dialShown = false
    @State private var sweep: CGFloat = 0
    @State private var overlayOpacity: Double = 1
    @State private var overlayScale: CGFloat = 1
    @State private var isExiting = false
    @State private var choreography: Task<Void, Never>?

    // Choreography timeline (seconds from appear):
    //   icon 0.05 (spring 0.5) · letters from 0.05, 28ms stagger, 0.32 each
    //   dial 0.30 (0.3) · hand wind-up 0.42 (0.6) · hold · exit 0.28 (~1.43 total)

    var body: some View {
        ZStack {
            AnimatedThemeBackground(theme: theme)

            mark
                .scaleEffect(overlayScale)
        }
        .opacity(overlayOpacity)
        .contentShape(Rectangle())
        .onTapGesture { skip() }
        .accessibilityHidden(true)
        .onAppear { start() }
        .onDisappear { choreography?.cancel() }
    }

    // MARK: - Mark

    private var mark: some View {
        VStack(spacing: 20) {
            Image(systemName: "sun.horizon.fill")
                .font(.system(size: 42, weight: .semibold))
                .foregroundStyle(theme.accent)
                .shadow(color: theme.accent.opacity(0.55), radius: 18, y: 6)
                .scaleEffect(reduceMotion || iconShown ? 1 : 0.82)
                .opacity(iconShown ? 1 : 0)

            wordmarkRow

            miniDial
                .frame(width: 132, height: 132)
                .scaleEffect(reduceMotion || dialShown ? 1 : 0.9)
                .opacity(dialShown ? 1 : 0)
        }
    }

    private var wordmarkRow: some View {
        HStack(spacing: 0) {
            ForEach(Array(Self.wordmark.enumerated()), id: \.offset) { index, letter in
                Text(String(letter))
                    .opacity(shownLetterCount > index ? 1 : 0)
                    .offset(y: reduceMotion || shownLetterCount > index ? 0 : 10)
            }
        }
        .font(.system(size: 22, weight: .heavy, design: .rounded))
        .tracking(2.2)
        .foregroundStyle(theme.primaryText)
    }

    /// A simplified analog dial in the app's dial language: ring, major ticks, and
    /// hands that wind from 12 o'clock to the captured time as `sweep` goes 0 → 1.
    private var miniDial: some View {
        ZStack {
            Circle()
                .stroke(theme.cardStroke, lineWidth: 1.5)

            Circle()
                .stroke(theme.accent.opacity(0.20), lineWidth: 1)
                .padding(7)

            Canvas { context, size in
                let center = CGPoint(x: size.width / 2, y: size.height / 2)
                let radius = min(size.width, size.height) / 2

                for tick in 0..<12 {
                    let degrees = Double(tick) * 30
                    var path = Path()
                    path.move(
                        to: ClockDialGeometry.point(center: center, radius: radius * 0.84, degrees: degrees)
                    )
                    path.addLine(
                        to: ClockDialGeometry.point(center: center, radius: radius * 0.94, degrees: degrees)
                    )
                    context.stroke(
                        path,
                        with: .color(theme.primaryText.opacity(0.75)),
                        style: StrokeStyle(lineWidth: 2.2, lineCap: .round)
                    )
                }

                drawHand(
                    in: &context, center: center, radius: radius,
                    degrees: handAngles.hour * Double(sweep),
                    length: 0.46, tail: 0, width: 0.050, color: theme.primaryText
                )
                drawHand(
                    in: &context, center: center, radius: radius,
                    degrees: handAngles.minute * Double(sweep),
                    length: 0.66, tail: 0, width: 0.032, color: theme.primaryText
                )
                drawHand(
                    in: &context, center: center, radius: radius,
                    degrees: handAngles.second * Double(sweep),
                    length: 0.75, tail: 0.16, width: 0.017, color: theme.accent
                )
            }

            Circle()
                .fill(theme.accent)
                .frame(width: 7.4, height: 7.4)
                .shadow(color: theme.accent.opacity(0.6), radius: 3)

            Circle()
                .fill(theme.primaryText)
                .frame(width: 2.9, height: 2.9)
        }
    }

    /// Same hand-drawing convention as AnalogClockView, kept local to the draft so
    /// shipped code is untouched until this is approved.
    private func drawHand(
        in context: inout GraphicsContext,
        center: CGPoint,
        radius: CGFloat,
        degrees: Double,
        length: CGFloat,
        tail: CGFloat,
        width: CGFloat,
        color: Color
    ) {
        var path = Path()
        path.move(to: ClockDialGeometry.point(center: center, radius: -radius * tail, degrees: degrees))
        path.addLine(to: ClockDialGeometry.point(center: center, radius: radius * length, degrees: degrees))
        context.stroke(
            path,
            with: .color(color),
            style: StrokeStyle(lineWidth: radius * width, lineCap: .round)
        )
    }

    // MARK: - Choreography

    private func start() {
        // Restart even if a previous choreography was cancelled, so the overlay can
        // never sit frozen between appearances.
        guard choreography == nil || choreography?.isCancelled == true else { return }
        choreography = Task {
            if reduceMotion {
                await runReducedMotion()
            } else {
                await runFull()
            }
        }
    }

    /// CI screenshot aid: `-luma.demoScreen launchFreeze` settles the animation into
    /// a deterministic mid-wind frame and holds it, so the workflow can capture it.
    private var isFrozenForScreenshot: Bool {
        UserDefaults.standard.string(forKey: "luma.demoScreen") == "launchFreeze"
    }

    private func runFull() async {
        if isFrozenForScreenshot {
            iconShown = true
            shownLetterCount = Self.wordmark.count
            dialShown = true
            withAnimation(.timingCurve(0.23, 1, 0.32, 1, duration: 0.60)) { sweep = 0.55 }
            return
        }

        await sleep(0.05)
        guard !Task.isCancelled else { return }
        withAnimation(.spring(duration: 0.5, bounce: 0.2)) { iconShown = true }

        // Letters run concurrently with the dial and the wind-up.
        async let letters: Void = revealLetters()

        await sleep(0.25)
        guard !Task.isCancelled else { return }
        withAnimation(.timingCurve(0.23, 1, 0.32, 1, duration: 0.30)) { dialShown = true }

        await sleep(0.12)
        guard !Task.isCancelled else { return }
        // The hands wind from 12 o'clock to the captured time. Angle = target * sweep,
        // so the motion is monotonic no matter what time the app was opened.
        withAnimation(.timingCurve(0.23, 1, 0.32, 1, duration: 0.60)) { sweep = 1 }

        await sleep(0.60)
        _ = await letters
        guard !Task.isCancelled else { return }
        await sleep(0.13)
        guard !Task.isCancelled else { return }
        await exitOverlay()
    }

    private func runReducedMotion() async {
        // Fade only: no stagger, no wind-up, no scale. The dial appears at the
        // correct time already.
        sweep = 1
        await sleep(0.05)
        guard !Task.isCancelled else { return }
        withAnimation(.easeOut(duration: 0.35)) {
            iconShown = true
            shownLetterCount = Self.wordmark.count
            dialShown = true
        }
        await sleep(0.45)
        guard !Task.isCancelled else { return }
        await exitOverlay()
    }

    private func revealLetters() async {
        for index in Self.wordmark.indices {
            guard !Task.isCancelled else { return }
            withAnimation(.timingCurve(0.23, 1, 0.32, 1, duration: 0.32)) {
                shownLetterCount = index + 1
            }
            await sleep(0.028)
        }
    }

    private func exitOverlay() async {
        isExiting = true
        withAnimation(.timingCurve(0.77, 0, 0.175, 1, duration: 0.28)) {
            overlayOpacity = 0
            if !reduceMotion { overlayScale = 1.06 }
        }
        await sleep(0.30)
        guard !Task.isCancelled else { return }
        onFinished()
    }

    private func skip() {
        guard !isExiting else { return }
        choreography?.cancel()
        isExiting = true
        withAnimation(.easeOut(duration: 0.15)) { overlayOpacity = 0 }
        Task {
            try? await Task.sleep(nanoseconds: 160_000_000)
            onFinished()
        }
    }

    private func sleep(_ seconds: Double) async {
        try? await Task.sleep(nanoseconds: UInt64(seconds * 1_000_000))
    }
}