import Combine
import CoreLocation
import Foundation

/// Thin wrapper around CLLocationManager that reports one location at a time via closures.
final class LocationProvider: NSObject, ObservableObject, CLLocationManagerDelegate {
    @Published private(set) var authorizationStatus: CLAuthorizationStatus = .notDetermined

    var onLocation: ((CLLocation) -> Void)?
    var onFailure: ((String) -> Void)?

    private let manager = CLLocationManager()
    private var hasRequestedLocation = false

    override init() {
        super.init()
        manager.delegate = self
        manager.desiredAccuracy = kCLLocationAccuracyKilometer
        authorizationStatus = manager.authorizationStatus
    }

    func requestLocation() {
        hasRequestedLocation = true
        switch manager.authorizationStatus {
        case .notDetermined:
            manager.requestWhenInUseAuthorization()
        case .authorizedAlways, .authorizedWhenInUse:
            manager.requestLocation()
        case .denied, .restricted:
            onFailure?("Location access is off. Choose a city to see its weather.")
        @unknown default:
            onFailure?("Location isn't available right now. Choose a city instead.")
        }
    }

    func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        updateAuthorization(manager.authorizationStatus)

        guard hasRequestedLocation else { return }

        switch manager.authorizationStatus {
        case .authorizedAlways, .authorizedWhenInUse:
            manager.requestLocation()
        case .denied, .restricted:
            onFailure?("Location access is off. Choose a city to see its weather.")
        default:
            break
        }
    }

    func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        guard let location = locations.last, location.horizontalAccuracy >= 0 else { return }
        onLocation?(location)
    }

    func locationManager(_ manager: CLLocationManager, didFailWithError error: Error) {
        if let clError = error as? CLError, clError.code == .denied {
            onFailure?("Location access is off. Choose a city to see its weather.")
        } else {
            onFailure?("Couldn't determine your location. Choose a city instead.")
        }
    }

    private func updateAuthorization(_ status: CLAuthorizationStatus) {
        if Thread.isMainThread {
            authorizationStatus = status
        } else {
            DispatchQueue.main.async { [weak self] in
                self?.authorizationStatus = status
            }
        }
    }
}
