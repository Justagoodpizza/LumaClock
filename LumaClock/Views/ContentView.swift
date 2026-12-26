import SwiftUI

struct ContentView: View {
    @StateObject private var weather = WeatherStore()

    @AppStorage("luma.themeID") private var themeID = ClockTheme.aurora.id
    @AppStorage("luma.uses24Hour") private var uses24Hour = false
    @AppStorage("luma.usesFahrenheit") private var usesFahrenheit = true

    @State private var showCitySearch = false
    @Environment(\.scenePhase) private var scenePhase

    private var theme: ClockTheme {
        ClockTheme.theme(for: themeID)
    }

    var body: some View {
        ZStack {
            AnimatedThemeBackground(theme: theme)
                .id(theme.id)
                .transition(.opacity)

            ScrollView(showsIndicators: false) {
                VStack(spacing: 18) {
                    topBar
                    ClockSection(theme: theme, uses24Hour: uses24Hour)
                    WeatherCardView(
                        weather: weather,
                        theme: theme,
                        usesFahrenheit: usesFahrenheit,
                        uses24Hour: uses24Hour,
                        onSearch: { showCitySearch = true },
                        onRetry: {
                            Task { await weather.reload() }
                        }
                    )
                    attribution
                }
                .padding(.horizontal, 20)
                .padding(.top, 6)
                .padding(.bottom, 22)
            }
            .refreshable {
                await weather.reload()
            }
        }
        .animation(.easeInOut(duration: 0.55), value: themeID)
        .safeAreaInset(edge: .bottom, spacing: 0) {
            ThemeDock(selectedID: $themeID)
        }
        .preferredColorScheme(.dark)
        .tint(theme.accent)
        .task {
            weather.start()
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
    }

    // MARK: - Header

    private var topBar: some View {
        HStack {
            HStack(spacing: 8) {
                Image(systemName: "sun.horizon.fill")
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(theme.accent)

                Text("LUMA CLOCK")
                    .font(.system(size: 13, weight: .heavy, design: .rounded))
                    .tracking(2.2)
                    .foregroundStyle(theme.primaryText.opacity(0.92))
            }

            Spacer()

            Menu {
                Toggle(isOn: $uses24Hour) {
                    Label("24-Hour Time", systemImage: "clock")
                }

                Toggle(isOn: $usesFahrenheit) {
                    Label("Use Fahrenheit", systemImage: "thermometer.medium")
                }

                Divider()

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
}
