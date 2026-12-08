# Skyline Weather

A native Android weather app (Kotlin + Jetpack Compose / Material 3) with
atmospheric, condition-aware skies, powered by the free
[Open-Meteo](https://open-meteo.com) APIs — no API key required.

## Features

- Current conditions with a condition/time-aware animated-look sky
  (clear, cloudy, rain, storm, fog, snow; day and night palettes)
- 24-hour forecast with a temperature curve, plus a next-12-hours
  **rain outlook** (probability bars + plain-language summary)
- **14-day forecast** with temperature range bars and tap-to-expand
  day details (sunrise/sunset, UV, wind, precipitation)
- Air quality card (US AQI with severity scale, PM2.5/PM10/O₃/NO₂)
- Detail cards: wind compass with gusts, humidity + dew point,
  UV index, pressure, cloud cover, visibility, solar arc with day length
- Smart daily advice (umbrella / UV / air quality / wind / clothing)
- GPS current location, city search with debounce and error/retry
  states, one-tap Bangladesh city quick picks, saved places with
  cached previews
- Offline cache (Room) shown instantly and when refresh fails,
  pull-to-refresh, auto-refresh on resume when data is stale
- Share a weather summary via the Android share sheet
- Persisted units (°C/°F, km/h/mph/m/s, hPa/inHg) via DataStore

Tuned for modest hardware (e.g. OPPO A53): the sky is static-drawn
(no infinite full-screen animation), lists use stable keys, and
network/cache work stays off the main thread.

## Architecture

- `data/remote` — Retrofit + Moshi services for Open-Meteo forecast,
  air-quality, and geocoding APIs
- `data/repository` — maps DTOs to domain models, manages Room cache
- `data/local` — Room saved-locations database, DataStore preferences
- `domain/model` — models, WMO code mapping, formatters, rain outlook,
  share-summary logic (unit-tested)
- `ui` — Compose screens (Home, Locations, Settings), canvas-drawn
  weather art/charts, sky palettes, `WeatherViewModel` state flow

## Build

Open in Android Studio, or from the command line with a JDK 21:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

CI (`.github/workflows/build-apk.yml`) runs unit tests and builds a
debug APK artifact on pushes and pull requests to `main`.

Weather and air-quality data by Open-Meteo.com (CC BY 4.0). Location
is used only on-device to request forecasts for your coordinates.
