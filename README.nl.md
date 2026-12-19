<p align="center">
  <img src="docs/logo.svg" width="120" alt="Fallback-logo">
</p>

<h1 align="center">Fallback</h1>

<p align="center"><b>Je offline alles-in-één hulpmiddel: direct hulp bij nood, handige tools en zelfzorg voor elke dag. Geen internet nodig.</b></p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/Licentie-GPL--3.0--or--later-blue" alt="Licentie: GPL-3.0-or-later"></a>
  <a href="#installeren"><img src="https://img.shields.io/badge/Platform-Android%208%2B-3DDC84" alt="Platform: Android 8 of nieuwer"></a>
  <a href="app/src/main/java/io/github/notoriouzz/fallback"><img src="https://img.shields.io/badge/Taal-Kotlin-7F52FF" alt="Taal: Kotlin"></a>
  <a href="#privacy"><img src="https://img.shields.io/badge/Internettoegang-geen-1F5F5B" alt="Geen internettoegang"></a>
  <a href="https://github.com/notoriouzz/fallback/releases/latest/download/Fallback.apk"><img src="https://img.shields.io/badge/Download-APK-2EE6C8" alt="Download de APK"></a>
</p>

<p align="center"><a href="README.md">English</a> · <b>Nederlands</b></p>

---

> **Goed om te weten:** de app is in het Nederlands en het Engels. Hij is gemaakt voor Nederland (112, Nederlandse bronnen), maar het meeste werkt overal in Europa.

## Functies

**Eerst de nood**
- **Vier grote tegels** op het startscherm: Reanimeren, Verslikking, Ernstige bloeding, Bewusteloos.
- **"Wat is er aan de hand?"** Grote ja/nee-vragen die de juiste kaart openen. "Twijfel? Bel 112" staat er altijd bij.
- **Stap-voor-stap-kaarten** voor EHBO, kinderen, thuis, buiten, overleven en rampen. Wanneer je 112 belt, staat altijd bovenaan de kaart.
- **Rode 112-knop** op elk scherm. Die opent de telefoon met 112 ingevuld en belt nooit zelf.

**Gezondheid & natuurlijk**
- **16 zelfzorgkaarten** voor dagelijkse klachten, ook zonder medicijnen: hoofdpijn, verkoudheid, hoest, keelpijn, koorts, misselijkheid, diarree, verstopping, maagzuur, slapen, stress, spierpijn, menstruatiepijn, insectenbeten, zonnebrand en lichte brandwonden.
- **Bewijsbadge** per middel: **A** goed onderzocht, **B** enig bewijs, **C** traditie, weinig bewijs.
- **Wanneer naar de dokter** staat altijd voorop. Dit vervangt nooit voorgeschreven medicijnen.
- **Adem-coach** met een rustige bewegende cirkel (box 4-4-4-4 en 4-7-8) en een trilling bij elke fase.

**Tools**
- **Mijn locatie**: GPS-coördinaten om voor te lezen aan de meldkamer.
- **Reanimatie-metronoom**: 100–120 slagen per minuut met teller.
- **Zaklamp & SOS**: lamp, morse-SOS en schermlicht.
- **SOS-geluid**: een hard morse-SOS of sirene, door de app zelf gemaakt.
- **Kompas** en **waterpas**: met de sensoren van je telefoon, zonder toestemming.
- **Koeltimer brandwond**: 10 minuten met een signaal.
- **Voorraad-rekenhulp**: personen × dagen → liters water en eten.

**Voorbereid**
- **Noodpakket-checklists** voor thuis en de auto, voortgang wordt bewaard.
- **Mijn nummers**: officiële nummers plus je eigen, met één tik bellen.
- **Noodplan gezin**: verzamelplekken, contactpersonen, wie de kinderen ophaalt. **Deel het als afbeelding** met je huisgenoten.
- **Goed om te weten**: NL-Alert, de sirenetest en belangrijke nummers.

Elke medische kaart noemt de officiële bronnen (Rode Kruis, NRR, Thuisarts, Brandwondenstichting, Denk Vooruit en meer). Fallback vervangt geen EHBO-cursus.

## Schermafbeeldingen

| Start | Wat is er aan de hand? | Gezondheid | Kaart |
|---|---|---|---|
| <img src="screenshots/start.png" width="200" alt="Startscherm"> | <img src="screenshots/wegwijzer.png" width="200" alt="Wat is er aan de hand"> | <img src="screenshots/gezondheid.png" width="200" alt="Gezondheid"> | <img src="screenshots/kaart.png" width="200" alt="Kaart natuurlijk middel"> |

| Adem-coach | Tools |
|---|---|
| <img src="screenshots/adem-coach.png" width="200" alt="Adem-coach"> | <img src="screenshots/tools.png" width="200" alt="Tools"> |

## Installeren

**Je hebt nodig:** een telefoon met Android 8 of nieuwer. Fallback is getest op een Galaxy S22+.

### Optie 1: direct op je telefoon (aanbevolen)

1. Tik op je telefoon bovenaan deze pagina op **Download**. Je kunt ook de [nieuwste release](https://github.com/notoriouzz/fallback/releases/latest) openen en **Fallback.apk** kiezen.
2. Open het bestand. Vraagt Android of je apps van deze bron wilt toestaan, sta het dan één keer toe. Waarschuwt Google Play Protect voor een onbekende app, tik dan op **Meer details → Toch installeren**. Dat zie je omdat de app niet uit de Play Store komt.
3. Open **Fallback**. Doe dat nu, niet pas bij nood, zodat je weet waar alles staat.

### Optie 2: via een computer

Zet USB-foutopsporing aan op je telefoon, sluit hem aan en installeer de gedownloade APK met [adb](https://developer.android.com/tools/adb):

```powershell
adb install -r Fallback.apk
```

### Optie 3: zelf bouwen

Je hebt [Android Studio](https://developer.android.com/studio) nodig. Download deze repository en voer in de projectmap uit:

```powershell
.\gradlew.bat assembleDebug
```

Op macOS of Linux gebruik je `./gradlew`. Een zelfgebouwde app heeft een andere handtekening dan de download, dus je kunt de een niet over de ander installeren.

### Bijwerken

Download de nieuwe versie en installeer hem over de oude. Je checklists, nummers en noodplan blijven bewaard.

## Privacy

- **Geen internettoegang.** De app kan uit zichzelf niets versturen. Controleer het zelf: `aapt dump permissions Fallback.apk`.
- Geen account, geen reclame, geen tracking, geen Google Play-services. Werkt op Android zonder Google (LineageOS, /e/OS, GrapheneOS).
- Je locatie wordt alleen gebruikt op het scherm **Mijn locatie**, en pas als je dat toestaat.
- Je eigen nummers en noodplan blijven op je telefoon en zitten niet in Android-back-ups. Delen gebeurt alleen als je op **Delen als afbeelding** tikt.

## Hoe Fallback gemaakt is

Fallback is gebouwd met hulp van een AI-codeerassistent (Claude). Ik heb de app ontworpen, de code nagekeken, elk scherm op mijn eigen telefoon getest en alle medische inhoud gecontroleerd met de officiële bronnen die op elke kaart staan. Hoe ver het nakijken van de inhoud is, staat in [docs/CONTENT_REVIEW.md](docs/CONTENT_REVIEW.md).

## Steunen en meebouwen

Vind je de app handig? Trakteer me op een koffie via [Ko-fi](https://ko-fi.com/tartaruzz). Werkt er iets niet, of kan een kaart beter? Open een issue in deze repository. Wil je meebouwen? Lees [CONTRIBUTING.nl.md](CONTRIBUTING.nl.md).

## Licentie

© 2026 Notoriouzz. Fallback is volledig open source onder de [GNU General Public License v3.0 of later](LICENSE).

- Je mag de app **gebruiken, bestuderen, aanpassen en delen**, gratis en voor elk doel.
- Deel je een aangepaste versie, dan **moet die ook open source zijn** onder de GPL-3.0-or-later, **met de broncode erbij**. Niemand kan van Fallback een gesloten app met reclame of trackers maken.

Fallback vervangt **geen** EHBO-cursus en is **geen** medisch advies. Bel bij levensgevaar altijd **112**.
