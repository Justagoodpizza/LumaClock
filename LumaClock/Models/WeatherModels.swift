import Foundation

struct Coordinate: Equatable, Sendable {
    let latitude: Double
    let longitude: Double
}

struct HourlyForecast: Identifiable, Equatable, Sendable {
    let time: Date
    let temperatureC: Double
    let weatherCode: Int
    let precipitationChance: Int
    let isDay: Bool

    var id: Date { time }
}

struct WeatherSnapshot: Equatable, Sendable {
    let temperatureC: Double
    let apparentC: Double
    let humidity: Int
    let windKph: Double
    let weatherCode: Int
    let isDay: Bool
    let highC: Double
    let lowC: Double
    let sunrise: Date
    let sunset: Date
    let hourly: [HourlyForecast]
    let timeZone: TimeZone
    let fetchedAt: Date
}

struct WeatherCondition: Equatable {
    let description: String
    let symbolName: String
}

/// WMO weather interpretation codes used by Open-Meteo.
enum WeatherCodeMapper {
    static func condition(for code: Int, isDay: Bool) -> WeatherCondition {
        switch code {
        case 0:
            return WeatherCondition(description: "Clear sky", symbolName: isDay ? "sun.max.fill" : "moon.stars.fill")
        case 1:
            return WeatherCondition(description: "Mainly clear", symbolName: isDay ? "sun.max.fill" : "moon.fill")
        case 2:
            return WeatherCondition(description: "Partly cloudy", symbolName: isDay ? "cloud.sun.fill" : "cloud.moon.fill")
        case 3:
            return WeatherCondition(description: "Overcast", symbolName: "cloud.fill")
        case 45:
            return WeatherCondition(description: "Fog", symbolName: "cloud.fog.fill")
        case 48:
            return WeatherCondition(description: "Freezing fog", symbolName: "cloud.fog.fill")
        case 51:
            return WeatherCondition(description: "Light drizzle", symbolName: "cloud.drizzle.fill")
        case 53:
            return WeatherCondition(description: "Drizzle", symbolName: "cloud.drizzle.fill")
        case 55:
            return WeatherCondition(description: "Heavy drizzle", symbolName: "cloud.drizzle.fill")
        case 56, 57:
            return WeatherCondition(description: "Freezing drizzle", symbolName: "cloud.sleet.fill")
        case 61:
            return WeatherCondition(description: "Light rain", symbolName: "cloud.rain.fill")
        case 63:
            return WeatherCondition(description: "Rain", symbolName: "cloud.rain.fill")
        case 65:
            return WeatherCondition(description: "Heavy rain", symbolName: "cloud.heavyrain.fill")
        case 66, 67:
            return WeatherCondition(description: "Freezing rain", symbolName: "cloud.sleet.fill")
        case 71:
            return WeatherCondition(description: "Light snow", symbolName: "cloud.snow.fill")
        case 73:
            return WeatherCondition(description: "Snow", symbolName: "cloud.snow.fill")
        case 75:
            return WeatherCondition(description: "Heavy snow", symbolName: "cloud.snow.fill")
        case 77:
            return WeatherCondition(description: "Snow grains", symbolName: "cloud.snow.fill")
        case 80:
            return WeatherCondition(description: "Light showers", symbolName: "cloud.rain.fill")
        case 81:
            return WeatherCondition(description: "Rain showers", symbolName: "cloud.heavyrain.fill")
        case 82:
            return WeatherCondition(description: "Violent showers", symbolName: "cloud.heavyrain.fill")
        case 85:
            return WeatherCondition(description: "Light snow showers", symbolName: "cloud.snow.fill")
        case 86:
            return WeatherCondition(description: "Heavy snow showers", symbolName: "cloud.snow.fill")
        case 95:
            return WeatherCondition(description: "Thunderstorm", symbolName: "cloud.bolt.rain.fill")
        case 96, 99:
            return WeatherCondition(description: "Thunderstorm with hail", symbolName: "cloud.bolt.rain.fill")
        default:
            return WeatherCondition(description: "Unsettled weather", symbolName: "cloud.fill")
        }
    }
}

enum WeatherUnits {
    private static let kmhToMph = 0.621371

    static func temperature(_ celsius: Double, usesFahrenheit: Bool) -> String {
        let value = usesFahrenheit ? (celsius * 9.0 / 5.0) + 32.0 : celsius
        return "\(Int(value.rounded()))°"
    }

    static func wind(_ kph: Double, usesFahrenheit: Bool) -> String {
        let value = usesFahrenheit ? kph * kmhToMph : kph
        return "\(Int(value.rounded())) \(usesFahrenheit ? "mph" : "km/h")"
    }
}

/// Raw Open-Meteo forecast response. Internal so the decoding and mapping can be unit tested.
struct OpenMeteoResponse: Decodable {
    let timezone: String?
    let current: Current
    let hourly: Hourly
    let daily: Daily

    struct Current: Decodable {
        let time: Int
        let temperature2m: Double
        let relativeHumidity2m: Double
        let apparentTemperature: Double
        let isDay: Int
        let precipitation: Double
        let weatherCode: Int
        let windSpeed10m: Double

        enum CodingKeys: String, CodingKey {
            case time
            case temperature2m = "temperature_2m"
            case relativeHumidity2m = "relative_humidity_2m"
            case apparentTemperature = "apparent_temperature"
            case isDay = "is_day"
            case precipitation
            case weatherCode = "weather_code"
            case windSpeed10m = "wind_speed_10m"
        }
    }

    struct Hourly: Decodable {
        let time: [Int]
        let temperature2m: [Double]
        let weatherCode: [Int]
        let precipitationProbability: [Int?]
        let isDay: [Int]

        enum CodingKeys: String, CodingKey {
            case time
            case temperature2m = "temperature_2m"
            case weatherCode = "weather_code"
            case precipitationProbability = "precipitation_probability"
            case isDay = "is_day"
        }
    }

    struct Daily: Decodable {
        let time: [Int]
        let weatherCode: [Int]
        let temperature2mMax: [Double]
        let temperature2mMin: [Double]
        let sunrise: [Int]
        let sunset: [Int]

        enum CodingKeys: String, CodingKey {
            case time
            case weatherCode = "weather_code"
            case temperature2mMax = "temperature_2m_max"
            case temperature2mMin = "temperature_2m_min"
            case sunrise
            case sunset
        }
    }

    func makeSnapshot(now: Date = Date()) throws -> WeatherSnapshot {
        guard let high = daily.temperature2mMax.first,
              let low = daily.temperature2mMin.first,
              let sunriseEpoch = daily.sunrise.first,
              let sunsetEpoch = daily.sunset.first else {
            throw WeatherServiceError.emptyForecast
        }

        let count = min(hourly.time.count, hourly.temperature2m.count, hourly.weatherCode.count, hourly.isDay.count)
        guard count > 0 else {
            throw WeatherServiceError.emptyForecast
        }

        // Start the hourly strip at the top of the current hour in the forecast location.
        let hourStart = Int(floor(Double(current.time) / 3600.0)) * 3600
        var startIndex = count - 1
        for index in 0..<count where hourly.time[index] >= hourStart {
            startIndex = index
            break
        }

        var hours: [HourlyForecast] = []
        let endIndex = min(count, startIndex + 24)
        if startIndex < endIndex {
            for index in startIndex..<endIndex {
                let chance: Int
                if index < hourly.precipitationProbability.count {
                    chance = hourly.precipitationProbability[index] ?? 0
                } else {
                    chance = 0
                }
                hours.append(
                    HourlyForecast(
                        time: Date(timeIntervalSince1970: TimeInterval(hourly.time[index])),
                        temperatureC: hourly.temperature2m[index],
                        weatherCode: hourly.weatherCode[index],
                        precipitationChance: chance,
                        isDay: hourly.isDay[index] != 0
                    )
                )
            }
        }

        let zone = timezone.flatMap { TimeZone(identifier: $0) } ?? .current

        return WeatherSnapshot(
            temperatureC: current.temperature2m,
            apparentC: current.apparentTemperature,
            humidity: Int(current.relativeHumidity2m.rounded()),
            windKph: current.windSpeed10m,
            weatherCode: current.weatherCode,
            isDay: current.isDay != 0,
            highC: high,
            lowC: low,
            sunrise: Date(timeIntervalSince1970: TimeInterval(sunriseEpoch)),
            sunset: Date(timeIntervalSince1970: TimeInterval(sunsetEpoch)),
            hourly: hours,
            timeZone: zone,
            fetchedAt: now
        )
    }
}
