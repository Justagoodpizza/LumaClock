import Foundation

/// Locale-independent clock formatting so 12/24-hour mode behaves consistently everywhere.
enum ClockFormatter {
    private static let time24Formatter = makeFormatter("HH:mm", locale: Locale(identifier: "en_GB"))
    private static let time12Formatter = makeFormatter("h:mm", locale: Locale(identifier: "en_US_POSIX"))
    private static let hour12Formatter = makeFormatter("ha", locale: Locale(identifier: "en_US_POSIX"))
    private static let secondsFormatter = makeFormatter("ss", locale: Locale(identifier: "en_US_POSIX"))
    private static let periodFormatter = makeFormatter("a", locale: Locale(identifier: "en_US_POSIX"))
    private static let dateFormatter = makeFormatter("EEEE, MMMM d", locale: Locale.current)

    private static func makeFormatter(_ format: String, locale: Locale) -> DateFormatter {
        let formatter = DateFormatter()
        formatter.locale = locale
        formatter.dateFormat = format
        return formatter
    }

    static func timeString(for date: Date, use24Hour: Bool, timeZone: TimeZone = .current) -> String {
        let formatter = use24Hour ? time24Formatter : time12Formatter
        formatter.timeZone = timeZone
        return formatter.string(from: date)
    }

    static func secondsString(for date: Date, timeZone: TimeZone = .current) -> String {
        secondsFormatter.timeZone = timeZone
        return secondsFormatter.string(from: date)
    }

    static func periodString(for date: Date, timeZone: TimeZone = .current) -> String {
        periodFormatter.timeZone = timeZone
        return periodFormatter.string(from: date)
    }

    /// e.g. "Friday, December 25"
    static func dateString(for date: Date, timeZone: TimeZone = .current, locale: Locale? = nil) -> String {
        dateFormatter.locale = locale ?? Locale.current
        dateFormatter.timeZone = timeZone
        return dateFormatter.string(from: date)
    }

    /// Compact label for an hourly forecast cell: "3pm" in 12-hour mode, "15:00" in 24-hour mode.
    static func hourLabel(for date: Date, timeZone: TimeZone, use24Hour: Bool) -> String {
        let formatter = use24Hour ? time24Formatter : hour12Formatter
        formatter.timeZone = timeZone
        return formatter.string(from: date).lowercased()
    }

    /// Complete time with AM/PM when needed, e.g. "6:42 AM" or "06:42".
    static func clockTime(_ date: Date, timeZone: TimeZone = .current, use24Hour: Bool) -> String {
        let time = timeString(for: date, use24Hour: use24Hour, timeZone: timeZone)
        guard !use24Hour else { return time }
        return "\(time) \(periodString(for: date, timeZone: timeZone))"
    }
}
