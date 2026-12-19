# Contributing to Fallback

**English** · [Nederlands](CONTRIBUTING.nl.md)

Thanks for wanting to help! Fallback is an offline Android helper app in Dutch and English.

## Ground rules
- **Offline and private:** no `INTERNET` permission, no Google Play services, Firebase, analytics, ads or accounts. Only the permissions in `FALLBACK.md` §2.1.
- **Medical and safety content is never invented.** Every card is based on official sources (see `docs/SOURCES.md`), written in your own words, and names its sources. Acute cards start with calling 112. New content goes into `docs/CONTENT_REVIEW.md` until it is reviewed.
- **Both languages:** every card exists in `app/src/main/assets/content/nl` and `/en` with the same ids and the same number of steps. Dutch is written first.
- **License:** contributions fall under the GPL-3.0-or-later (see `LICENSE`). Only reuse code with a compatible license and say where it came from.
- **New library?** Open an issue first. Only AndroidX/Jetpack and Kotlin libraries, and the merged manifest must still have no `INTERNET`.
- **Language of the repo:** code, comments, commits and docs are in English. The README and this page exist in English and Dutch; change both. Issues and pull requests are welcome in English or Dutch.

## Building
You need Android Studio (with its own JDK) and the Android SDK.
```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```
The unit tests check the content: ids and step counts match across languages, every card has a source, acute cards mention 112, and triage questions point to real cards.

Install on a connected phone:
```powershell
adb install -r app\build\outputs\apk\debug\Fallback-<version>.apk
```

## Pull requests
- One topic per pull request, with a short description of what changes for the user.
- Build, tests and lint pass.
- For content: list the source URLs you used.
