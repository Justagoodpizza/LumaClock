import CoreGraphics
import Foundation

/// Rotation angles for an analog clock, in degrees clockwise from 12 o'clock.
struct ClockHandAngles: Equatable {
    let hour: Double
    let minute: Double
    let second: Double

    init(date: Date, timeZone: TimeZone = .current) {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = timeZone

        let parts = calendar.dateComponents([.hour, .minute, .second, .nanosecond], from: date)
        let seconds = Double(parts.second ?? 0) + Double(parts.nanosecond ?? 0) / 1_000_000_000
        let minutes = Double(parts.minute ?? 0) + seconds / 60
        let hours = Double((parts.hour ?? 0) % 12) + minutes / 60

        hour = hours * 30
        minute = minutes * 6
        second = seconds * 6
    }
}

/// Shared dial geometry. Every tick, numeral, and hand uses this one conversion from
/// degrees clockwise from 12 o'clock to a point on screen, so hands can never be
/// drawn with mismatched units.
enum ClockDialGeometry {
    static func point(center: CGPoint, radius: CGFloat, degrees: Double) -> CGPoint {
        let radians = degrees * .pi / 180
        return CGPoint(
            x: center.x + CGFloat(sin(radians)) * radius,
            y: center.y - CGFloat(cos(radians)) * radius
        )
    }
}
