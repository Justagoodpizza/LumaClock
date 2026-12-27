import SwiftUI

/// Settings sheet for the lock-screen layout: size and position of the digital clock,
/// the analog clock, and the weather panel. Saved automatically on every change.
///
/// With Developer options on, the three size pickers are replaced by one slider per
/// element, each able to scale past the Small/Medium/Large limits.
struct LockScreenSettingsSheet: View {
    let theme: ClockTheme
    @Binding var clockSideRaw: String
    @Binding var digitalOrderRaw: String
    @Binding var digitalSizeRaw: String
    @Binding var analogSizeRaw: String
    @Binding var weatherSizeRaw: String
    @Binding var developerMode: Bool
    @Binding var developerDigitalScale: Double
    @Binding var developerAnalogScale: Double
    @Binding var developerWeatherScale: Double

    @Environment(\.dismiss) private var dismiss

    private var appVersion: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "1.0"
    }

    private var appBuild: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleVersion") as? String ?? "1"
    }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    Picker("Clock placement", selection: $clockSideRaw) {
                        Text("Left").tag("left")
                        Text("Right").tag("right")
                    }
                    .pickerStyle(.segmented)

                    Picker("Digital clock", selection: $digitalOrderRaw) {
                        Text("Above analog").tag("aboveAnalog")
                        Text("Below analog").tag("belowAnalog")
                    }
                    .pickerStyle(.segmented)
                } header: {
                    Text("Clock placement")
                } footer: {
                    Text("Moves the digital and analog clocks to the left or right side of the layout.")
                }

                if developerMode {
                    Section {
                        developerSlider(title: "Digital clock", scale: $developerDigitalScale)
                        developerSlider(title: "Analog clock", scale: $developerAnalogScale)
                        developerSlider(title: "Weather panel", scale: $developerWeatherScale)
                    } header: {
                        Text("Developer sizes")
                    } footer: {
                        Text("One slider per element. Each scales past the Small, Medium, and Large limits.")
                    }
                } else {
                    Section {
                        Picker("Digital size", selection: $digitalSizeRaw) {
                            Text("Small").tag("small")
                            Text("Medium").tag("medium")
                            Text("Large").tag("large")
                        }
                        .pickerStyle(.segmented)
                    } header: {
                        Text("Digital clock")
                    }

                    Section {
                        Picker("Analog size", selection: $analogSizeRaw) {
                            Text("Small").tag("small")
                            Text("Medium").tag("medium")
                            Text("Large").tag("large")
                        }
                        .pickerStyle(.segmented)
                    } header: {
                        Text("Analog clock")
                    }

                    Section {
                        Picker("Weather size", selection: $weatherSizeRaw) {
                            Text("Compact").tag("small")
                            Text("Comfortable").tag("medium")
                            Text("Large").tag("large")
                        }
                        .pickerStyle(.segmented)
                    } header: {
                        Text("Weather panel")
                    } footer: {
                        Text("Compact hides the four-column detail grid and tightens spacing.")
                    }
                }

                Section {
                    Button("Reset to Defaults") {
                        clockSideRaw = "left"
                        digitalOrderRaw = "aboveAnalog"
                        digitalSizeRaw = "medium"
                        analogSizeRaw = "medium"
                        weatherSizeRaw = "medium"
                        developerMode = false
                        developerDigitalScale = 1.0
                        developerAnalogScale = 1.0
                        developerWeatherScale = 1.0
                    }
                    .foregroundStyle(theme.accentSecondary)
                }

                Section {
                    Toggle("Developer options", isOn: $developerMode)
                } footer: {
                    Text("Replaces the Small, Medium, and Large size pickers with one slider per element, able to scale past those limits.")
                }

                // Build readout, so it is always clear which version is installed.
                Section {
                    Text("LumaClock \(appVersion) (build \(appBuild))")
                        .font(.system(size: 11, weight: .semibold, design: .rounded))
                        .foregroundStyle(Color.white.opacity(0.35))
                        .frame(maxWidth: .infinity, alignment: .center)
                        .padding(.vertical, 4)
                        .listRowBackground(Color.clear)
                }
            }
            .tint(theme.accent)
            .navigationTitle("Lock Screen Layout")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Done") { dismiss() }
                        .font(.system(size: 15, weight: .bold, design: .rounded))
                }
            }
        }
    }

    // MARK: - Developer slider

    @ViewBuilder
    private func developerSlider(title: String, scale: Binding<Double>) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Text(title)
                Spacer()
                Text(String(format: "%.2f×", scale.wrappedValue))
                    .monospacedDigit()
                    .foregroundStyle(theme.secondaryText)
            }

            // Range must match LockScreenLayout.developerScaleRange.
            Slider(value: scale, in: 0.5...2.0, step: 0.01)
        }
        .padding(.vertical, 2)
    }
}
