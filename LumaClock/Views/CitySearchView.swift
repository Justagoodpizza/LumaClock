import SwiftUI

/// Sheet for finding a city by name or switching back to GPS weather.
struct CitySearchView: View {
    let onSelect: (Place) -> Void
    let onUseCurrentLocation: () -> Void

    @Environment(\.dismiss) private var dismiss
    @State private var query = ""
    @State private var results: [Place] = []
    @State private var isSearching = false
    @State private var hasSearched = false
    @State private var errorMessage: String?

    private let background = Color(hex: 0x090D1B)
    private let accent = Color(hex: 0x6EF7C5)

    var body: some View {
        NavigationStack {
            ZStack {
                background.ignoresSafeArea()

                VStack(spacing: 0) {
                    currentLocationButton

                    Rectangle()
                        .fill(Color.white.opacity(0.08))
                        .frame(height: 1)

                    resultsContent
                }
            }
            .navigationTitle("Choose Location")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Done") {
                        dismiss()
                    }
                    .fontWeight(.semibold)
                }
            }
            .toolbarBackground(background, for: .navigationBar)
            .toolbarBackground(.visible, for: .navigationBar)
            .searchable(
                text: $query,
                placement: .navigationBarDrawer(displayMode: .always),
                prompt: "City or town"
            )
            .autocorrectionDisabled()
            .textInputAutocapitalization(.words)
            .task(id: query) {
                await search()
            }
        }
        .preferredColorScheme(.dark)
        .tint(accent)
    }

    // MARK: - Current location

    private var currentLocationButton: some View {
        Button {
            onUseCurrentLocation()
            dismiss()
        } label: {
            HStack(spacing: 12) {
                ZStack {
                    Circle()
                        .fill(accent.opacity(0.16))
                        .frame(width: 40, height: 40)

                    Image(systemName: "location.fill")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundStyle(accent)
                }

                VStack(alignment: .leading, spacing: 2) {
                    Text("Use my current location")
                        .font(.system(size: 16, weight: .semibold, design: .rounded))
                        .foregroundStyle(.white)

                    Text("Uses GPS on this iPhone")
                        .font(.system(size: 12, weight: .medium, design: .rounded))
                        .foregroundStyle(.white.opacity(0.55))
                }

                Spacer(minLength: 8)

                Image(systemName: "chevron.right")
                    .font(.system(size: 12, weight: .bold))
                    .foregroundStyle(.white.opacity(0.4))
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 14)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    // MARK: - Results

    @ViewBuilder
    private var resultsContent: some View {
        if isSearching {
            VStack(spacing: 12) {
                ProgressView()
                    .controlSize(.large)
                    .tint(accent)

                Text("Searching…")
                    .font(.system(size: 15, weight: .semibold, design: .rounded))
                    .foregroundStyle(.white.opacity(0.65))
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        } else if let errorMessage {
            statusView(
                icon: "wifi.exclamationmark",
                title: "Search unavailable",
                message: errorMessage
            )
        } else if results.isEmpty {
            if hasSearched {
                statusView(
                    icon: "magnifyingglass",
                    title: "No matches",
                    message: "Try a different spelling or a nearby larger town."
                )
            } else {
                statusView(
                    icon: "globe",
                    title: "Find any city",
                    message: "Type at least two letters to search for a place."
                )
            }
        } else {
            resultsList
        }
    }

    private var resultsList: some View {
        List {
            ForEach(results) { place in
                Button {
                    onSelect(place)
                    dismiss()
                } label: {
                    HStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .fill(Color.white.opacity(0.08))
                                .frame(width: 38, height: 38)

                            Image(systemName: "mappin")
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundStyle(accent)
                        }

                        VStack(alignment: .leading, spacing: 2) {
                            Text(place.name)
                                .font(.system(size: 16, weight: .semibold, design: .rounded))
                                .foregroundStyle(.white)
                                .lineLimit(1)

                            Text(place.subtitle.isEmpty ? "View forecast" : place.subtitle)
                                .font(.system(size: 12, weight: .medium, design: .rounded))
                                .foregroundStyle(.white.opacity(0.55))
                                .lineLimit(1)
                        }

                        Spacer(minLength: 0)

                        Image(systemName: "arrow.up.right")
                            .font(.system(size: 11, weight: .bold))
                            .foregroundStyle(.white.opacity(0.35))
                    }
                    .padding(.vertical, 6)
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .listRowBackground(Color.white.opacity(0.06))
                .listRowSeparatorTint(Color.white.opacity(0.08))
                .listRowInsets(EdgeInsets(top: 4, leading: 14, bottom: 4, trailing: 14))
            }
        }
        .listStyle(.plain)
        .scrollContentBackground(.hidden)
        .scrollDismissesKeyboard(.immediately)
    }

    private func statusView(icon: String, title: String, message: String) -> some View {
        VStack(spacing: 10) {
            Image(systemName: icon)
                .font(.system(size: 30, weight: .semibold))
                .foregroundStyle(accent.opacity(0.9))

            Text(title)
                .font(.system(size: 18, weight: .bold, design: .rounded))
                .foregroundStyle(.white)

            Text(message)
                .font(.system(size: 14, weight: .medium, design: .rounded))
                .foregroundStyle(.white.opacity(0.58))
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(.horizontal, 36)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    // MARK: - Search

    @MainActor
    private func search() async {
        let trimmed = query.trimmingCharacters(in: .whitespacesAndNewlines)

        guard trimmed.count >= 2 else {
            results = []
            isSearching = false
            hasSearched = false
            errorMessage = nil
            return
        }

        isSearching = true
        hasSearched = false
        errorMessage = nil
        results = []

        do {
            // Debounce while the person is still typing.
            try await Task.sleep(nanoseconds: 350_000_000)
            let places = try await GeocodingService().search(query: trimmed)
            try Task.checkCancellation()

            results = places
            hasSearched = true
            isSearching = false
        } catch is CancellationError {
            return
        } catch let urlError as URLError where urlError.code == .cancelled {
            return
        } catch {
            guard !Task.isCancelled else { return }
            results = []
            hasSearched = true
            isSearching = false
            errorMessage = "Couldn't reach the place search. Check your connection and try again."
        }
    }
}
