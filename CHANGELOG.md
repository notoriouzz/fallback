# Changelog

## v1.1.0 — 2026-11-14

### Added
- **Settings** (gear button next to the red 112 button on the home screen):
  - **Appearance** — System / Light / Dark theme, applied instantly and remembered.
  - **Language** — System / Nederlands / English, applied instantly and remembered.
  - **About** — "Developed by Notoriouzz".
  - **Support** — a Ko-fi section (https://ko-fi.com/tartaruzz).
- New **Disasters** category: radiation incident, chemical incident, wildfire, earthquake, attack or violence, and evacuation.
- New first-aid cards: stroke, heart attack, seizure, poisoning and nosebleed.
- New children card: febrile convulsion.
- New outdoors card: tick bite.
- New survival cards: storing water and communicating without a network.

### Fixed
- Samsung startup problem caused by the package rename from `nl.tartaruzz.fallback` to `io.github.notoriouzz.fallback`: a stale install of the old package remained on the device. The app is now reinstalled cleanly under the new package and verified to start.

### Privacy
- Still no `android.permission.INTERNET`; works completely offline.

## v1.0.0 — 2026-11-14

First release of Fallback.

### Features
- Offline first-aid, children, home, outdoors and survival instruction cards (Dutch and English).
- Step-by-step card reader with one step per screen, progress bar and 112 button on every step.
- Quick tools: My location (GPS coordinates), CPR metronome (100–120 bpm), Flashlight & SOS.
- Preparedness section with emergency-kit checklists (persisted) and "Good to know" info cards.
- Accent- and case-insensitive search across all cards.
- First-launch disclaimer and an About & sources screen.
- No internet permission; works completely offline.

### Privacy
- No `android.permission.INTERNET`, no analytics, no crash reporting, no Google Play Services.
- Only `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` and `VIBRATE` are requested.
- No personal data; only checklist state is stored locally (DataStore).
