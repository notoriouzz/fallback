# Meebouwen aan Fallback

[English](CONTRIBUTING.md) · **Nederlands**

Leuk dat je wilt helpen! Fallback is een offline Android-hulpapp in het Nederlands en het Engels.

## Spelregels
- **Offline en privé:** geen `INTERNET`-toestemming, geen Google Play-services, Firebase, analytics, reclame of accounts. Alleen de toestemmingen uit `FALLBACK.md` §2.1.
- **Medische en veiligheidsinformatie wordt nooit verzonnen.** Elke kaart is gebaseerd op officiële bronnen (zie `docs/SOURCES.md`), in eigen woorden geschreven en noemt zijn bronnen. Acute kaarten beginnen met 112 bellen. Nieuwe inhoud komt in `docs/CONTENT_REVIEW.md` tot hij is nagekeken.
- **Beide talen:** elke kaart staat in `app/src/main/assets/content/nl` en `/en`, met dezelfde id's en hetzelfde aantal stappen. Het Nederlands wordt eerst geschreven.
- **Licentie:** bijdragen vallen onder de GPL-3.0-or-later (zie `LICENSE`). Hergebruik alleen code met een passende licentie en vermeld waar die vandaan komt.
- **Nieuwe bibliotheek?** Open eerst een issue. Alleen AndroidX/Jetpack- en Kotlin-bibliotheken, en het samengevoegde manifest mag nog steeds geen `INTERNET` hebben.
- **Taal van de repo:** code, commentaar, commits en docs zijn in het Engels. De README en deze pagina bestaan in het Engels en het Nederlands; pas ze allebei aan. Issues en pull requests mogen in het Engels of het Nederlands.

## Bouwen
Je hebt Android Studio (met eigen JDK) en de Android SDK nodig.
```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```
De unit-tests controleren de inhoud: id's en stapaantallen kloppen tussen de talen, elke kaart heeft een bron, acute kaarten noemen 112 en de wegwijzer-vragen verwijzen naar bestaande kaarten.

Installeren op een aangesloten telefoon:
```powershell
adb install -r app\build\outputs\apk\debug\Fallback-<versie>.apk
```

## Pull requests
- Eén onderwerp per pull request, met een korte beschrijving van wat er voor de gebruiker verandert.
- Bouwen, tests en lint slagen.
- Voor inhoud: noem de bron-URL's die je gebruikt hebt.
