import SwiftUI

/// Settings sheet for the lock-screen layout: size and position of the digital clock,
/// the analog clock, and the weather panel. Saved automatically on every change.
struct LockScreenSettingsSheet: View {
    let theme: ClockTheme
    @Binding var clockSideRaw: String
    @Binding var digitalOrderRaw: String
    @Binding var digitalSizeRaw: String
    @Binding var analogSizeRaw: String
    @Binding var weatherSizeRaw: String

    @Environment(\.dismiss) private var dismiss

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

                Section {
                    Button("Reset to Defaults") {
                        clockSideRaw = "left"
                        digitalOrderRaw = "aboveAnalog"
                        digitalSizeRaw = "medium"
                        analogSizeRaw = "medium"
                        weatherSizeRaw = "medium"
                    }
                    .foregroundStyle(theme.accentSecondary)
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
}
