# Changelog

## v1.2.4 — 2026-12-19

Reproducible build for F-Droid. No changes in the app itself.

### Changed
- DataStore's prebuilt native library (`libdatastore_shared_counter.so`) is packaged unstripped, because stripping it gives different bytes on Windows and Linux.

## v1.2.3 — 2026-12-19

Reproducible build for F-Droid. No changes in the app itself.

### Changed
- `.gitattributes` keeps LF line endings on every platform, so the content files in the APK are the same when built on Windows or Linux.
- The release APK no longer embeds the git revision (`vcsInfo`), which made rebuilds differ.

## v1.2.2 — 2026-12-19

Build fixes for F-Droid. No changes in the app itself.

### Changed
- Removed the foojay toolchain resolver and the daemon JVM download settings: F-Droid builds must not download a JDK.
- `versionName` and `versionCode` are literal values in `app/build.gradle.kts`, so F-Droid's update check can read them.

## v1.2.1 — 2026-12-19

Maintenance release, ready for F-Droid. No changes in the app itself.

### Changed
- Release builds no longer include the encrypted dependency-info block in the APK signature, which F-Droid and similar stores reject.
- CI uses the runner's Android SDK, runs lint, and `gradlew` is executable again.
- README: a note on how Fallback was built.

## v1.2.0 — 2026-12-19

Fallback is now an offline all-in-one helper: emergencies stay one tap away, and
there is more for everyday use.

### Added
- **New home** with a bottom bar: Start · Health · Tools · More. The red 112 button stays on every screen.
- **Emergency tiles** on Start: CPR, choking, severe bleeding, unconscious.
- **"What's wrong?" triage**: big yes/no questions that open the right card, with "Not sure? Call 112" always visible.
- **Natural & self-care**: 16 cards (headache, cold, cough, sore throat, fever, nausea, diarrhoea, constipation, heartburn, sleep, stress, muscle pain, period pain, insect bites, sunburn, minor burns/grazes). Each starts with red flags and shows an A/B/C evidence badge per remedy.
- **New tools**: breathing coach (box 4-4-4-4 and 4-7-8), compass, spirit level, burn cooling timer, SOS sound (Morse SOS and siren), supplies calculator.
- **My numbers** and **family emergency plan**, stored only on the device and excluded from backups.
- **Share the family plan as an image** (only the filled-in fields), through the Android share sheet.
- **When to call 112 is pinned** at the top of every card that starts with it (tap to read it all); the steps start right away with what to do next.
- F-Droid metadata (`fastlane/`), Dutch README and contributing guide.
- Shortcuts from the burns card to the cooling timer and from the stress and sleep cards to the breathing coach.

### Fixed
- Dark mode: titles and the disclaimer were near-black on grey; the app now draws on a themed background.
- The Preparedness category tile opened an empty list; it now opens Preparedness.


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
