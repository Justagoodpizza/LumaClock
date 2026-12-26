import Foundation

/// A city or town returned by the Open-Meteo geocoding API.
struct Place: Codable, Equatable, Identifiable, Sendable {
    let id: Int
    let name: String
    let admin1: String?
    let country: String?
    let countryCode: String?
    let latitude: Double
    let longitude: Double

    var subtitle: String {
        var parts: [String] = []
        if let admin1, !admin1.isEmpty, admin1.caseInsensitiveCompare(name) != .orderedSame {
            parts.append(admin1)
        }
        if let country, !country.isEmpty {
            parts.append(country)
        }
        return parts.joined(separator: ", ")
    }
}

enum PlaceStorage {
    static let key = "luma.savedPlace.v1"

    static func load(from defaults: UserDefaults = .standard) -> Place? {
        guard let data = defaults.data(forKey: key) else { return nil }
        return try? JSONDecoder().decode(Place.self, from: data)
    }

    static func save(_ place: Place, to defaults: UserDefaults = .standard) {
        guard let data = try? JSONEncoder().encode(place) else { return }
        defaults.set(data, forKey: key)
    }

    static func clear(from defaults: UserDefaults = .standard) {
        defaults.removeObject(forKey: key)
    }
}

struct GeocodingResponse: Decodable {
    let results: [GeocodingResult]?
}

struct GeocodingResult: Decodable {
    let id: Int
    let name: String
    let latitude: Double
    let longitude: Double
    let country: String?
    let admin1: String?
    let countryCode: String?

    enum CodingKeys: String, CodingKey {
        case id
        case name
        case latitude
        case longitude
        case country
        case admin1
        case countryCode = "country_code"
    }

    func makePlace() -> Place {
        Place(
            id: id,
            name: name,
            admin1: admin1,
            country: country,
            countryCode: countryCode,
            latitude: latitude,
            longitude: longitude
        )
    }
}
