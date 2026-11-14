# Changelog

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
