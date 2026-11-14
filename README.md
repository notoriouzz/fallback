<div align="center">
  <h1>🔥 Fallback</h1>
  <p><strong>Offline emergency &amp; survival app for Android</strong></p>
  <p>No signal. No data. No account. Just the instructions you need, when nothing else works.</p>
  <p>
    <img alt="License: GPL-3.0-or-later" src="https://img.shields.io/badge/License-GPL--3.0--or--later-blue.svg">
    <img alt="Platform: Android" src="https://img.shields.io/badge/Platform-Android-3DDC84.svg">
    <img alt="Language: Kotlin" src="https://img.shields.io/badge/Language-Kotlin-7F52FF.svg">
  </p>
</div>

## ✨ Features

Fallback is a calm, clean, fully offline app that helps you in an emergency or
survival situation without any internet connection.

### 🆘 Step-by-step instruction cards
- **First aid** — CPR &amp; AED, choking, severe bleeding, burns, recovery position, severe allergic reactions.
- **Children** — choking, fever, swallowed objects, falls &amp; head injuries.
- **Home** — power outage, gas leak, house fire, flooding, carbon monoxide.
- **Outdoors** — hypothermia, heat illness, thunderstorms, traffic accidents, missing people.
- **Survival** — making fire, shelter, water, navigation, signalling.
- Every acute card starts with **"Call 112"**. Every card names its official sources.

### 🧰 Quick tools
- **My location** — GPS coordinates (decimal and degrees/minutes/seconds), accuracy and altitude. Copy to read them to the emergency operator.
- **CPR metronome** — 100–120 bpm, click + visual pulse + optional vibration, 1–30 compression counter.
- **Flashlight &amp; SOS** — camera torch, Morse SOS (··· --- ···), full-screen light and screen SOS.

### 🎒 Preparedness
- Emergency-kit checklists (home &amp; car) with saved progress and reset.
- "Good to know": important numbers, NL-Alert, and the siren test.

### 🔎 Search
- Accent- and case-insensitive search across all cards.

### 🔒 Privacy
- **No `INTERNET` permission** — verifiable in the merged manifest.
- No analytics, ads, crash reporting, Firebase or Google Play Services.
- Only `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` and `VIBRATE` are requested.
- No personal data. Only checklist state is stored on-device (DataStore).

### 🌍 Languages
- Dutch and English, following your device language.

## ❓ Install

1. Go to the **[Releases](https://github.com/notoriouzz/fallback/releases/latest)** page.
2. Download the `.apk` asset.
3. Open it on your Android device and tap **Install**.
4. Allow installs from unknown sources when prompted.

## 🔨 Build

Requires the Android SDK and a JDK.

```
./gradlew assembleDebug   # debug APK
./gradlew test            # unit tests
./gradlew lint            # lint
```

On Windows use `gradlew.bat`.

## ⚠️ Disclaimer

Fallback does **not** replace a first-aid course and is **not** medical advice.
The instructions are based on official sources but may be incomplete or
outdated. In a life-threatening situation, always call **112**.

## 📚 Sources

All medical and safety content is paraphrased from official Dutch sources:
Rode Kruis, Nederlandse Reanimatieraad (NRR), Brandwondenstichting,
Thuisarts.nl, Denk Vooruit (Rijksoverheid), Brandweer Nederland, KNMI,
Politie, RIVM and VeiligheidNL. See [docs/SOURCES.md](docs/SOURCES.md).

## 📜 License

[GNU General Public License v3.0 or later](LICENSE).
