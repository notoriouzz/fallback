# Fallback design spec: all-in-one, still instant in an emergency

Status: proposal (v1.2 direction). Compose + Material 3, fixed scheme, offline, no fonts or images.
Baseline checked on device (S22+, dark mode, v1.1.0 debug); findings in section 0.

## 0. Fix first (seen on device)

1. **Dark mode: black text on grey.** No root `Surface`, so title, section headers, settings icon and
   the whole disclaimer render `#000` on the window's `#303030`. Wrap the `NavHost` in
   `Surface(color = colorScheme.background)` and set `windowBackground` to `#111312` in `themes.xml`.
2. **Cards are purple-grey** (`#33333A`): `surfaceContainer*` tokens are not defined, so M3 baseline
   is used. Define them (section 2).
3. The first-aid content is 2 taps deep and below the fold. Section 1 fixes this.

## 1. Home ("Start")

Rule: the top 40% of the first screen is emergency-only. Everything else is calm and grouped.

```
┌──────────────────────────────────────┐
│ Fallback                ⚙  [📞 Bel 112]│  top bar, 112 = only red, ≥56dp
├──────────────────────────────────────┤
│ 🔍 Zoek: brandwond, stroomuitval…     │  56dp
│ NOOD                                  │  label, amber accent
│ ┌───────────────┐ ┌───────────────┐  │
│ │ ♥ Reanimeren  │ │ ≋ Verslikking │  │  2×2, 96dp high, 20sp bold
│ └───────────────┘ └───────────────┘  │
│ ┌───────────────┐ ┌───────────────┐  │
│ │ 💧 Ernstige   │ │ ⛀ Bewusteloos │  │
│ │    bloeding   │ │               │  │
│ └───────────────┘ └───────────────┘  │
│ ┌──────────────────────────────────┐ │
│ │ ? Wat is er aan de hand?       → │ │  triage, 64dp, outlined amber
│ └──────────────────────────────────┘ │
│ TOOLS                       Alles →  │  blue accent
│ [Locatie][CPR-tel][Zaklamp][Kompas]  │  4 per row, 88dp, icon+label
│ [Koelen ][SOS-geluid][Ademen][Voorraad]│
│ GEZONDHEID & NATUURLIJK     Alles →  │  sage accent
│ ‹ Slaap ›‹ Stress ›‹ Hoofdpijn ›‹ Keel ›│  horizontal chips → remedy cards
│ CATEGORIEËN                          │  teal (existing grid, 2 col)
│ VOORBEREID                            │  sand accent
│ ▓▓▓▓▓▓░░░░ Noodpakket 6/10  →        │  progress from DataStore
├──────────────────────────────────────┤
│  ⌂ Start   ♡ Gezondheid  🛠 Tools  ⋯ Meer│  bottom nav, 80dp
└──────────────────────────────────────┘
```

- Emergency tiles: `noodContainer` fill, `onNoodContainer` text, 24dp icon left of label, 12dp gap,
  radius 16dp. Tap opens the card at step 1 (Call 112 step). No subtitles; one word or two.
- At 200% font scale the 2×2 grid becomes 1 column; tiles grow in height, never truncate.
- Section label: 14sp, medium, all caps, accent color, plus 4×16dp accent bar on the left.
  Not color alone: every section has its label text.
- **Bottom nav: yes, 4 items.** Start / Gezondheid / Tools / Meer (Meer = categories,
  Voorbereid, settings, about). It makes the everyday part discoverable without pushing the
  emergency strip down. Rules: the bottom nav is **hidden on cards and tool screens** (full focus,
  big Next button sits where the nav was). The `Bel 112` top bar stays on every screen, including
  tabs. Re-tapping Start scrolls to top.

## 2. Color tokens

Red `#C62828` is only for 112. Warnings keep `errorContainer` (pink, not red-on-white).
Contrast is the WCAG ratio, computed (script in scratchpad). Everything passes AA (≥4.5:1).

### Base (keep existing, add containers)

| Token | Light | Dark |
|---|---|---|
| background / surface | `#FBFDF9` | `#111312` |
| onBackground | `#191C1B` (16.8:1) | `#E2E3E0` (14.5:1) |
| surfaceContainerLow | `#F4F7F3` | `#191C1B` |
| surfaceContainer (cards) | `#EEF2EE` | `#1D201F` |
| surfaceContainerHigh | `#E8ECE8` | `#272B29` |
| onSurfaceVariant on card | `#404944` (8.2:1) | `#C0C9C1` (9.7:1) |
| primary teal / onPrimary | `#1F5F5B`/`#FFF` (7.4:1) | `#7FD1C5`/`#00332F` (7.8:1) |
| Emergency 112 / white | `#C62828`/`#FFF` (5.6:1) | same (5.6:1) |

### Section accents (one per section)

`accent` is for icons/labels on background; `container/onContainer` for tiles.

| Section | Light accent (on bg) | Light container / on | Dark accent (on bg) | Dark container / on |
|---|---|---|---|---|
| Nood (amber) | `#8A4B00` (6.7) | `#FFE3C2` / `#4A2500` (10.9) | `#FFB870` (11.0) | `#5A3200` / `#FFDDB8` (8.6) |
| Tools (blue) | `#2F5D8A` (6.7) | `#D6E4F5` / `#0F2B47` (11.2) | `#9CC3EC` (10.2) | `#1C3A5A` / `#D6E4F5` (9.0) |
| Gezondheid (sage) | `#3F6B3A` (6.1) | `#DCEBD3` / `#15301A` (11.5) | `#A5D29A` (10.9) | `#25432A` / `#D2EBC8` (8.6) |
| Categorieën (teal) | `#1F5F5B` (7.2) | `#B2DFDB` / `#00332F` (9.6) | `#7FD1C5` | `#004B46` / `#9CF0E4` (7.6) |
| Voorbereid (sand) | `#7A5C2E` (6.0) | `#EFE3CC` / `#3A2A0E` (10.9) | `#E2C48F` (11.1) | `#4A3A1C` / `#F2E2C4` (8.6) |

Evidence badges (white text, both themes): A `#1E6B3A` (6.5), B `#2F5D8A` (6.9), C `#5F6368` (6.1).
Red-flag box: `errorContainer`/`onErrorContainer`, light 13.3:1, dark 7.2:1.

Implement as a `FallbackColors` data class in `CompositionLocal` next to `MaterialTheme`
(M3 has no slot for five accents). Amber is "attention", not "danger": it must never be used on 112.

## 3. Interactive screens

Shared: bottom nav hidden, screen kept on (existing `FLAG_KEEP_SCREEN_ON` pattern), primary button
≥56dp full width at the bottom, haptic tick on state change, TalkBack live region for changing values.
Animations beyond 300ms below are *content* (a timer, a breath); with "Remove animations" on, show
the same state as text and stepwise size changes.

**Triage "Wat is er aan de hand?"** One question per screen, 24sp. Two buttons stacked, 72dp each:
`Ja` (filled, nood amber) and `Nee` (outlined). Top: step dots + "Terug" text button. First
question is always "Reageert de persoon niet en ademt niet normaal?" → Ja = Reanimeren card.
Leaves open a card, never free text advice. Tree lives in JSON (`triage.json`, nl/en), sourced like
cards and listed in `CONTENT_REVIEW.md`. Max depth 4. A persistent bottom row: "Weet ik niet → Bel 112".

**Breathing coach.** Segmented button: `Box 4-4-4-4` / `4-7-8`. Centre: circle, 120dp→240dp,
`healthContainer` fill with 4dp `healthAccent` ring. Phase text in the circle (28sp: "Adem in",
"Vasthouden", "Adem uit") plus seconds countdown (48sp). Box: scale up 4s, hold 4s, down 4s, hold 4s.
4-7-8: up 4s, hold 7s, down 8s. `animateFloatAsState` with `LinearEasing`, `tween(phaseMs)`. Haptic on
each phase change so it works eyes-closed. Rounds counter; stop after 4 rounds for 4-7-8 by default.
Small note: "Duizelig? Stop en adem normaal." Gezondheid section, not Nood.

**Compass.** `TYPE_ROTATION_VECTOR` (fallback accelerometer+magnetometer), no permission. Dial 280dp,
rotated by `-azimuth` with a low-pass filter (alpha 0.15). Fixed top marker; heading as
`247° ZW` in 40sp. If accuracy is `LOW/UNRELIABLE`: banner "Kalibreer: beweeg je telefoon in een
8-vorm" with `ScreenRotation` icon. Label "magnetisch noorden". Hide if the device has no sensor.

**Burn-cooling timer (20 min).** Large ring progress 260dp, `toolsAccent`; time `mm:ss` 56sp.
Top line (24sp): "Koel met lauw stromend water". Haptic + sound at 10:00 ("10 minuten gedaan") and
20:00. Buttons: `Start`/`Pauze` (filled) and `Reset` (outlined). Keeps running when screen locks
(foreground notification is out of scope: keep-screen-on is enough). Link from the burn card step.

**SOS whistle / siren.** Two 120dp toggle tiles: `Fluit` (3kHz blasts, 6 per minute, the alpine
distress rhythm) and `Sirene` (sweep 600–1400Hz). `AudioTrack` generated tone, no permission, no
file. State shown as text "Speelt af" + pulsing outline (not color only). Warning line: "Houd de
telefoon niet tegen je oor." Combine button: "+ Zaklamp SOS" starts the existing flashlight SOS.

**Supplies calculator.** Two steppers (− value +, 56dp buttons): Personen (1–12), Dagen (default 3,
1–14), optional Huisdieren. Result cards in `prepContainer`: Water `= personen × dagen × 3 L`
(Denk Vooruit figure; verify in review), Food "x dagen houdbaar eten", plus checklist link
"Zet in mijn noodpakket" (writes to existing DataStore checklist). Numbers 32sp; units 18sp.

**Natural remedy card.**
```
┌──────────────────────────────────────┐
│ ← Gemberthee bij misselijkheid        │
│ [A  Goed onderzocht]  [Spa] Zelfzorg  │  badge 32dp, letter + word
│ Wat: …            Hoe: 1. … 2. …      │  20sp steps
│ Let op: zwanger, bloedverdunners …    │  outlined box
│ ┌ ⚑ Ga naar huisarts of 112 als ─────┐│  errorContainer, always present
│ │ • … • …                            ││
│ └────────────────────────────────────┘│
│ Bronnen: Thuisarts.nl …               │
└──────────────────────────────────────┘
```
Badge always shows letter **and** word: A = goed onderzocht, B = enig bewijs, C = traditie/weinig
bewijs. Red-flag box is mandatory and placed above the fold on phones. Never on Nood tiles; never
phrased as "instead of medicine". Sources required like every card.

## 4. Icons (material-icons-extended, `Icons.Filled.*`)

| Use | Icon |
|---|---|
| Reanimeren | `MonitorHeart` |
| Verslikking | `Air` |
| Ernstige bloeding | `Bloodtype` |
| Bewusteloos | `AirlineSeatFlat` |
| Triage | `Quiz` |
| 112 | `Call` |
| Locatie / CPR / Zaklamp | `MyLocation` / `MonitorHeart` / `FlashlightOn` |
| Kompas | `Explore` |
| Koeltimer | `Timer` |
| SOS-geluid | `Campaign` |
| Ademhaling | `SelfImprovement` |
| Voorraad | `Calculate` |
| Gezondheid & natuurlijk | `Spa` |
| Evidence / red flag | `Verified` / `Flag` |
| Voorbereid | `Inventory2` |
| Nav: Start / Gezondheid / Tools / Meer | `Home` / `Spa` / `Handyman` / `Apps` |
| Calibrate | `ScreenRotation` |

Icons are 24dp in tiles and 28dp in the nav, always next to a text label, `contentDescription = null`
when the label is beside them (no double TalkBack read).
