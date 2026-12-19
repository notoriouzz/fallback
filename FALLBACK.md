# Fallback.md — Fallback

This file is the single source of truth for building **Fallback**. Read it fully at the start of every session. Keep the **Progress** section at the bottom up to date as you work.

---

## 1. What Fallback is

Fallback is an Android app that helps you in an emergency or survival situation **without any internet connection**. It contains step-by-step instruction cards for first aid, children, home emergencies, outdoor emergencies and survival, plus three quick tools: **My location**, a **CPR metronome**, and **Flashlight \& SOS**. It also has a **Preparedness** section with emergency-kit checklists.

The name says what it is: the thing you fall back on when nothing else works. No signal, no data, no account, no help nearby.

**Audience:** ordinary people in the Netherlands (and Dutch/English speakers elsewhere in Europe). Not professionals.

**Owner:** Ilkay. Public repository on GitHub, licensed **GPL-3.0-or-later**.

---

## 2. Non-negotiable rules

These rules override everything else in this file. If a task seems to require breaking one, stop and ask the owner.

### 2.1 Privacy and offline

1. **No** **`android.permission.INTERNET`.** Not in the app manifest, and not pulled in by any library. Verify the **merged** manifest after every dependency change.
2. **No network access of any kind:** no analytics, crash reporting, ads, remote config, Firebase, Google Play Services, or font or image downloads.
3. **No Google Play Services dependency.** The app must run on de-Googled Android (LineageOS, /e/OS, GrapheneOS).
4. **Permissions allowed:** only `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION`, requested at runtime **only when the user opens My location**. Plus `VIBRATE` and `WAKE_LOCK` if needed (normal, install-time permissions). Nothing else.
5. **112 button uses** **`Intent.ACTION_DIAL`** **with** **`tel:112`.** It opens the dialer with 112 filled in. Never `ACTION_CALL`, never the `CALL_PHONE` permission.
6. **Flashlight uses** **`CameraManager.setTorchMode()`.** This needs no `CAMERA` permission. Do not add it.
7. **No personal data leaves the device.** There is no emergency passport and no user profile. Stored on-device (DataStore): checklist state, settings, and — since v1.2, by owner decision — the user's own numbers and family emergency plan, which are excluded from cloud backup.
8. **Minimal dependencies.** Only AndroidX/Jetpack and Kotlin libraries (Apache-2.0). Every new dependency needs a one-line justification in the Decisions log.

### 2.2 Medical and safety content

1. **Never invent medical or safety instructions.** Every first-aid, children's and home-emergency card is based on official Dutch sources: Rode Kruis (EHBO), Nederlandse Reanimatieraad (NRR), Denk Vooruit (Rijksoverheid), Brandweer Nederland, Brandwondenstichting, and Thuisarts.nl (NHG) for general care advice.
2. **Write in your own words.** Paraphrase and condense. Never copy source text verbatim (copyright).
3. **Every card names its source(s)** with the organisation name and URL, shown at the end of the card.
4. **Every acute card starts with "Call 112"** as step 1 (or "Call 112 if…" where the situation is conditional).
5. **When unsure, leave it out.** If a step cannot be backed by a source, do not include it. Add it to `docs/CONTENT_REVIEW.md` as an open question for the owner.
6. **Disclaimer:** the app does not replace a first-aid course and is not medical advice. Shown once on first launch and permanently in About.
7. **Survival cards** state that open fire is usually prohibited in Dutch nature areas and should only be used in a genuine emergency.
8. **CPR content follows current NRR/ERC guidelines:** compression rate 100–120 per minute, depth 5–6 cm (adults), 30:2 ratio when trained in rescue breaths, compressions-only otherwise.
9. All medical content goes into `docs/CONTENT_REVIEW.md` as **"needs human review"** until the owner has checked it against the sources.

### 2.3 Language

- **Everything on GitHub is English:** README, manual, code, comments, commit messages, issues, release notes, this file.
- **The app itself is bilingual:** Dutch (`nl`) and English (`en`). It follows the device language. Default/fallback is English.
- Dutch content is the **source**. Write the Dutch card first, then translate it into English. Both languages must have the same cards, the same IDs and the same number of steps.

---

## 3. Tech stack

| Part | Choice |
| --- | --- |
| Language | Kotlin (latest stable) |
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose (type-safe routes) |
| Architecture | MVVM: Composable → ViewModel (StateFlow) → Repository. Single `:app` module. Manual DI via an `AppContainer` (no Hilt). |
| Content | JSON files in `app/src/main/assets/content/{nl,en}/`, parsed with kotlinx.serialization |
| Storage | DataStore (Preferences) for checklist state and first-launch flag only. No Room. |
| Build | Gradle Kotlin DSL + version catalog (`gradle/libs.versions.toml`) |
| minSdk | 26 |
| compileSdk / targetSdk | Latest stable API installed in the SDK |
| Package / applicationId | `io.github.notoriouzz.fallback` |
| Code style | ktlint/Spotless with the default Kotlin style |
| Minification | R8 enabled for release builds |

No other libraries unless justified (see 2.1.8).

---

## 4. Features

### 4.1 Home screen

From top to bottom:

1. **Top bar:** app name "Fallback" and an **"Call 112"** button. The button is red (the only red element in the app), clearly labelled with a phone icon, and at least 56 dp tall. It opens the dialer with 112 filled in.
2. **Search field:** "Search, e.g. burn, choking, power outage".
3. **Quick actions row:** three large tiles: **My location**, **CPR metronome**, **Flashlight \& SOS**.
4. **Categories:** a grid of six tiles (2 columns), each with an icon, title and short subtitle:
    - First aid
    - Children
    - Home
    - Outdoors
    - Survival
    - Preparedness
5. **Footer link:** About \& sources.

### 4.2 Category screen

- A list of cards in this category: title + one-line summary.
- Acute cards are marked with a small "Acute" chip.
- The 112 button stays visible in the top bar.

### 4.3 Card screen (step cards)

- **One step per screen.** Swipe left/right or use large **Previous / Next** buttons at the bottom (min. 56 dp).
- **Step counter** at the top: "Step 2 of 7", plus a thin progress bar.
- **Step text** large: title 24 sp, body 20 sp. Maximum \~40 words per step.
- Optional **warning box** in a step ("Do NOT…") with a warning icon, styled with the error container color.
- **Screen stays on** while a card is open (`FLAG_KEEP_SCREEN_ON`).
- **Last screen:** "Done" + **Sources** (organisation names, tappable URLs that open in the browser if available; text shown as plain text otherwise) + "Last reviewed: \<date\>".
- The 112 button stays visible in the top bar on every step.
- Cards that relate to a quick tool show a shortcut button (e.g. the CPR card has "Open CPR metronome").

### 4.4 My location

- On open: explain why location is needed, then request permission (fine + coarse).
- Uses `LocationManager` with the **GPS provider** (no Fused Location Provider, no Play Services). Works without mobile data.
- Shows, in very large text:
    - Latitude and longitude in **decimal degrees** (5 decimals)
    - The same in **degrees, minutes, seconds**
    - **Accuracy** in meters
    - **Time of the fix** ("12 seconds ago")
    - Altitude, if available
- A helper line: "Read these numbers to the emergency operator."
- If GPS is off: explain this and offer a button to open Location settings.
- If no fix yet: show "Searching for satellites… This can take a minute outdoors." and the last known location (clearly marked with its age).
- Stop location updates when the screen is closed.
- **Copy** button (copies coordinates as text).

### 4.5 CPR metronome

- Default tempo **110 beats per minute** (within the NRR 100–120 range). Adjustable from 100 to 120 in steps of 5.
- Each beat gives:
    - a short **click sound** (generated with `AudioTrack` or `ToneGenerator`, no audio file downloads)
    - a **visual pulse** (large circle scaling up/down)
    - optional **vibration**
- Large **Start / Stop** button.
- **Compression counter** 1–30. After 30, an optional prompt "2 rescue breaths (if trained)", toggled in the screen. Default mode: compressions only, with a running count.
- Short instructions at the top: "Push hard and fast in the middle of the chest. Do not stop until help arrives or an AED tells you to."
- Shortcut to the CPR \& AED card.
- Screen stays on while running.

### 4.6 Flashlight \& SOS

- **Flashlight:** on/off toggle (camera torch).
- **SOS:** repeats ··· ––– ··· in Morse with the torch. Timing: dot = 1 unit, dash = 3 units, gap within letter = 1 unit, gap between letters = 3 units, gap between repeats = 7 units. 1 unit = 250 ms.
- **Screen light:** fullscreen white at maximum brightness (for devices without a torch, or to be seen). Tap anywhere to exit.
- **Screen SOS:** the same SOS pattern by flashing the full screen white/black.
- When the screen closes, the torch turns off and normal brightness returns.
- If the device has no torch, hide the torch options and keep the screen options.

### 4.7 Preparedness

- **Checklists**, each item tappable to check/uncheck. State is saved (DataStore). Each list has a progress indicator ("8 of 14") and a **Reset** button (with confirmation).
    - **Home emergency kit** (based on Denk Vooruit / Rijksoverheid)
    - **Car emergency kit**
- **Good to know** (read-only info cards):
    - Important numbers in the Netherlands: 112 (emergency), 0900-8844 (police, non-urgent), the local GP out-of-hours service ("look this up now and write it down").
    - NL-Alert: what it is and what to do when you receive one.
    - The siren test (first Monday of the month at 12:00) and what a real siren means.

### 4.8 Search

- Searches card titles, summaries, keywords and step text in the current language.
- **Case- and accent-insensitive** ("bewustzijn", "Bewustzijn" and "bewüstzijn" all match).
- Results are grouped by category. Matches in titles rank above matches in step text.
- Each card has a `keywords` list with common words people use ("burnt", "scald", "verbrand", "brandwond").
- Empty result: "Nothing found. Try another word, or browse the categories."

### 4.9 About \& first launch

- **First launch:** one screen with the disclaimer (2.2.6) and a "I understand" button. Shown once.
- **About:** version, disclaimer, the fact that the app has no internet permission, list of all sources, license (GPL-3.0-or-later), link to the GitHub repo (as text; the app cannot open it without a browser, which is fine).

---

## 5. Content

### 5.1 Card inventory

All cards below must exist in both `nl` and `en`. IDs are fixed.

**First aid** (`first-aid`) \| ID \| Title (EN) \| Acute \| Main sources \| \|---\|---\|---\|---\| \| `cpr-aed` \| CPR and AED \| yes \| NRR, Rode Kruis \| \| `choking-adult` \| Choking (adult) \| yes \| Rode Kruis, NRR \| \| `severe-bleeding` \| Severe bleeding \| yes \| Rode Kruis \| \| `burns` \| Burns \| yes \| Brandwondenstichting, Rode Kruis \| \| `unconscious-breathing` \| Unconscious but breathing (recovery position) \| yes \| Rode Kruis, NRR \| \| `allergic-reaction` \| Severe allergic reaction \| yes \| Rode Kruis, Thuisarts \|

**Children** (`children`) \| ID \| Title (EN) \| Acute \| Main sources \| \|---\|---\|---\|---\| \| `choking-child` \| Choking (baby and child) \| yes \| Rode Kruis, NRR \| \| `fever-child` \| Fever in children \| no \| Thuisarts \| \| `swallowed-substance` \| Swallowed something (cleaning product, button battery, medicine) \| yes \| Rode Kruis, Thuisarts, VeiligheidNL \| \| `fall-head-injury` \| Fall and head injury \| yes/conditional \| Rode Kruis, Thuisarts \|

**Home** (`home`) \| ID \| Title (EN) \| Acute \| Main sources \| \|---\|---\|---\|---\| \| `power-outage` \| Power outage \| no \| Denk Vooruit \| \| `gas-smell` \| You smell gas \| yes \| Denk Vooruit, network operators' guidance \| \| `house-fire` \| Fire in the house \| yes \| Brandweer Nederland \| \| `flooding` \| Flooding \| conditional \| Denk Vooruit \| \| `carbon-monoxide` \| Carbon monoxide \| yes \| Brandweer Nederland \|

**Outdoors** (`outdoors`) \| ID \| Title (EN) \| Acute \| Main sources \| \|---\|---\|---\|---\| \| `hypothermia` \| Hypothermia \| yes \| Rode Kruis \| \| `heat-illness` \| Heat exhaustion and heatstroke \| yes \| Rode Kruis, Thuisarts \| \| `thunderstorm` \| Caught in a thunderstorm \| conditional \| KNMI, Denk Vooruit \| \| `traffic-accident` \| Traffic accident \| yes \| Rode Kruis \| \| `missing-person` \| Someone is missing \| conditional \| Politie \|

**Survival** (`survival`) \| ID \| Title (EN) \| Acute \| Main sources \| \|---\|---\|---\|---\| \| `fire-making` \| Making a fire \| no \| Scouting Nederland / general outdoor literature \| \| `shelter` \| Building a shelter \| no \| Scouting Nederland / general outdoor literature \| \| `water` \| Finding and purifying water \| no \| Rode Kruis, RIVM (boiling advice) \| \| `navigation` \| Finding direction without a compass \| no \| General outdoor literature \| \| `signalling` \| Signalling for rescue \| no \| International distress signals (SOS, ground-to-air) \|

For survival cards that rely on general outdoor knowledge, cite the best available reputable source. If none can be cited, keep the content conservative and record it in `docs/CONTENT_REVIEW.md`.

**Preparedness** (`preparedness`)

- Checklists: `kit-home`, `kit-car`
- Info cards: `important-numbers`, `nl-alert`, `siren`

### 5.2 Content file format

One JSON file per category per language:

```
app/src/main/assets/content/
├── nl/
│   ├── first-aid.json
│   ├── children.json
│   ├── home.json
│   ├── outdoors.json
│   ├── survival.json
│   └── preparedness.json
└── en/
    └── (same files)
```

Card schema:

```
{
  "id": "burns",
  "category": "first-aid",
  "title": "Burns",
  "summary": "Cool the burn with lukewarm water for 10 minutes.",
  "acute": true,
  "keywords": ["burn", "scald", "hot water", "fire"],
  "toolShortcut": null,
  "steps": [
    {
      "title": "Call 112 for serious burns",
      "body": "…",
      "warning": "Do not use ice or ice-cold water."
    }
  ],
  "sources": [
    { "name": "Brandwondenstichting", "url": "https://…" }
  ],
  "lastReviewed": "2026-11-14"
}
```

Checklist schema:

```
{
  "id": "kit-home",
  "title": "Home emergency kit",
  "items": [
    { "id": "water", "text": "Drinking water: 3 litres per person per day, for 3 days" }
  ],
  "sources": [ { "name": "Denk Vooruit", "url": "https://…" } ]
}
```

`toolShortcut` is one of `null`, `"location"`, `"cpr-metronome"`, `"flashlight"`.

### 5.3 Content quality checks (automated)

A unit test must verify that:

- Every card ID in `nl` exists in `en` and vice versa.
- Each card has the same number of steps in both languages.
- Every card has at least one source with a non-empty name and URL.
- Every card marked `acute: true` mentions 112 in step 1.
- No step body is longer than 60 words.
- All JSON parses without errors.

---

## 6. Look and feel

**Direction:** calm and clean. The app must feel trustworthy and quiet, not alarming. People open it when they are stressed, so it must be readable at a glance and impossible to get lost in.

### 6.1 Colors

- Material 3 with a **custom, fixed color scheme**. Dynamic color (Material You) **off**, so the app looks the same everywhere.
- **Primary:** deep teal (around `#1F5F5B`). **Secondary:** muted sand/grey-green. **Surfaces:** off-white in light theme, near-black (not pure black) in dark theme.
- **Red is reserved for the 112 button** and nothing else.
- Warning boxes use the Material `errorContainer` / `onErrorContainer` colors.
- **Light and dark theme**, following the system setting.
- All text meets **WCAG AA contrast** (4.5:1 for body text) in both themes.

### 6.2 Typography

- Default system font (Roboto); no downloaded fonts.
- Step title 24 sp, step body 20 sp, list items 18 sp, captions 14 sp minimum.
- Respect the user's font-size setting; layouts must not break at 200% font scale (scroll where needed).

### 6.3 Layout and interaction

- Generous spacing: 16–24 dp margins.
- All primary touch targets **at least 56 dp**, other touch targets at least 48 dp.
- Rounded cards (Material 3 default shapes), flat, no heavy shadows.
- Icons: Material Symbols (bundled vector drawables, no downloads).
- Edge-to-edge layout with correct insets.
- Predictive back supported.
- No animations longer than 300 ms. Respect "Remove animations" in accessibility settings.

### 6.4 Accessibility

- Every icon and button has a content description in both languages.
- Works fully with TalkBack. Step cards announce "Step X of Y".
- Nothing relies on color alone (the 112 button also has text and an icon).

### 6.5 App icon

A simple, original vector icon: a stylized lantern or flame shape inside a rounded square, in the primary teal with an off-white symbol. Adaptive icon with monochrome variant (themed icons). No third-party artwork.

---

## 7. Project structure

```
Fallback/
├── FALLBACK.md
├── README.md
├── LICENSE                     (GPL-3.0-or-later, full text)
├── CHANGELOG.md
├── .gitignore                  (includes keystore files and keystore.properties)
├── docs/
│   ├── MANUAL.md               (user manual, English)
│   ├── SOURCES.md              (all content sources, per card)
│   ├── CONTENT_REVIEW.md       (content that needs human review)
│   └── screenshots/
├── gradle/libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── assets/content/{nl,en}/*.json
        │   ├── res/values/strings.xml        (English, default)
        │   ├── res/values-nl/strings.xml     (Dutch)
        │   └── java/io/github/<user>/fallback/
        │       ├── MainActivity.kt
        │       ├── FallbackApp.kt            (Application + AppContainer)
        │       ├── content/   (models, ContentRepository, JSON loading, search)
        │       ├── data/      (ChecklistRepository, DataStore)
        │       ├── tools/     (location, metronome, torch/SOS logic)
        │       ├── navigation/
        │       └── ui/
        │           ├── theme/
        │           ├── components/  (EmergencyCallButton, StepPager, WarningBox, …)
        │           ├── home/
        │           ├── category/
        │           ├── card/
        │           ├── location/
        │           ├── metronome/
        │           ├── flashlight/
        │           ├── preparedness/
        │           ├── search/
        │           └── about/
        ├── test/          (unit tests: content checks, search, Morse timing)
        └── androidTest/   (UI tests, permission check)
```

---

## 8. Step-by-step plan

Work through the phases in order. After each phase: the project must build (`./gradlew assembleDebug`), tests must pass, and the Progress section must be updated. Commit after each phase with a clear English message.

### Phase 0 — Setup

- \[ \] Create the Android project in this folder (Empty Compose Activity template), Kotlin DSL, version catalog.
- \[ \] Set minSdk 26 and latest stable compile/target SDK.
- \[ \] Add `.gitignore` (Android default + `*.jks`, `*.keystore`, `keystore.properties`, `local.properties`).
- \[ \] Add LICENSE (GPL-3.0-or-later full text).
- \[ \] Initialise git. First commit: "Initial project setup".
- **Done when:** the empty app builds and runs on a device or emulator.

### Phase 1 — Foundation

- \[ \] Theme: colors, typography, shapes, light/dark (section 6).
- \[ \] Navigation graph with all routes (placeholder screens).
- \[ \] `EmergencyCallButton` component (ACTION\_DIAL tel:112) used in every top bar.
- \[ \] Home screen layout with quick actions and category grid (static data).
- \[ \] Manifest: no INTERNET permission. Add a test that reads the merged manifest / `PackageInfo.requestedPermissions` and fails if INTERNET, CAMERA, CALL\_PHONE or any non-allowed permission is present.
- **Done when:** you can tap through all screens and the permission test passes.

### Phase 2 — Content engine

- \[ \] Kotlin data models for cards, steps, sources and checklists.
- \[ \] `ContentRepository`: loads JSON for the current locale (nl if the device language is Dutch, en otherwise).
- \[ \] Category screen and card screen with step pager (section 4.3).
- \[ \] Keep-screen-on on card screens.
- \[ \] Add 2 sample cards (`burns`, `power-outage`) in both languages to test the flow.
- \[ \] Content quality tests (section 5.3).
- **Done when:** both sample cards display correctly in Dutch and English and all content tests pass.

### Phase 3 — Dutch content

- \[ \] Research each card against the sources in section 5.1. Use WebSearch/WebFetch on the official sites.
- \[ \] Write all Dutch cards in your own words, short steps, with sources and `lastReviewed`.
- \[ \] Record every medical card in `docs/CONTENT_REVIEW.md` with status "needs human review".
- \[ \] Record all sources per card in `docs/SOURCES.md`.
- **Done when:** all cards in section 5.1 exist in `nl` and pass the content tests (except the cross-language ones).

### Phase 4 — English content

- \[ \] Translate every Dutch card into natural English (not word-for-word). Keep IDs and step counts identical.
- \[ \] Translate `strings.xml` (all UI text).
- **Done when:** all content tests pass for both languages.

### Phase 5 — Quick tools

- \[ \] My location (section 4.4), including permission flow, GPS-off state and no-fix state.
- \[ \] CPR metronome (section 4.5). Unit-test the beat interval (110 bpm = 545 ms).
- \[ \] Flashlight \& SOS (section 4.6). Unit-test the Morse timing sequence.
- \[ \] Tool shortcuts on the related cards.
- **Done when:** all three tools work on a real device, and the torch always turns off when leaving the screen.

### Phase 6 — Preparedness

- \[ \] Checklists with DataStore persistence, progress, reset.
- \[ \] Info cards (important numbers, NL-Alert, siren).
- **Done when:** checked items survive closing and reopening the app.

### Phase 7 — Search

- \[ \] Accent- and case-insensitive search (normalise with `java.text.Normalizer`).
- \[ \] Ranking: title \> keywords \> summary \> step text.
- \[ \] Unit tests for search, including Dutch accented words.
- **Done when:** search finds every card by its title and main keywords in both languages.

### Phase 8 — First launch, About, polish

- \[ \] First-launch disclaimer (once).
- \[ \] About screen.
- \[ \] Adaptive app icon with monochrome variant.
- \[ \] Accessibility pass: TalkBack labels, 200% font scale, contrast check in both themes.
- \[ \] Empty/error states everywhere (no sensor, no torch, location denied).
- **Done when:** the app is usable with TalkBack and at 200% font size.

### Phase 9 — Verification

- \[ \] Run all unit and UI tests.
- \[ \] Inspect the merged release manifest: confirm there is no INTERNET permission. Record the result in Progress.
- \[ \] Build a release APK and check its permissions with `aapt dump permissions` (or `apkanalyzer manifest permissions`).
- \[ \] Test on a real device in airplane mode: every screen and tool must work.
- \[ \] Take screenshots (light + dark, nl + en) into `docs/screenshots/`.
- **Done when:** every check passes and is recorded.

### Phase 10 — Documentation and release

- \[ \] `README.md` (English): what Fallback is, screenshots, features, privacy promise (no internet permission, how to verify), install instructions (download APK from Releases, allow install from unknown sources), build instructions, content sources summary, disclaimer, license.
- \[ \] `docs/MANUAL.md` (English): how to use every screen and tool, with screenshots.
- \[ \] `CHANGELOG.md` with v1.0.0.
- \[ \] Release signing: generate a keystore **outside the repository**, reference it via `keystore.properties` (gitignored). Tell the owner where it is and that it must be backed up; without it the app can never be updated.
- \[ \] Build signed release APK `fallback-1.0.0.apk`. Set `versionCode 1`, `versionName "1.0.0"`.
- \[ \] Create the public GitHub repository `fallback` (description, topics: android, offline, emergency, first-aid, survival, privacy, no-internet, kotlin, jetpack-compose; license GPL-3.0).
- \[ \] Push all code.
- \[ \] Create GitHub release `v1.0.0` with the signed APK as an asset, the changelog as release notes, and the APK's SHA-256 checksum.
- **Done when:** the release page shows the APK and the README renders correctly.

---

## 9. Decision rules when the owner is not available

- Prefer the **simplest** option that satisfies this file.
- Never add permissions, network access or dependencies beyond section 2.1 and 3. If something truly needs one, stop and ask.
- **Medical/safety content:** when in doubt, leave it out and log it in `docs/CONTENT_REVIEW.md`.
- **UI details** not specified here: follow Material 3 guidelines and the calm-and-clean direction.
- **Build errors:** fix the root cause; do not silence lint errors or disable tests to get a green build.
- Log every non-trivial decision in the Decisions log below.

---

## 10. Commands

```
./gradlew assembleDebug          # debug build
./gradlew test                   # unit tests
./gradlew connectedAndroidTest   # UI tests on device/emulator
./gradlew lint                   # Android lint
./gradlew spotlessApply          # format code
./gradlew assembleRelease        # signed release APK (needs keystore.properties)
```

On Windows use `gradlew.bat` instead of `./gradlew`.

---

## 11. Decisions log

| Date | Decision | Reason |
| --- | --- | --- |
| 2026-11-14 | Name: **Fallback** | "Lantern" clashes with a well-known VPN app; Fallback had no conflicting app. |
| 2026-11-14 | License GPL-3.0-or-later, public repo | Keeps the app free; nobody can republish it with ads or trackers. |
| 2026-11-14 | No INTERNET permission | Core privacy promise; verifiable by anyone. |
| 2026-11-14 | 112 button opens the dialer (ACTION\_DIAL) | No permission needed, prevents accidental 112 calls. |
| 2026-11-14 | No emergency passport / personal data | Owner's choice. |
| 2026-11-14 | Step cards (one step per screen) | Owner's choice; readable under stress. |
| 2026-11-14 | Calm and clean Material 3 style | Owner's choice. |
| 2026-11-14 | Bilingual nl/en, follows device; GitHub text English only | Owner's choice. |
| 2026-11-14 | Quick tools: My location, CPR metronome, Flashlight \& SOS | Owner's choice. |
| 2026-11-14 | Preparedness section with checklists | Owner's choice. |
| 2026-11-14 | Package `io.github.notoriouzz.fallback` | GitHub username is notoriouzz (README §3 convention). |
| 2026-11-14 | kotlinx-serialization-json | Parse JSON content files (README §3). |
| 2026-11-14 | androidx.navigation:navigation-compose | Type-safe navigation (README §3). |
| 2026-11-14 | androidx.datastore:datastore-preferences | Checklist + first-launch state (README §3). |
| 2026-11-14 | material-icons-extended | Bundled Material Symbols, no downloads (README §6.3). |
| 2026-11-14 | Keep DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION | Auto-added by androidx.core (signature-level); not a capability permission. |
| 2026-11-14 | androidx.appcompat (AppCompatActivity) | Per-app language + night mode for the Settings screen; the standard Google-recommended approach for both. |
| 2026-11-14 | Theme (System/Light/Dark) and Language (System/NL/EN) in Settings | Owner's request for v1.1.0. Theme persisted in DataStore; language persisted via AppCompat per-app locale. |
| 2026-11-14 | New "disasters" category + 15 new cards | Owner's request to expand offline usefulness; all content paraphrased from official sources only. |
| 2026-12-19 | v1.2: all-in-one helper, bottom nav (Start/Health/Tools/More) | Owner's request: useful every day, still instant in an emergency. Spec: docs/superpowers/specs/2026-12-19-v1.2-all-in-one-design.md. |
| 2026-12-19 | "natural" category with A/B/C evidence grades | Owner asked for natural alternatives; kept evidence-based with red flags, never framed as replacing medicine. |
| 2026-12-19 | User's own numbers + family plan stored on device | Owner decision; excluded from backup via data_extraction_rules.xml / backup_rules.xml. |
| 2026-12-19 | Sensors (rotation vector, accelerometer) for compass/level | No permission needed. |
| 2026-12-19 | Project skills (ui-ux-pro-max, chrisbanes compose-*) and agents in .claude/ | Owner's request; reviewed before install, no network code. |

**Githubdecisions**

- GitHub → repo: `https://github.com/notoriouzz/fallback` (public, GPL-3.0-or-later, owner notoriouzz)

---

## 12. Progress

- \[x\] Concept and requirements agreed with owner (2026-11-14)
- \[x\] FALLBACK.md written (2026-11-14)
- \[x\] Phase 0 — Setup
- \[x\] Phase 1 — Foundation
- \[x\] Phase 2 — Content engine
- \[x\] Phase 3 — Dutch content
- \[x\] Phase 4 — English content
- \[x\] Phase 5 — Quick tools
- \[x\] Phase 6 — Preparedness
- \[x\] Phase 7 — Search
- \[x\] Phase 8 — First launch, About, polish
- \[x\] Phase 9 — Verification (unit tests pass, no INTERNET in merged manifest, device smoke test done; release APK / airplane-mode / screenshots pending)
- \[x\] Phase 10 — Documentation and release (docs written; GitHub repo, signing and release pending owner)

### v1.1.0 (2026-11-14)

- \[x\] Settings: appearance (System/Light/Dark), language (System/NL/EN), About, Ko-fi.
- \[x\] New Disasters category + 15 new cards (NL + EN) with sources.
- \[x\] Samsung startup fix: stale `nl.tartaruzz.fallback` install removed; app verified on device.
- \[x\] Signed release APK and GitHub release published.

### v1.2.0 (2026-12-19)

- \[x\] Bottom nav, new home, triage, natural & self-care (16 cards), 6 new tools, my numbers, family plan.
- \[x\] Dark-mode fix, section accent colors.
- \[x\] Unit tests pass; device test on S22+.
