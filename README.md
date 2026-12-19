<p align="center">
  <img src="docs/logo.svg" width="120" alt="Fallback logo">
</p>

<h1 align="center">Fallback</h1>

<p align="center"><b>Your offline all-in-one helper: instant help in an emergency, practical tools and self-care every day. No internet needed.</b></p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0--or--later-blue" alt="License: GPL-3.0-or-later"></a>
  <a href="#install"><img src="https://img.shields.io/badge/Platform-Android%208%2B-3DDC84" alt="Platform: Android 8 or newer"></a>
  <a href="app/src/main/java/io/github/notoriouzz/fallback"><img src="https://img.shields.io/badge/Language-Kotlin-7F52FF" alt="Language: Kotlin"></a>
  <a href="#privacy"><img src="https://img.shields.io/badge/Internet%20permission-none-1F5F5B" alt="No internet permission"></a>
  <a href="https://github.com/notoriouzz/fallback/releases/latest/download/Fallback.apk"><img src="https://img.shields.io/badge/Download-APK-2EE6C8" alt="Download the APK"></a>
</p>

<p align="center"><b>English</b> · <a href="README.nl.md">Nederlands</a></p>

---

> **Good to know:** the app is in Dutch and English. It is written for the Netherlands (112, Dutch sources), but most of it works anywhere in Europe.

## Features

**Emergency, first**
- **Four big tiles** on the start screen: CPR, choking, severe bleeding, unconscious.
- **"What's wrong?"** Big yes/no questions that open the right card. "Not sure? Call 112" is always there.
- **Step-by-step cards** for first aid, children, home, outdoors, survival and disasters. When to call 112 stays pinned at the top of each card.
- **Red 112 button** on every screen. It opens the dialer with 112 filled in, it never calls by itself.

**Health & natural**
- **16 self-care cards** for everyday complaints, also without medicines: headache, cold, cough, sore throat, fever, nausea, diarrhoea, constipation, heartburn, sleep, stress, muscle pain, period pain, insect bites, sunburn and minor burns.
- **Evidence badge** per remedy: **A** well researched, **B** some evidence, **C** tradition, little evidence.
- **When to see a doctor** is always shown first. This never replaces prescribed medicine.
- **Breathing coach** with a calm animated circle (box 4-4-4-4 and 4-7-8) and vibration on every phase.

**Tools**
- **My location**: GPS coordinates to read out to the emergency operator.
- **CPR metronome**: 100–120 beats per minute with a counter.
- **Flashlight & SOS**: torch, Morse SOS and screen light.
- **SOS sound**: a loud Morse SOS or siren, made by the app itself.
- **Compass** and **spirit level**: the phone's own sensors, no permission.
- **Burn cooling timer**: 10 minutes with an alert.
- **Supplies calculator**: people × days → litres of water and food.

**Be prepared**
- **Emergency kit checklists** for home and car, with saved progress.
- **My numbers**: official numbers plus your own, one tap to dial.
- **Family emergency plan**: meeting points, contacts, who picks up the kids. **Share it as an image** with your household.
- **Good to know**: NL-Alert, the siren test and important numbers.

Every medical card names its official sources (Rode Kruis, NRR, Thuisarts, Brandwondenstichting, Denk Vooruit and others). Fallback does not replace a first-aid course.

## Screenshots

| Start | What's wrong? | Health | Card |
|---|---|---|---|
| <img src="screenshots/start.png" width="200" alt="Start screen"> | <img src="screenshots/wegwijzer.png" width="200" alt="What's wrong"> | <img src="screenshots/gezondheid.png" width="200" alt="Health"> | <img src="screenshots/kaart.png" width="200" alt="Natural remedy card"> |

| Breathing coach | Tools |
|---|---|
| <img src="screenshots/adem-coach.png" width="200" alt="Breathing coach"> | <img src="screenshots/tools.png" width="200" alt="Tools"> |

## Install

**You need:** a phone with Android 8 or newer. Fallback is tested on a Galaxy S22+.

### Option 1: directly on your phone (recommended)

1. On your phone, tap **Download** at the top of this page. You can also open the [latest release](https://github.com/notoriouzz/fallback/releases/latest) and choose **Fallback.apk**.
2. Open the file. If Android asks whether to allow apps from this source, allow it once. If Google Play Protect warns about an unknown app, tap **More details → Install anyway**. You see this because the app doesn't come from the Play Store.
3. Open **Fallback**. Do it now, not during an emergency, so you know where everything is.

### Option 2: from a computer

Turn on USB debugging on your phone, connect it and install the downloaded APK with [adb](https://developer.android.com/tools/adb):

```powershell
adb install -r Fallback.apk
```

### Option 3: build it yourself

You need [Android Studio](https://developer.android.com/studio). Download this repository and run, in the project folder:

```powershell
.\gradlew.bat assembleDebug
```

On macOS or Linux use `./gradlew`. An app you build yourself has a different signature from the download, so you can't install one over the other.

### Updating

Download the new version and install it over the old one. Your checklists, numbers and plan stay.

## Privacy

- **No internet permission.** The app cannot send anything by itself. Check it yourself: `aapt dump permissions Fallback.apk`.
- No account, no ads, no tracking, no Google Play services. Works on de-Googled Android (LineageOS, /e/OS, GrapheneOS).
- Location is only used on the **My location** screen, and only after you allow it.
- Your own numbers and family plan stay on your phone and are left out of Android backups. Sharing only happens when you tap **Share as image**.

## How Fallback was built

Fallback was built with the help of an AI coding assistant (Claude). I designed the app, reviewed the code, tested every screen on my own phone, and checked all medical content against the official sources listed on each card. The review status of the content is in [docs/CONTENT_REVIEW.md](docs/CONTENT_REVIEW.md).

## Support and contributing

Enjoying the app? You can buy me a coffee on [Ko-fi](https://ko-fi.com/tartaruzz). Something not working, or a card that could be better? Open an issue in this repository. Want to help build it? Read [CONTRIBUTING.md](CONTRIBUTING.md).

## License

© 2026 Notoriouzz. Fallback is fully open source under the [GNU General Public License v3.0 or later](LICENSE).

- You may **use, study, change and share** the app, for free, for any purpose.
- If you share a changed version, it **must also be open source** under the GPL-3.0-or-later, **with its source code**. Nobody can turn Fallback into a closed app with ads or trackers.

Fallback does **not** replace a first-aid course and is **not** medical advice. In a life-threatening situation, always call **112**.
