import Combine
import CoreLocation
import Foundation

/// Owns the active place, location permission flow, and weather loading state.
@MainActor
final class WeatherStore: ObservableObject {
    @Published private(set) var snapshot: WeatherSnapshot?
    @Published private(set) var isLoading = false
    @Published private(set) var errorMessage: String?
    @Published private(set) var placeName = "Current Location"
    @Published private(set) var placeSubtitle = ""
    @Published private(set) var isUsingCurrentLocation = true

    private let provider: LocationProvider
    private let service: WeatherService
    private var activeCoordinate: Coordinate?
    private var requestID = UUID()
    private var hasStarted = false

    init(provider: LocationProvider = LocationProvider(), service: WeatherService = WeatherService()) {
        self.provider = provider
        self.service = service

        provider.onLocation = { [weak self] location in
            let coordinate = Coordinate(
                latitude: location.coordinate.latitude,
                longitude: location.coordinate.longitude
            )
            Task { @MainActor [weak self] in
                self?.handleLocation(coordinate)
            }
        }

        provider.onFailure = { [weak self] message in
            Task { @MainActor [weak self] in
                self?.handleLocationFailure(message)
            }
        }
    }

    /// Loads the saved city if there is one; otherwise asks for the device location.
    func start() {
        guard !hasStarted else { return }
        hasStarted = true

        if let saved = PlaceStorage.load() {
            activate(place: saved)
        } else {
            useCurrentLocation()
        }
    }

    /// Switches to a searched city and remembers it for next launch.
    func select(_ place: Place) {
        PlaceStorage.save(place)
        activate(place: place)
    }

    /// Switches back to GPS weather and forgets the saved city.
    func useCurrentLocation() {
        PlaceStorage.clear()
        isUsingCurrentLocation = true
        activeCoordinate = nil
        placeName = "Current Location"
        placeSubtitle = ""
        snapshot = nil
        errorMessage = nil
        isLoading = true
        requestID = UUID()
        provider.requestLocation()
    }

    /// Re-fetches the active place. Safe to call from pull-to-refresh or buttons.
    func reload() async {
        if let coordinate = activeCoordinate {
            await loadWeather(for: coordinate)
        } else if isUsingCurrentLocation {
            isLoading = true
            errorMessage = nil
            requestID = UUID()
            provider.requestLocation()
        }
    }

    /// Refreshes data older than ten minutes when the app returns to the foreground.
    func refreshIfStale() {
        guard hasStarted, !isLoading, activeCoordinate != nil else { return }
        if let snapshot {
            if Date().timeIntervalSince(snapshot.fetchedAt) > 600 {
                Task { await reload() }
            }
        } else if errorMessage != nil {
            Task { await reload() }
        }
    }

    private func activate(place: Place) {
        isUsingCurrentLocation = false
        activeCoordinate = Coordinate(latitude: place.latitude, longitude: place.longitude)
        placeName = place.name
        placeSubtitle = place.subtitle
        snapshot = nil
        errorMessage = nil
        isLoading = true
        requestID = UUID()

        guard let coordinate = activeCoordinate else { return }
        Task { await loadWeather(for: coordinate) }
    }

    private func handleLocation(_ coordinate: Coordinate) {
        guard isUsingCurrentLocation else { return }
        activeCoordinate = coordinate
        Task { await loadWeather(for: coordinate) }
    }

    private func handleLocationFailure(_ message: String) {
        guard isUsingCurrentLocation else { return }
        isLoading = false
        errorMessage = message
    }

    private func loadWeather(for coordinate: Coordinate) async {
        let id = UUID()
        requestID = id
        isLoading = true
        errorMessage = nil

        do {
            let result = try await service.fetchWeather(latitude: coordinate.latitude, longitude: coordinate.longitude)
            guard requestID == id else { return }
            snapshot = result
            isLoading = false
        } catch {
            guard requestID == id else { return }
            isLoading = false
            errorMessage = Self.friendlyMessage(for: error)
        }
    }

    private static func friendlyMessage(for error: Error) -> String {
        if let serviceError = error as? WeatherServiceError, let description = serviceError.errorDescription {
            return description
        }
        if let urlError = error as? URLError {
            switch urlError.code {
            case .notConnectedToInternet, .networkConnectionLost, .dataNotAllowed:
                return "You're offline. Reconnect and try again."
            case .timedOut:
                return "The weather service took too long to respond. Try again."
            case .cannotFindHost, .cannotConnectToHost, .dnsLookupFailed:
                return "Couldn't reach the weather service. Try again in a moment."
            default:
                break
            }
        }
        return "Couldn't load the weather right now. Please try again."
    }
}
