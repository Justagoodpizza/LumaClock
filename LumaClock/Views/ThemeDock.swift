import SwiftUI

/// Persistent bottom dock for switching between the six color themes.
struct ThemeDock: View {
    @Binding var selectedID: String

    private var activeTheme: ClockTheme {
        ClockTheme.theme(for: selectedID)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                Text("CHOOSE A MOOD")
                    .font(.system(size: 11, weight: .heavy, design: .rounded))
                    .tracking(1.7)
                    .foregroundStyle(activeTheme.secondaryText)

                Spacer(minLength: 8)

                Text(activeTheme.tagline)
                    .font(.system(size: 12, weight: .bold, design: .rounded))
                    .foregroundStyle(activeTheme.accent)
                    .lineLimit(1)
            }

            // All six moods stay visible at once and share the available width evenly,
            // from the narrowest iPhone SE up to the largest Pro Max.
            HStack(spacing: 0) {
                ForEach(ClockTheme.all) { item in
                    themeButton(for: item)
                        .frame(maxWidth: .infinity)
                }
            }
            .padding(.vertical, 3)
        }
        .padding(.horizontal, 20)
        .padding(.top, 12)
        .padding(.bottom, 8)
        .background(.ultraThinMaterial, ignoresSafeAreaEdges: .bottom)
        .overlay(alignment: .top) {
            Rectangle()
                .fill(activeTheme.cardStroke)
                .frame(height: 1)
        }
    }

    private func themeButton(for item: ClockTheme) -> some View {
        let isSelected = selectedID == item.id

        return Button {
            withAnimation(.spring(response: 0.45, dampingFraction: 0.82)) {
                selectedID = item.id
            }
        } label: {
            VStack(spacing: 6) {
                ZStack {
                    Circle()
                        .fill(
                            LinearGradient(
                                colors: item.swatch,
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            )
                        )
                        .frame(width: 36, height: 36)

                    if isSelected {
                        Circle()
                            .stroke(activeTheme.primaryText, lineWidth: 2.5)
                            .frame(width: 44, height: 44)

                        Image(systemName: "checkmark")
                            .font(.system(size: 12, weight: .heavy))
                            .foregroundStyle(.white)
                            .shadow(color: .black.opacity(0.4), radius: 3, x: 0, y: 1)
                    }
                }
                .frame(width: 46, height: 46)

                Text(item.name)
                    .font(.system(size: 11, weight: isSelected ? .bold : .medium, design: .rounded))
                    .foregroundStyle(isSelected ? activeTheme.primaryText : activeTheme.secondaryText)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
                    .frame(maxWidth: .infinity)
            }
            .frame(maxWidth: .infinity)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("\(item.name) theme, \(item.tagline)")
        .accessibilityValue(isSelected ? "Selected" : "Not selected")
    }
}
