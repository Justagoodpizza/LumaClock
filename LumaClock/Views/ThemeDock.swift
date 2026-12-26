import SwiftUI

/// Persistent bottom dock for switching between the six color themes.
struct ThemeDock: View {
    @Binding var selectedID: String
    /// Slim single-row dock used in landscape, where vertical space is tight.
    var compact: Bool = false

    private var activeTheme: ClockTheme {
        ClockTheme.theme(for: selectedID)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: compact ? 4 : 10) {
            if !compact {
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
            }

            // All six moods stay visible at once and share the available width evenly,
            // from the narrowest iPhone SE up to the largest Pro Max.
            HStack(spacing: 0) {
                ForEach(ClockTheme.all) { item in
                    themeButton(for: item)
                        .frame(maxWidth: .infinity)
                }
            }
            .padding(.vertical, compact ? 1 : 3)
        }
        .padding(.horizontal, compact ? 14 : 20)
        .padding(.top, compact ? 7 : 12)
        .padding(.bottom, compact ? 5 : 8)
        .background(.ultraThinMaterial, ignoresSafeAreaEdges: .bottom)
        .overlay(alignment: .top) {
            Rectangle()
                .fill(activeTheme.cardStroke)
                .frame(height: 1)
        }
    }

    private func themeButton(for item: ClockTheme) -> some View {
        let isSelected = selectedID == item.id
        let swatchSize: CGFloat = compact ? 27 : 36
        let ringSize: CGFloat = compact ? 34 : 44
        let slot: CGFloat = compact ? 36 : 46

        return Button {
            withAnimation(.spring(response: 0.45, dampingFraction: 0.82)) {
                selectedID = item.id
            }
        } label: {
            VStack(spacing: compact ? 3 : 6) {
                ZStack {
                    Circle()
                        .fill(
                            LinearGradient(
                                colors: item.swatch,
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            )
                        )
                        .frame(width: swatchSize, height: swatchSize)

                    if isSelected {
                        Circle()
                            .stroke(activeTheme.primaryText, lineWidth: compact ? 2 : 2.5)
                            .frame(width: ringSize, height: ringSize)

                        Image(systemName: "checkmark")
                            .font(.system(size: compact ? 10 : 12, weight: .heavy))
                            .foregroundStyle(.white)
                            .shadow(color: .black.opacity(0.4), radius: 3, x: 0, y: 1)
                    }
                }
                .frame(width: slot, height: slot)

                Text(item.name)
                    .font(.system(size: compact ? 10 : 11, weight: isSelected ? .bold : .medium, design: .rounded))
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
