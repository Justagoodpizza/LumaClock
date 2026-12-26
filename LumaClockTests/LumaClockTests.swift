import CoreGraphics
import SwiftUI
import UIKit
import XCTest
@testable import LumaClock

final class ClockFormatterTests: XCTestCase {
    private let gmt = TimeZone(secondsFromGMT: 0)!

    private func fixedDate() -> Date {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = gmt
        let components = DateComponents(year: 2026, month: 12, day: 25, hour: 14, minute: 5, second: 9)
        return calendar.date(from: components)!
    }

    func test24HourFormatting() {
        let date = fixedDate()
        XCTAssertEqual(ClockFormatter.timeString(for: date, use24Hour: true, timeZone: gmt), "14:05")
        XCTAssertEqual(ClockFormatter.secondsString(for: date, timeZone: gmt), "09")
        XCTAssertEqual(ClockFormatter.clockTime(date, timeZone: gmt, use24Hour: true), "14:05")
        XCTAssertEqual(ClockFormatter.hourLabel(for: date, timeZone: gmt, use24Hour: true), "14:05")
    }

    func test12HourFormatting() {
        let date = fixedDate()
        XCTAssertEqual(ClockFormatter.timeString(for: date, use24Hour: false, timeZone: gmt), "2:05")
        XCTAssertEqual(ClockFormatter.periodString(for: date, timeZone: gmt), "PM")
        XCTAssertEqual(ClockFormatter.clockTime(date, timeZone: gmt, use24Hour: false), "2:05 PM")
        XCTAssertEqual(ClockFormatter.hourLabel(for: date, timeZone: gmt, use24Hour: false), "2pm")
    }

    func testDateString() {
        let date = fixedDate()
        let result = ClockFormatter.dateString(
            for: date,
            timeZone: gmt,
            locale: Locale(identifier: "en_US_POSIX")
        )
        XCTAssertEqual(result, "Friday, December 25")
    }
}

final class ClockHandAnglesTests: XCTestCase {
    private let gmt = TimeZone(secondsFromGMT: 0)!

    private func date(hour: Int, minute: Int, second: Int, nanosecond: Int = 0) -> Date {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = gmt
        return calendar.date(
            from: DateComponents(
                year: 2026,
                month: 12,
                day: 25,
                hour: hour,
                minute: minute,
                second: second,
                nanosecond: nanosecond
            )
        )!
    }

    func testThreeOClock() {
        let angles = ClockHandAngles(date: date(hour: 3, minute: 0, second: 0), timeZone: gmt)
        XCTAssertEqual(angles.hour, 90, accuracy: 0.0001)
        XCTAssertEqual(angles.minute, 0, accuracy: 0.0001)
        XCTAssertEqual(angles.second, 0, accuracy: 0.0001)
    }

    func testHandsSweepWithSmallerUnits() {
        // 6:30:15 means the hour hand has moved half a minute past 6:30 (6.50417 * 30 = 195.125 degrees)
        // and the minute hand is halfway past 30.
        let angles = ClockHandAngles(date: date(hour: 6, minute: 30, second: 15), timeZone: gmt)
        XCTAssertEqual(angles.hour, 195.125, accuracy: 0.0001)
        XCTAssertEqual(angles.minute, 181.5, accuracy: 0.0001)
        XCTAssertEqual(angles.second, 90, accuracy: 0.0001)
    }

    func testMidnightAndLateEveningWrapAroundTwelve() {
        let midnight = ClockHandAngles(date: date(hour: 0, minute: 0, second: 0), timeZone: gmt)
        XCTAssertEqual(midnight.hour, 0, accuracy: 0.0001)
        XCTAssertEqual(midnight.minute, 0, accuracy: 0.0001)
        XCTAssertEqual(midnight.second, 0, accuracy: 0.0001)

        let evening = ClockHandAngles(date: date(hour: 23, minute: 59, second: 59), timeZone: gmt)
        XCTAssertEqual(evening.hour, 359.9917, accuracy: 0.001)
        XCTAssertEqual(evening.minute, 359.9, accuracy: 0.001)
        XCTAssertEqual(evening.second, 354, accuracy: 0.001)
    }

    func testUsesRequestedTimeZone() {
        // 14:05:09 UTC is 09:05:09 in New York (EST, UTC-5) in December.
        let instant = date(hour: 14, minute: 5, second: 9)
        let newYork = TimeZone(identifier: "America/New_York")!
        let angles = ClockHandAngles(date: instant, timeZone: newYork)
        let minutes = 5 + 9.0 / 60.0

        XCTAssertEqual(angles.hour, (9 + minutes / 60) * 30, accuracy: 0.0001)
        XCTAssertEqual(angles.minute, minutes * 6, accuracy: 0.0001)
        XCTAssertEqual(angles.second, 54, accuracy: 0.0001)
    }

    func testSubsecondSweep() {
        let angles = ClockHandAngles(date: date(hour: 10, minute: 0, second: 0, nanosecond: 500_000_000), timeZone: gmt)
        XCTAssertEqual(angles.second, 3, accuracy: 0.0001)
        XCTAssertEqual(angles.minute, 0.05, accuracy: 0.0001)
        XCTAssertEqual(angles.hour, 300.00417, accuracy: 0.001)
    }

    func testDialGeometryMapsDegreesClockwiseFromTwelve() {
        let center = CGPoint(x: 10, y: 20)

        let top = ClockDialGeometry.point(center: center, radius: 100, degrees: 0)
        XCTAssertEqual(top.x, 10, accuracy: 0.0001)
        XCTAssertEqual(top.y, -80, accuracy: 0.0001)

        let right = ClockDialGeometry.point(center: center, radius: 100, degrees: 90)
        XCTAssertEqual(right.x, 110, accuracy: 0.0001)
        XCTAssertEqual(right.y, 20, accuracy: 0.0001)

        let bottom = ClockDialGeometry.point(center: center, radius: 100, degrees: 180)
        XCTAssertEqual(bottom.x, 10, accuracy: 0.0001)
        XCTAssertEqual(bottom.y, 120, accuracy: 0.0001)

        let left = ClockDialGeometry.point(center: center, radius: 100, degrees: 270)
        XCTAssertEqual(left.x, -90, accuracy: 0.0001)
        XCTAssertEqual(left.y, 20, accuracy: 0.0001)
    }

    func testHandAnglesPointWhereTheClockSays() {
        // 3:00:00 - the hour hand points due right (3 o'clock).
        let three = ClockHandAngles(date: date(hour: 3, minute: 0, second: 0), timeZone: gmt)
        let hourTip = ClockDialGeometry.point(center: .zero, radius: 100, degrees: three.hour)
        XCTAssertEqual(hourTip.x, 100, accuracy: 0.0001)
        XCTAssertEqual(hourTip.y, 0, accuracy: 0.0001)

        // 6:30:15 - the hour hand points below-left (between 6 and 7), the minute
        // hand points just past 6, and the second hand points due right (3 o'clock).
        let halfPast = ClockHandAngles(date: date(hour: 6, minute: 30, second: 15), timeZone: gmt)
        let halfHour = ClockDialGeometry.point(center: .zero, radius: 100, degrees: halfPast.hour)
        XCTAssertEqual(halfHour.x, -26.09, accuracy: 0.05)
        XCTAssertEqual(halfHour.y, 96.54, accuracy: 0.05)
        let minute = ClockDialGeometry.point(center: .zero, radius: 100, degrees: halfPast.minute)
        XCTAssertEqual(minute.x, -2.62, accuracy: 0.05)
        XCTAssertEqual(minute.y, 99.97, accuracy: 0.05)
        let second = ClockDialGeometry.point(center: .zero, radius: 100, degrees: halfPast.second)
        XCTAssertEqual(second.x, 100, accuracy: 0.0001)
        XCTAssertEqual(second.y, 0, accuracy: 0.0001)
    }
}

final class AppConfigurationTests: XCTestCase {
    func testInfoPlistAllowsPortraitAndLandscape() throws {
        let info = Bundle.main.infoDictionary ?? [:]
        let orientations = try XCTUnwrap(info["UISupportedInterfaceOrientations"] as? [String])
        XCTAssertTrue(orientations.contains("UIInterfaceOrientationPortrait"))
        XCTAssertTrue(orientations.contains("UIInterfaceOrientationLandscapeLeft"))
        XCTAssertTrue(orientations.contains("UIInterfaceOrientationLandscapeRight"))
    }
}

final class ClockThemeTests: XCTestCase {
    func testThemeCatalogIsCompleteAndUnique() {
        XCTAssertEqual(ClockTheme.all.count, 6)
        XCTAssertEqual(Set(ClockTheme.all.map(\.id)).count, 6)
        XCTAssertEqual(ClockTheme.all.map(\.name), ["Aurora", "Sunset", "Midnight", "Tidal", "Blossom", "Ember"])
    }

    func testThemeLookupAndFallback() {
        XCTAssertEqual(ClockTheme.theme(for: "sunset").name, "Sunset")
        XCTAssertEqual(ClockTheme.theme(for: "not-a-real-theme").id, ClockTheme.aurora.id)
        let fallbackDark = ClockTheme.theme(for: "not-a-real-theme", darkMode: true)
        XCTAssertEqual(fallbackDark.id, ClockTheme.aurora.id)
        XCTAssertTrue(fallbackDark.isDark)
    }

    func testDarkModeKeepsEachThemeAndDeepensTheBackdrop() {
        XCTAssertEqual(ClockTheme.all.count, 6)
        for base in ClockTheme.all {
            XCTAssertFalse(base.isDark)
            let dark = ClockTheme.theme(for: base.id, darkMode: true)

            XCTAssertTrue(dark.isDark)
            XCTAssertEqual(dark.id, base.id)
            XCTAssertEqual(dark.name, base.name)
            XCTAssertEqual(dark.tagline, base.tagline)
            XCTAssertEqual(dark.background.count, base.background.count)
            XCTAssertEqual(dark.orbs.count, base.orbs.count)
            XCTAssertEqual(dark.swatch.count, base.swatch.count)

            for (baseColor, darkColor) in zip(base.background, dark.background) {
                XCTAssertLessThan(luminance(of: darkColor), luminance(of: baseColor))
            }

            // Accents stay identical so each mood keeps its identity in dark mode.
            XCTAssertEqual(components(of: dark.accent), components(of: base.accent))
            XCTAssertEqual(components(of: dark.accentSecondary), components(of: base.accentSecondary))

            // Darkening a dark theme again is a no-op.
            XCTAssertEqual(dark.darkVariant.id, dark.id)
            XCTAssertTrue(dark.darkVariant.isDark)
        }
    }

    private func components(of color: Color) -> [CGFloat] {
        var red: CGFloat = 0
        var green: CGFloat = 0
        var blue: CGFloat = 0
        var alpha: CGFloat = 0
        UIColor(color).getRed(&red, green: &green, blue: &blue, alpha: &alpha)
        return [red, green, blue, alpha]
    }

    private func luminance(of color: Color) -> CGFloat {
        let parts = components(of: color)
        return 0.2126 * parts[0] + 0.7152 * parts[1] + 0.0722 * parts[2]
    }
}

final class WeatherDecodingTests: XCTestCase {
    private let sampleJSON = """
    {
      "latitude": 40.71,
      "longitude": -74.0,
      "timezone": "America/New_York",
      "current": {
        "time": 1798211700,
        "interval": 900,
        "temperature_2m": 4.2,
        "relative_humidity_2m": 71,
        "apparent_temperature": 1.1,
        "is_day": 1,
        "precipitation": 0.0,
        "weather_code": 2,
        "wind_speed_10m": 14.5
      },
      "hourly": {
        "time": [1798207200, 1798210800, 1798214400, 1798218000, 1798221600],
        "temperature_2m": [3.0, 4.2, 5.4, 6.0, 5.1],
        "weather_code": [1, 2, 3, 61, 61],
        "precipitation_probability": [5, 10, null, 55, 70],
        "is_day": [1, 1, 1, 0, 0]
      },
      "daily": {
        "time": [1798176000, 1798262400],
        "weather_code": [2, 61],
        "temperature_2m_max": [7.0, 8.5],
        "temperature_2m_min": [-1.0, 2.0],
        "sunrise": [1798199880, 1798286340],
        "sunset": [1798235760, 1798286220]
      }
    }
    """

    func testSnapshotMapping() throws {
        let response = try JSONDecoder().decode(OpenMeteoResponse.self, from: Data(sampleJSON.utf8))
        let now = Date(timeIntervalSince1970: 1798212000)
        let snapshot = try response.makeSnapshot(now: now)

        XCTAssertEqual(snapshot.temperatureC, 4.2, accuracy: 0.001)
        XCTAssertEqual(snapshot.apparentC, 1.1, accuracy: 0.001)
        XCTAssertEqual(snapshot.humidity, 71)
        XCTAssertEqual(snapshot.windKph, 14.5, accuracy: 0.001)
        XCTAssertEqual(snapshot.highC, 7.0, accuracy: 0.001)
        XCTAssertEqual(snapshot.lowC, -1.0, accuracy: 0.001)
        XCTAssertTrue(snapshot.isDay)
        XCTAssertEqual(snapshot.weatherCode, 2)
        XCTAssertEqual(snapshot.timeZone.identifier, "America/New_York")
        XCTAssertEqual(snapshot.fetchedAt, now)
        XCTAssertEqual(snapshot.sunrise, Date(timeIntervalSince1970: 1798199880))
        XCTAssertEqual(snapshot.sunset, Date(timeIntervalSince1970: 1798235760))
    }

    func testHourlySliceStartsAtCurrentHourAndHandlesNullPrecipitation() throws {
        let response = try JSONDecoder().decode(OpenMeteoResponse.self, from: Data(sampleJSON.utf8))
        let snapshot = try response.makeSnapshot(now: Date(timeIntervalSince1970: 1798212000))

        // The current hour is 1798210800, so the earlier 1798207200 entry is dropped.
        XCTAssertEqual(snapshot.hourly.count, 4)
        XCTAssertEqual(snapshot.hourly[0].time, Date(timeIntervalSince1970: 1798210800))
        XCTAssertEqual(snapshot.hourly[0].temperatureC, 4.2, accuracy: 0.001)
        XCTAssertEqual(snapshot.hourly.map(\.precipitationChance), [10, 0, 55, 70])
        XCTAssertEqual(snapshot.hourly.map(\.isDay), [true, true, false, false])
        XCTAssertEqual(snapshot.hourly[2].weatherCode, 61)
    }

    func testEmptyForecastThrows() {
        let emptyJSON = """
        {
          "timezone": "UTC",
          "current": {
            "time": 1798211700, "temperature_2m": 4.2, "relative_humidity_2m": 71,
            "apparent_temperature": 1.1, "is_day": 1, "precipitation": 0.0,
            "weather_code": 2, "wind_speed_10m": 14.5
          },
          "hourly": { "time": [], "temperature_2m": [], "weather_code": [], "precipitation_probability": [], "is_day": [] },
          "daily": { "time": [], "weather_code": [], "temperature_2m_max": [], "temperature_2m_min": [], "sunrise": [], "sunset": [] }
        }
        """

        let response = try? JSONDecoder().decode(OpenMeteoResponse.self, from: Data(emptyJSON.utf8))
        XCTAssertNotNil(response)
        XCTAssertThrowsError(try response?.makeSnapshot())
    }
}

final class WeatherPresentationTests: XCTestCase {
    func testWeatherCodeMapping() {
        XCTAssertEqual(WeatherCodeMapper.condition(for: 0, isDay: true).symbolName, "sun.max.fill")
        XCTAssertEqual(WeatherCodeMapper.condition(for: 0, isDay: false).symbolName, "moon.stars.fill")
        XCTAssertEqual(WeatherCodeMapper.condition(for: 2, isDay: true).description, "Partly cloudy")
        XCTAssertEqual(WeatherCodeMapper.condition(for: 2, isDay: true).symbolName, "cloud.sun.fill")
        XCTAssertEqual(WeatherCodeMapper.condition(for: 2, isDay: false).symbolName, "cloud.moon.fill")
        XCTAssertEqual(WeatherCodeMapper.condition(for: 65, isDay: true).description, "Heavy rain")
        XCTAssertEqual(WeatherCodeMapper.condition(for: 95, isDay: true).symbolName, "cloud.bolt.rain.fill")
        XCTAssertEqual(WeatherCodeMapper.condition(for: -1, isDay: true).description, "Unsettled weather")
    }

    func testUnitConversion() {
        XCTAssertEqual(WeatherUnits.temperature(0, usesFahrenheit: true), "32°")
        XCTAssertEqual(WeatherUnits.temperature(100, usesFahrenheit: true), "212°")
        XCTAssertEqual(WeatherUnits.temperature(20, usesFahrenheit: false), "20°")
        XCTAssertEqual(WeatherUnits.temperature(-40, usesFahrenheit: true), "-40°")

        XCTAssertEqual(WeatherUnits.wind(100, usesFahrenheit: true), "62 mph")
        XCTAssertEqual(WeatherUnits.wind(100, usesFahrenheit: false), "100 km/h")
        XCTAssertEqual(WeatherUnits.wind(10, usesFahrenheit: false), "10 km/h")
    }
}

final class LockScreenLayoutTests: XCTestCase {
    func testDefaultLayoutMatchesClassicTwoPanelLayout() {
        let layout = LockScreenLayout(
            rawClockSide: "left",
            rawDigitalOrder: "aboveAnalog",
            rawDigitalSize: "medium",
            rawAnalogSize: "medium",
            rawWeatherSize: "medium"
        )

        XCTAssertEqual(layout.clockSide, .left)
        XCTAssertEqual(layout.digitalOrder, .aboveAnalog)
        XCTAssertEqual(layout.digitalSize, .medium)
        XCTAssertEqual(layout.analogSize, .medium)
        XCTAssertEqual(layout.weatherSize, .medium)
        XCTAssertEqual(layout.digitalTimeScale, 1.0)
        XCTAssertEqual(layout.analogScale, 1.0)
        XCTAssertEqual(layout.weatherFontScale, 1.0)
        XCTAssertEqual(layout.weatherSpacingScale, 1.0)
        XCTAssertTrue(layout.weatherShowsFourColumns)
    }

    func testUnknownValuesFallBackToDefaults() {
        let layout = LockScreenLayout(
            rawClockSide: "bogus",
            rawDigitalOrder: "bogus",
            rawDigitalSize: "bogus",
            rawAnalogSize: "bogus",
            rawWeatherSize: "bogus"
        )

        XCTAssertEqual(layout.clockSide, .left)
        XCTAssertEqual(layout.digitalOrder, .aboveAnalog)
        XCTAssertEqual(layout.digitalSize, .medium)
        XCTAssertEqual(layout.analogSize, .medium)
        XCTAssertEqual(layout.weatherSize, .medium)
    }

    func testScaleFactorsIncreaseWithSize() {
        let tiers: [LockScreenLayout.Size] = [.small, .medium, .large]
        for index in 1..<tiers.count {
            let layout = LockScreenLayout(
                rawClockSide: "left",
                rawDigitalOrder: "aboveAnalog",
                rawDigitalSize: tiers[index].rawValue,
                rawAnalogSize: tiers[index].rawValue,
                rawWeatherSize: tiers[index].rawValue
            )
            let smallerLayout = LockScreenLayout(
                rawClockSide: "left",
                rawDigitalOrder: "aboveAnalog",
                rawDigitalSize: tiers[index - 1].rawValue,
                rawAnalogSize: tiers[index - 1].rawValue,
                rawWeatherSize: tiers[index - 1].rawValue
            )

            XCTAssertGreaterThan(layout.digitalTimeScale, smallerLayout.digitalTimeScale)
            XCTAssertGreaterThan(layout.analogScale, smallerLayout.analogScale)
            XCTAssertGreaterThan(layout.weatherFontScale, smallerLayout.weatherFontScale)
            XCTAssertGreaterThan(layout.weatherSpacingScale, smallerLayout.weatherSpacingScale)
        }
    }

    func testRawValuesRoundTrip() {
        for side in LockScreenLayout.ClockSide.allCases {
            XCTAssertEqual(LockScreenLayout.ClockSide(rawValue: side.rawValue), side)
        }
        for order in LockScreenLayout.DigitalOrder.allCases {
            XCTAssertEqual(LockScreenLayout.DigitalOrder(rawValue: order.rawValue), order)
        }
        for size in LockScreenLayout.Size.allCases {
            XCTAssertEqual(LockScreenLayout.Size(rawValue: size.rawValue), size)
        }
        XCTAssertNil(LockScreenLayout.ClockSide(rawValue: "bogus"))
        XCTAssertNil(LockScreenLayout.DigitalOrder(rawValue: "bogus"))
        XCTAssertNil(LockScreenLayout.Size(rawValue: "bogus"))
    }

    func testWeatherCompactHidesFourColumns() {
        let compact = LockScreenLayout(
            rawClockSide: "left",
            rawDigitalOrder: "aboveAnalog",
            rawDigitalSize: "medium",
            rawAnalogSize: "medium",
            rawWeatherSize: "small"
        )
        let comfortable = LockScreenLayout(
            rawClockSide: "left",
            rawDigitalOrder: "aboveAnalog",
            rawDigitalSize: "medium",
            rawAnalogSize: "medium",
            rawWeatherSize: "medium"
        )

        XCTAssertFalse(compact.weatherShowsFourColumns)
        XCTAssertTrue(comfortable.weatherShowsFourColumns)
    }

    func testLayoutIsEquatable() {
        let left = LockScreenLayout(clockSide: .left)
        let right = LockScreenLayout(clockSide: .right)
        XCTAssertNotEqual(left, right)
        XCTAssertEqual(left, LockScreenLayout(clockSide: .left))
    }

    func testDeveloperModeReplacesTierScalesWithSliderValues() {
        let layout = LockScreenLayout(
            rawClockSide: "left",
            rawDigitalOrder: "aboveAnalog",
            rawDigitalSize: "large",
            rawAnalogSize: "small",
            rawWeatherSize: "small",
            developerMode: true,
            developerDigitalScale: 1.5,
            developerAnalogScale: 0.9,
            developerWeatherScale: 2.0
        )

        XCTAssertEqual(layout.digitalTimeScale, 1.5)
        XCTAssertEqual(layout.analogScale, 0.9)
        XCTAssertEqual(layout.weatherFontScale, 2.0)
        XCTAssertEqual(layout.weatherSpacingScale, 2.0)
        XCTAssertTrue(layout.relaxesSizeCaps)
        // Developer mode keeps the four-column grid even when the hidden tier is Compact.
        XCTAssertTrue(layout.weatherShowsFourColumns)
    }

    func testDeveloperScalesAreClampedToRange() {
        let layout = LockScreenLayout(
            rawClockSide: "left",
            rawDigitalOrder: "aboveAnalog",
            rawDigitalSize: "medium",
            rawAnalogSize: "medium",
            rawWeatherSize: "medium",
            developerMode: true,
            developerDigitalScale: 9,
            developerAnalogScale: 0.01,
            developerWeatherScale: 1.2
        )

        XCTAssertEqual(layout.developerDigitalScale, LockScreenLayout.developerScaleRange.upperBound)
        XCTAssertEqual(layout.developerAnalogScale, LockScreenLayout.developerScaleRange.lowerBound)
        XCTAssertEqual(layout.developerWeatherScale, 1.2)
    }

    func testDeveloperModeOffKeepsTierScales() {
        let layout = LockScreenLayout(
            rawClockSide: "left",
            rawDigitalOrder: "aboveAnalog",
            rawDigitalSize: "large",
            rawAnalogSize: "small",
            rawWeatherSize: "small",
            developerMode: false,
            developerDigitalScale: 1.5,
            developerAnalogScale: 1.5,
            developerWeatherScale: 1.5
        )

        XCTAssertEqual(layout.digitalTimeScale, 1.22)
        XCTAssertEqual(layout.analogScale, 0.78)
        XCTAssertEqual(layout.weatherFontScale, 0.88)
        XCTAssertFalse(layout.relaxesSizeCaps)
        XCTAssertFalse(layout.weatherShowsFourColumns)
    }
}

final class PlaceAndGeocodingTests: XCTestCase {
    func testPlaceStorageRoundTripAndClear() {
        let suiteName = "LumaClockTests.\(UUID().uuidString)"
        let defaults = UserDefaults(suiteName: suiteName)!
        defer { defaults.removePersistentDomain(forName: suiteName) }

        let place = Place(
            id: 2643743,
            name: "London",
            admin1: "England",
            country: "United Kingdom",
            countryCode: "GB",
            latitude: 51.50853,
            longitude: -0.12574
        )

        XCTAssertNil(PlaceStorage.load(from: defaults))

        PlaceStorage.save(place, to: defaults)
        XCTAssertEqual(PlaceStorage.load(from: defaults), place)
        XCTAssertEqual(place.subtitle, "England, United Kingdom")

        PlaceStorage.clear(from: defaults)
        XCTAssertNil(PlaceStorage.load(from: defaults))
    }

    func testSubtitleSkipsDuplicateRegionName() {
        let place = Place(
            id: 5128581,
            name: "New York",
            admin1: "New York",
            country: "United States",
            countryCode: "US",
            latitude: 40.71427,
            longitude: -74.00597
        )

        XCTAssertEqual(place.subtitle, "United States")
    }

    func testGeocodingResponseDecoding() throws {
        let json = """
        {
          "results": [
            {
              "id": 2643743,
              "name": "London",
              "latitude": 51.50853,
              "longitude": -0.12574,
              "country": "United Kingdom",
              "admin1": "England",
              "country_code": "GB"
            }
          ],
          "generationtime_ms": 0.4
        }
        """

        let decoded = try JSONDecoder().decode(GeocodingResponse.self, from: Data(json.utf8))
        let places = decoded.results?.map { $0.makePlace() } ?? []

        XCTAssertEqual(places.count, 1)
        XCTAssertEqual(places.first?.id, 2643743)
        XCTAssertEqual(places.first?.name, "London")
        XCTAssertEqual(places.first?.subtitle, "England, United Kingdom")
        XCTAssertEqual(places.first?.latitude ?? 0, 51.50853, accuracy: 0.00001)
    }

    func testGeocodingResponseHandlesMissingResults() throws {
        let decoded = try JSONDecoder().decode(GeocodingResponse.self, from: Data("{}".utf8))
        XCTAssertNil(decoded.results)
    }
}
