import SwiftUI
import UIKit

struct ContentView: View {
    @StateObject private var weather = WeatherStore()

    @AppStorage("luma.themeID") private var themeID = ClockTheme.aurora.id
    @AppStorage("luma.uses24Hour") private var uses24Hour = false
    @AppStorage("luma.usesFahrenheit") private var usesFahrenheit = true
    @AppStorage("luma.usesDarkMode") private var usesDarkMode = false
    @AppStorage("luma.lockScreen.clockSide") private var lockScreenClockSide = "left"
    @AppStorage("luma.lockScreen.digitalOrder") private var lockScreenDigitalOrder = "aboveAnalog"
    @AppStorage("luma.lockScreen.digitalSize") private var lockScreenDigitalSize = "medium"
    @AppStorage("luma.lockScreen.analogSize") private var lockScreenAnalogSize = "medium"
    @AppStorage("luma.lockScreen.weatherSize") private var lockScreenWeatherSize = "medium"
    @AppStorage("luma.lockScreen.developerMode") private var lockScreenDeveloperMode = false
    @AppStorage("luma.lockScreen.developerDigitalScale") private var lockScreenDeveloperDigitalScale = 1.0
    @AppStorage("luma.lockScreen.developerAnalogScale") private var lockScreenDeveloperAnalogScale = 1.0
    @AppStorage("luma.lockScreen.developerWeatherScale") private var lockScreenDeveloperWeatherScale = 1.0

    @State private var showCitySearch = false
    @State private var showLockScreenSettings = false
    @State private var isLockScreen = false
    /// The launch animation plays once per app open; CI demo launches skip it.
    @State private var showLaunchAnimation = true
    @Environment(\.scenePhase) private var scenePhase

    /// The active mood, resolved with the optional dark-mode treatment.
    private var theme: ClockTheme {
        ClockTheme.theme(for: themeID, darkMode: usesDarkMode)
    }

    /// The saved lock-screen layout, with fallbacks for anything not recognized.
    private var lockScreenLayout: LockScreenLayout {
        LockScreenLayout(
            rawClockSide: lockScreenClockSide,
            rawDigitalOrder: lockScreenDigitalOrder,
            rawDigitalSize: lockScreenDigitalSize,
            rawAnalogSize: lockScreenAnalogSize,
            rawWeatherSize: lockScreenWeatherSize,
            developerMode: lockScreenDeveloperMode,
            developerDigitalScale: CGFloat(lockScreenDeveloperDigitalScale),
            developerAnalogScale: CGFloat(lockScreenDeveloperAnalogScale),
            developerWeatherScale: CGFloat(lockScreenDeveloperWeatherScale)
        )
    }

    /// Screenshot aid, passed by CI as `-luma.demoScreen lock|landscape|lockLandscape|dark|lockDark`.
    private var demoScreen: String {
        UserDefaults.standard.string(forKey: "luma.demoScreen") ?? ""
    }

    var body: some View {
        GeometryReader { proxy in
            let landscape = proxy.size.width > proxy.size.height

            ZStack {
                AnimatedThemeBackground(theme: theme)
                    .id(theme.id)
                    .transition(.opacity)
                    .ignoresSafeArea()

                if isLockScreen {
                    LockScreenView(
                        weather: weather,
                        theme: theme,
                        uses24Hour: uses24Hour,
                        usesFahrenheit: usesFahrenheit,
                        layout: lockScreenLayout,
                        onUnlock: { isLockScreen = false },
                        onChooseCity: { showCitySearch = true },
                        onRetry: { Task { await weather.reload() } }
                    )
                    .transition(.opacity)
                } else if landscape {
                    landscapeLayout
                        .safeAreaInset(edge: .bottom, spacing: 0) {
                            ThemeDock(selectedID: $themeID, isDarkMode: $usesDarkMode, compact: true)
                        }
                        .transition(.opacity)
                } else {
                    portraitLayout
                        .safeAreaInset(edge: .bottom, spacing: 0) {
                            ThemeDock(selectedID: $themeID, isDarkMode: $usesDarkMode)
                        }
                        .transition(.opacity)
                }

                if showLaunchAnimation {
                    LaunchAnimationView(theme: theme) {
                        showLaunchAnimation = false
                    }
                    .zIndex(1)
                    .task {
                        // The CI launch-animation capture holds the frozen frame on
                        // purpose; never dismiss it there.
                        guard demoScreen != "launchFreeze" else { return }
                        // Failsafe: the normal run finishes in ~1.4s and cancels this
                        // task when the view leaves; if the choreography ever stalls,
                        // the overlay still dismisses and the UI stays reachable.
                        try? await Task.sleep(nanoseconds: 5_000_000_000)
                        showLaunchAnimation = false
                    }
                }
            }
            .frame(width: proxy.size.width, height: proxy.size.height)
        }
        .animation(.easeInOut(duration: 0.55), value: themeID)
        .animation(.easeInOut(duration: 0.45), value: usesDarkMode)
        .animation(.easeInOut(duration: 0.3), value: isLockScreen)
        .animation(.easeInOut(duration: 0.45), value: lockScreenLayout)
        .preferredColorScheme(.dark)
        .tint(theme.accent)
        .task {
            weather.start()
            applyDemoScreenIfNeeded()
        }
        .onChange(of: scenePhase) { _, newPhase in
            if newPhase == .active {
                weather.refreshIfStale()
            }
        }
        .sheet(isPresented: $showCitySearch) {
            CitySearchView(
                onSelect: { place in
                    weather.select(place)
                },
                onUseCurrentLocation: {
                    weather.useCurrentLocation()
                }
            )
        }
        .sheet(isPresented: $showLockScreenSettings) {
            LockScreenSettingsSheet(
                theme: theme,
                clockSideRaw: $lockScreenClockSide,
                digitalOrderRaw: $lockScreenDigitalOrder,
                digitalSizeRaw: $lockScreenDigitalSize,
                analogSizeRaw: $lockScreenAnalogSize,
                weatherSizeRaw: $lockScreenWeatherSize,
                developerMode: $lockScreenDeveloperMode,
                developerDigitalScale: $lockScreenDeveloperDigitalScale,
                developerAnalogScale: $lockScreenDeveloperAnalogScale,
                developerWeatherScale: $lockScreenDeveloperWeatherScale
            )
        }
    }

    // MARK: - Layouts

    private var portraitLayout: some View {
        ScrollView(showsIndicators: false) {
            VStack(spacing: 18) {
                topBar
                ClockSection(theme: theme, uses24Hour: uses24Hour)
                weatherCard(compact: false)
                attribution
            }
            .padding(.horizontal, 20)
            .padding(.top, 6)
            .padding(.bottom, 22)
            .frame(maxWidth: 780)
            .frame(maxWidth: .infinity, alignment: .center)
        }
        .refreshable {
            await weather.reload()
        }
    }

    /// Landscape dashboard: clock and controls on the left, scrollable weather card on the right.
    private var landscapeLayout: some View {
        HStack(alignment: .top, spacing: 16) {
            VStack(spacing: 8) {
                topBar
                ClockSection(theme: theme, uses24Hour: uses24Hour, compact: true)
                attribution
                Spacer(minLength: 0)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)

            ScrollView(showsIndicators: false) {
                weatherCard(compact: true)
                    .padding(.bottom, 6)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .padding(.horizontal, 18)
        .padding(.top, 6)
        .frame(maxWidth: 1180)
        .frame(maxWidth: .infinity, alignment: .center)
    }

    private func weatherCard(compact: Bool) -> some View {
        WeatherCardView(
            weather: weather,
            theme: theme,
            usesFahrenheit: usesFahrenheit,
            uses24Hour: uses24Hour,
            onSearch: { showCitySearch = true },
            onRetry: { Task { await weather.reload() } },
            compact: compact
        )
    }

    // MARK: - Header

    private var topBar: some View {
        HStack(spacing: 8) {
            HStack(spacing: 7) {
                Image(systemName: "sun.horizon.fill")
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(theme.accent)

                Text("LUMA CLOCK")
                    .font(.system(size: 13, weight: .heavy, design: .rounded))
                    .tracking(2.2)
                    .foregroundStyle(theme.primaryText.opacity(0.92))
                    .lineLimit(1)
                    .minimumScaleFactor(0.8)
            }

            Spacer(minLength: 4)

            Button {
                isLockScreen = true
            } label: {
                HStack(spacing: 5) {
                    Image(systemName: "lock.fill")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundStyle(theme.accent)

                    Text("Lock Screen")
                        .font(.system(size: 12.5, weight: .bold, design: .rounded))
                        .foregroundStyle(theme.primaryText)
                        .lineLimit(1)
                }
                .padding(.horizontal, 11)
                .frame(height: 40)
                .background(Capsule().fill(theme.cardFill))
                .overlay(Capsule().stroke(theme.cardStroke, lineWidth: 1))
                .contentShape(Capsule())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Lock Screen")
            .accessibilityIdentifier("lock-screen-button")
            .accessibilityHint("Shows the lock-screen style clock and weather layout")

            Menu {
                Toggle(isOn: $uses24Hour) {
                    Label("24-Hour Time", systemImage: "clock")
                }

                Toggle(isOn: $usesFahrenheit) {
                    Label("Use Fahrenheit", systemImage: "thermometer.medium")
                }

                Toggle(isOn: $usesDarkMode) {
                    Label("Dark Mode", systemImage: "moon.fill")
                }

                Divider()

                Button {
                    showLockScreenSettings = true
                } label: {
                    Label("Lock Screen Layout…", systemImage: "rectangle.split.2x1")
                }

                Button {
                    Task { await weather.reload() }
                } label: {
                    Label("Refresh Weather", systemImage: "arrow.clockwise")
                }
            } label: {
                Image(systemName: "slider.horizontal.3")
                    .font(.system(size: 15, weight: .bold))
                    .foregroundStyle(theme.primaryText)
                    .frame(width: 40, height: 40)
                    .background(Circle().fill(theme.cardFill))
                    .overlay(Circle().stroke(theme.cardStroke, lineWidth: 1))
            }
            .accessibilityLabel("Display settings")
        }
    }

    private var attribution: some View {
        HStack(spacing: 5) {
            Image(systemName: "cloud.sun.fill")
                .font(.system(size: 11))

            Text("Weather data by")

            Link("Open-Meteo.com", destination: URL(string: "https://open-meteo.com/")!)
                .foregroundStyle(theme.accent)
        }
        .font(.system(size: 11, weight: .medium, design: .rounded))
        .foregroundStyle(theme.secondaryText.opacity(0.82))
        .padding(.top, 2)
    }

    // MARK: - Demo / screenshot helpers

    private func applyDemoScreenIfNeeded() {
        // CI screenshot launches request a demo screen; never cover them with the launch animation.
        guard !demoScreen.isEmpty else { return }
        // The launch-animation capture keeps the animation playing on purpose.
        guard demoScreen != "launchFreeze" else { return }
        showLaunchAnimation = false

        switch demoScreen {
        case "lock":
            isLockScreen = true
        case "landscape":
            Task { await DemoOrientation.rotateToLandscape() }
        case "lockLandscape":
            isLockScreen = true
            Task { await DemoOrientation.rotateToLandscape() }
        case "dark":
            usesDarkMode = true
        case "lockDark":
            usesDarkMode = true
            isLockScreen = true
        default:
            break
        }
    }
}

/// Lets the CI simulator screenshot step request landscape, since `simctl` cannot rotate the device.
@MainActor
private enum DemoOrientation {
    static func rotateToLandscape() async {
        try? await Task.sleep(nanoseconds: 700_000_000)

        guard let scene = UIApplication.shared.connectedScenes
            .compactMap({ $0 as? UIWindowScene })
            .first(where: { $0.activationState == .foregroundActive })
        else { return }

        let root = scene.windows.first(where: { $0.isKeyWindow })?.rootViewController
            ?? scene.windows.first?.rootViewController
        root?.setNeedsUpdateOfSupportedInterfaceOrientations()
        scene.requestGeometryUpdate(.iOS(interfaceOrientations: .landscapeLeft)) { error in
            print("LumaClock demo landscape request failed: \(error.localizedDescription)")
        }
    }
}
