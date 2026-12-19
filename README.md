# LexKraft

An offline language course app that shows your real reading level as a measured percentage, not XP.

German ships today with 24 of its 60 units. The other nineteen languages follow as their courses are finished and checked.

**One permission.** INTERNET is used only when you tap Check for updates. No microphone, no accounts. All course content ships in the APK and works fully offline.

<p align="center">
  <a href="https://github.com/kedharsairam/lexkraft/releases/latest"><img src="https://img.shields.io/github/v/release/kedharsairam/lexkraft?style=for-the-badge&label=Download" alt="Download APK"></a>
  <img src="https://img.shields.io/badge/License-MIT-green?style=for-the-badge" alt="MIT License">
  <img src="https://img.shields.io/badge/Permissions-INTERNET%20only-blue?style=for-the-badge" alt="INTERNET only">
</p>

---

## What it does

**Course.** Eight leaves per unit (Sound, Text, Notice, Drill, Speak, Write, Listen, Use), studied in order along a trail of stations. Answers are revealed, not auto-checked.

**Reading meter.** Finished units are priced against a measured frequency curve (19 languages from OpenSubtitles 2018) and shown as a coverage percentage with CEFR gates. The meter screen states its method, including the frequency-order assumption.

**Synthetic voice.** The device text-to-speech voice reads words and dialogue. It is labelled synthetic everywhere, and no recordings ship.

**Honest limits.** Speaking is rehearsed, not assessed (there is no microphone permission). Listening uses the synthetic voice, so it is not training against real speech. The app therefore cannot prepare you for a B2 certificate: exam boards score four skills separately.

**Per-language progress.** Switching language in Settings keeps each language's progress separate and saved on this device, ready to resume later.

## Privacy

No accounts, analytics, ads or trackers. The one permission, INTERNET, is used only for the user-triggered update check in Settings. The course works fully offline. Progress and settings live in app-private storage with backup disabled.

---

## Tech

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Content | Markdown units in `content/german/`, built to a JSON asset by `tools/build_units.py` |
| Meter | Pure-Kotlin coverage engine with audited 85% and 90% gates |
| Tests | JUnit unit tests plus on-device instrumented tests |

<details>
<summary><strong>Build from source</strong></summary>

```bash
python3 tools/build_units.py                       # unit markdown -> german.json
python3 tools/check_unit_vocab.py content/german   # content gate: taught words only
./gradlew :app:testDebugUnitTest                   # unit tests
./gradlew :app:lintDebug                           # lint (0 errors required)
./gradlew :app:assembleDebug                       # debug APK
./gradlew :app:assembleRelease                     # release APK (unsigned until signed locally)
./gradlew :app:connectedDebugAndroidTest           # on-device tests (needs a device or emulator)
```

Requires JDK 21 and Android SDK 36. The content gate also runs inside every Gradle build and in CI, so a green build means the units still pass it.

Regenerate the coverage curves with `tools/build_coverage_curves.py <raw-frequency-dir> app/src/main/assets/coverage`. Architecture and state notes are in `docs/ARCHITECTURE.md`; the release checklist is in `docs/RELEASING.md`.

</details>

## Design

A winding trail of stations with a progress ring and squashy gradient buttons. Dialogue renders as chat bubbles; coverage figures stay measured numbers, never badges. No mascots, streaks or confetti.

Colour is a setting: four dark colourways (Mesh default, Aurora Plum, Ember, Glacier) in Settings, applied instantly and stored on-device only.

## Support

If you enjoy LexKraft, buy me a coffee:

<p align="center">
  <a href="https://buymeacoffee.com/kedhartech"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" width="182"></a>
</p>

## Licence

Code and course content: MIT (see `LICENSE`). Data attributions (Wiktionary, Wikipedia, Tatoeba, OpenSubtitles, Material Icons and their licences) are listed in the app under Settings, Licences.
