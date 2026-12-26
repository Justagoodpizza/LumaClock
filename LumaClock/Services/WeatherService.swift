import Foundation

enum WeatherServiceError: LocalizedError, Equatable {
    case invalidURL
    case badResponse
    case emptyForecast
    case decodingFailed

    var errorDescription: String? {
        switch self {
        case .invalidURL:
            return "The weather request couldn't be created."
        case .badResponse:
            return "The weather service returned an unexpected response."
        case .emptyForecast:
            return "The forecast came back empty."
        case .decodingFailed:
            return "The forecast couldn't be read."
        }
    }
}

/// Fetches current conditions and the next 24 hours from Open-Meteo. No API key required.
struct WeatherService {
    private let session: URLSession
    private let decoder: JSONDecoder

    init(session: URLSession = .shared) {
        self.session = session
        self.decoder = JSONDecoder()
    }

    func fetchWeather(latitude: Double, longitude: Double) async throws -> WeatherSnapshot {
        guard var components = URLComponents(string: "https://api.open-meteo.com/v1/forecast") else {
            throw WeatherServiceError.invalidURL
        }

        components.queryItems = [
            URLQueryItem(name: "latitude", value: String(format: "%.4f", latitude)),
            URLQueryItem(name: "longitude", value: String(format: "%.4f", longitude)),
            URLQueryItem(
                name: "current",
                value: "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,wind_speed_10m"
            ),
            URLQueryItem(name: "hourly", value: "temperature_2m,weather_code,precipitation_probability,is_day"),
            URLQueryItem(name: "daily", value: "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset"),
            URLQueryItem(name: "timezone", value: "auto"),
            URLQueryItem(name: "forecast_days", value: "2"),
            URLQueryItem(name: "timeformat", value: "unixtime"),
            URLQueryItem(name: "temperature_unit", value: "celsius"),
            URLQueryItem(name: "wind_speed_unit", value: "kmh")
        ]

        guard let url = components.url else {
            throw WeatherServiceError.invalidURL
        }

        var request = URLRequest(url: url)
        request.httpMethod = "GET"
        request.timeoutInterval = 15
        request.setValue("application/json", forHTTPHeaderField: "Accept")

        let (data, response) = try await session.data(for: request)

        guard let httpResponse = response as? HTTPURLResponse,
              (200..<300).contains(httpResponse.statusCode) else {
            throw WeatherServiceError.badResponse
        }

        do {
            let decoded = try decoder.decode(OpenMeteoResponse.self, from: data)
            return try decoded.makeSnapshot()
        } catch let error as WeatherServiceError {
            throw error
        } catch {
            throw WeatherServiceError.decodingFailed
        }
    }
}
