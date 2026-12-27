# LumaClock

[![iOS Build](https://github.com/Justagoodpizza/LumaClock/actions/workflows/ios.yml/badge.svg?branch=main)](https://github.com/Justagoodpizza/LumaClock/actions/workflows/ios.yml)
[![Latest release](https://img.shields.io/github/v/release/Justagoodpizza/LumaClock?include_prereleases&label=latest%20release)](https://github.com/Justagoodpizza/LumaClock/releases/latest)

A native SwiftUI clock for iPhone and iPad with live local weather, six animated color themes, a landscape dashboard, and a lock-screen mode.

> **Grab the app:** download the latest unsigned `.ipa` from [GitHub Releases](https://github.com/Justagoodpizza/LumaClock/releases/latest), then re-sign it for your iPhone or iPad with a free or paid Apple ID (see [Install on your iPhone or iPad](#install-on-your-iphone-or-ipad)).
>
> **Android:** the same release also carries `LumaClock-<version>-android.apk` — a debug-signed Kotlin + Jetpack Compose build you can side-load directly (allow *install unknown apps* for wherever you open it). Android 11+ required.

## What it does

- **Live clock** — big rounded digits, date, seconds, and AM/PM, driven by SwiftUI's `TimelineView` with no hand-managed timers.
- **Landscape mode** — rotate your iPhone or iPad sideways and the app rearranges into a side-by-side dashboard: clock and controls on the left, a scrollable weather card on the right, and a slim single-row theme dock along the bottom.
- **Lock Screen mode** — tap **Lock Screen** in the top bar for a full-screen, lock-screen-style layout: the live digital clock above a real analog clock with sweeping hour and minute hands and a ticking second hand on the left, and live weather on the right, all sitting directly on the animated theme background with no card panels. Tap **Unlock** to return. It works in portrait and landscape and keeps the screen awake while shown.
- **Lock Screen layout settings** — open the slider button in the top bar, then **Lock Screen Layout…**, to move the clock panel to either side, move the digital readout above or below the analog dial, and resize the digital clock, analog clock, and weather panel (with a one-tap reset). The layout applies immediately and is saved between launches. A **Developer options** toggle at the bottom of the sheet replaces the three size pickers with one slider per element (digital, analog, weather), able to scale past the Small, Medium, and Large limits.
- **Launch animation** — opening the app plays a short brand moment: the sun mark springs in, the wordmark staggers up, and a mini analog dial winds from 12:00 to the current time before everything dissolves into the app. Tap anywhere to skip, and it plays once per launch. Under Reduce Motion it becomes a simple fade.
- **Real weather** — current temperature, "feels like", daily high/low, humidity, wind, sunrise/sunset, and a scrollable next-24-hours strip. It uses [Open-Meteo](https://open-meteo.com/), which needs no API key or account.
- **Local or anywhere** — uses your device's location when you allow it. If you decline, or want to check another place, search for any city or town.
- **Six color moods** — Aurora, Sunset, Midnight, Tidal, Blossom, and Ember. Each theme changes the animated background orbs, glass cards, icons, text, and the selected-state accents.
- **Dark Mode for every mood** — tap the moon **Dark** button in the mood dock (or turn on **Dark Mode** under the slider button in the top-right) and all six themes render in a darker variant: deeper backdrop, softer orbs, and ink-dark cards while keeping each theme's swatch and accent colors. Every theme can be either light or dark without changing its identity.
- **Quick preferences** — switch between 12/24-hour time, °F/°C, and Dark Mode and open the Lock Screen Layout settings from the slider button in the top-right. Your theme, place, layout, and preferences persist between launches.
- **Thoughtful details** — pull to refresh, cached weather refreshed when the app returns after ten minutes, friendly error states, VoiceOver labels, and an animated background that respects Reduce Motion.

## Screenshots

<p align="center">
  <img src="docs/screenshot.png" width="330" alt="LumaClock showing a live clock, live weather for New York, and the Aurora theme dock on an iPhone 17e simulator">
</p>

The screenshot above was captured automatically by CI from the iOS Simulator running the Debug build. The workflow seeds a saved New York place before launch so the weather card renders the same way on every run. It then captures the Lock Screen mode and the landscape dashboard (both main and Lock Screen) the same way, rotating the landscape captures upright, and finally captures Dark Mode (main and Lock Screen). All six fresh simulator screenshots are attached as the `LumaClock-simulator-screenshot` artifact.

| Theme | Palette |
| --- | --- |
| **Aurora** | Deep teal night with mint and periwinkle light |
| **Sunset** | Plum dusk with amber and rose glow |
| **Midnight** | Near-black indigo with cool blue orbs |
| **Tidal** | Ocean blue with cyan and azure light |
| **Blossom** | Soft violet with pink and lilac glow |
| **Ember** | Charcoal ember with orange and gold light |

## Install on your iPhone or iPad

The `.ipa` published here is **unsigned**, because signing an app for a physical device requires your own Apple ID and team. iOS will not install an unsigned IPA by itself.

1. Download `LumaClock-<version>-unsigned.ipa` from [Releases](https://github.com/Justagoodpizza/LumaClock/releases/latest).
2. On a Mac or Windows PC, open the IPA with a sideloading tool such as [Sideloadly](https://sideloadly.io/) or [AltStore](https://altstore.io/). You can also use Xcode on a Mac (see below).
3. Sign it with your Apple ID. A free Apple ID works, but the app must be re-signed every seven days; a paid Apple Developer account signs for longer.
4. On the device, open **Settings → General → VPN & Device Management**, trust your developer certificate, then launch LumaClock.

Each release includes a `.sha256` checksum next to the IPA.

### Build and run with Xcode on a Mac

Requirements: macOS with Xcode 16 or newer, iOS 17+.

```bash
git clone https://github.com/Justagoodpizza/LumaClock.git
cd LumaClock
open LumaClock.xcodeproj
```

Select the **LumaClock** scheme, pick your iPhone or iPad under Run destinations, choose your team under **Signing & Capabilities**, and press Run. If `LumaClock.xcodeproj` is ever missing or stale, regenerate it from `project.yml` with [XcodeGen](https://github.com/yonaskolb/XcodeGen) (`brew install xcodegen && xcodegen generate`).

## How it is built

- **SwiftUI**, iOS 17.0+, iPhone and iPad, portrait and landscape. No third-party packages.
- **Android port** (`android/`): a native Kotlin + Jetpack Compose build of the same app — same model/service/viewmodel/screen architecture, the same Open-Meteo endpoints, the same preference keys, and the same launch animation. The Android Build workflow runs its 31 unit tests and packages a debug-signed APK for side-loading.
- **Pattern:** a small value-type model layer (`Models/`), services for networking and Core Location (`Services/`), one `@MainActor` observable store (`ViewModels/WeatherStore.swift`), and focused SwiftUI views (`Views/`).
- **Time** is formatted with fixed-locale `DateFormatter` instances so 12/24-hour mode is consistent, and hourly labels use the forecast's own time zone. The analog clock's hand angles are computed by a small testable value type (`ClockHandAngles`) and mapped to the dial by `ClockDialGeometry.point(center:radius:degrees:)`, which is shared by ticks, numerals, and hands. The digital and analog clocks read from the same `TimelineView` date, so they can never disagree.
- **Theme variants** live on `ClockTheme`: `darkVariant` keeps a theme's id, name, swatches, and accents while deepening its backdrop to 48% brightness and switching cards to ink-dark fills. `ClockTheme.theme(for:darkMode:)` resolves the active mood for every view.
- **Layout** adapts to the available size with `GeometryReader`: portrait scrolls vertically, landscape splits into two columns, and Lock Screen mode is a separate two-panel presentation (clock and analog dial left, weather right) in either orientation, drawn directly over the animated background.
- **Weather** comes from Open-Meteo's `/v1/forecast` endpoint in Celsius and km/h; the app converts units on display. The hourly list starts at the current hour and tolerates missing precipitation values.
- **Place search** uses Open-Meteo's geocoding API. A selected city is saved as JSON in `UserDefaults`; choosing "Use my current location" clears it.
- **No secrets** — there are no API keys, tokens, or accounts in the app or the workflow.

```
LumaClock/
├── LumaClock/
│   ├── App/            LumaClockApp.swift
│   ├── Models/         ClockTheme, ClockFormatter, ClockHandAngles, WeatherModels, Place
│   ├── Services/       WeatherService, GeocodingService, LocationProvider
│   ├── ViewModels/     WeatherStore
│   ├── Views/          ContentView, ClockSection, AnalogClockView, LockScreenView, WeatherCardView, ThemeDock, CitySearchView, AnimatedThemeBackground
│   └── Resources/      Assets.xcassets (app icon, accent color)
├── LumaClockTests/     Unit tests for formatters, themes, decoding, mapping, storage
├── LumaClock.xcodeproj Committed generated project
├── project.yml         XcodeGen source of truth
├── scripts/            generate_app_icon.py
└── .github/workflows/  ios.yml
```

## Continuous integration

The **iOS Build** workflow runs on every push to `main`, every pull request, and every `v*` tag.

1. Installs XcodeGen and regenerates `LumaClock.xcodeproj` from `project.yml`.
2. Picks the newest available iPhone Simulator runtime and runs the XCTest suite.
3. Builds the Release app for `iphoneos` with code signing disabled.
4. Packages `Payload/LumaClock.app` into `LumaClock-<version>-unsigned.ipa`, writes a SHA-256 file, and verifies the archive contents.
5. Uploads the IPA + checksum as the `LumaClock-unsigned-ipa` artifact. Pushes to `main` produce `LumaClock-<MARKETING_VERSION>-main.<run>-unsigned.ipa` (currently `1.5.0-main.<run>`).
6. On a `v*` tag, creates or updates a GitHub Release and attaches the IPA and checksum.
7. Best-effort launches the app in the Simulator and uploads six screenshots (main portrait, Lock Screen portrait, landscape dashboard, Lock Screen landscape, Dark Mode main, Dark Mode Lock Screen) as the `LumaClock-simulator-screenshot` artifact. This step runs last, with its own timeout, so it can never delay the IPA or a tagged release.

### Publishing a new release

```bash
git tag v1.2.0
git push origin v1.2.0
```

Update `MARKETING_VERSION` in `project.yml` before tagging so the in-app version matches the release. (The packaged IPA always uses the tag as its filename.)

## Tests

The `LumaClockTests` target covers:

- 12-hour and 24-hour clock formatting, seconds, period, date, and hourly labels.
- Analog clock accuracy: hour/minute/second sweep, 12-hour wrap-around, sub-second motion, time-zone handling, and the degree-to-screen dial geometry that places ticks, numerals, and hands (3:00 hour hand points right; at 6:30:15 the hour hand points below-left, the minute hand just past 6, and the second hand right).
- Built app configuration: the Info.plist allows portrait plus both landscape orientations.
- Theme catalog completeness, lookup, fallback, and dark mode: all six themes keep their id, name, tagline, swatch count, and accent colors while their backdrops get measurably darker, and darkening again is a no-op.
- Open-Meteo response decoding, snapshot mapping, hourly slicing, null precipitation handling, and empty-forecast errors.
- WMO weather-code descriptions and SF Symbol mapping, plus °F/°C and mph/km/h conversions.
- City search response decoding and saved-place round trips.

Run them from Xcode with **Product → Test**, or from the command line:

```bash
xcodebuild test \
  -project LumaClock.xcodeproj \
  -scheme LumaClock \
  -destination 'platform=iOS Simulator,name=iPhone 16'
```

## Privacy and data

- Location is used only while the app is open, only to fetch weather for where you are. Coordinates go to Open-Meteo; the app has no analytics, ads, trackers, or backend of its own.
- You can deny location access and search for a city instead.
- Weather data by [Open-Meteo.com](https://open-meteo.com/) (CC BY 4.0; non-commercial free tier). If you build a commercial product on this, review Open-Meteo's terms.
- The app icon is generated locally by `scripts/generate_app_icon.py` using Pillow and NumPy; run it again after edits to regenerate `AppIcon.png` (1024×1024, no alpha, as iOS requires).

## License

[MIT](LICENSE) © 2026 Justagoodpizza
