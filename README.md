# LexKraft

A language app that tells you the truth about your level.

**The claim.** A1 to B2 in reading, writing, grammar and vocabulary, with a synthetic pronunciation reference. German ships today with 24 of its 60 units; the other nineteen languages follow as their courses are finished and checked. Zero permissions, fully offline, no accounts, no gamification.

**The non-claims, stated as plainly as the claim.**

- Listening practice in the leaves uses the device's **synthetic voice**, which is cleaner than a person in a station; it is not a test against real speech, and no human recordings ship.
- Speaking is **rehearsed, not assessed**. This build has no microphone permission and no speech assessment; the speaking leaf says so on screen.
- Therefore it **cannot** prepare you for a B2 certificate. Goethe, DELE, DELF and Cambridge all score four skills separately and none lets reading compensate for a failed listening or speaking paper.
- What it *does* deliver is real: at completion you can read a newspaper, a novel or a contract in the target language, and your later conversation phase is months instead of years.

If a future version changes any of that, this section changes with it.

---

## The idea

Most language apps show a path. This one shows a number.

Vocabulary follows Zipf's law: a small number of forms account for a large share of everything said. In Spanish the top ~2,700 forms cover 85% of real speech; the top ~5,400 cover 90%. Those are the B1 and B2 comprehension gates.

So learning is not collecting words, it is **buying percentages**, and the percentage is measurable. The home screen is one figure: how much of everyday vocabulary the learner's known-form set covers, with the four CEFR gates drawn beneath it.

Two things follow that no consumer app does:

1. **A real progress figure** instead of XP. The reading meter prices finished units against the measured curve and shows what the next form is worth (e.g. `+0.09%`); the method, including its frequency-order assumption, is stated on the meter screen itself.
2. **Per-language level budgets.** B1 costs ~754 forms in Vietnamese, ~2,702 in Spanish and ~12,425 in Korean. A single global "2,000 words = B1" ladder would be wrong by 16× somewhere. Coverage is the only level measure that transfers across languages.

## Status

Version 0.1.0, in development. What exists today:

| | |
|---|---|
| Coverage engine | Done. Pure Kotlin, no Android imports, fully unit tested. |
| Measured curves | 19 languages, from OpenSubtitles 2018 (50k types each). |
| Meter screen | Done: priced from the vocabulary of units with all eight leaves finished, against the measured curve. Reached from the Units trail. |
| Curriculum | Unit architecture authored (8 leaves/unit). |
| Content | German units 1-24 authored (`content/german/`, stations A1 and A2 complete; Use leaves from unit 16), sources in the shared KB; vocabulary checker `tools/check_unit_vocab.py` passes. |
| Plate screen | Built: Home (unit list + 8-leaf progress), 8-leaf unit player, Words screen; synthetic-voice playback via device TTS; answers revealed, not auto-checked. `tools/build_units.py` generates the asset from the markdown. |

## The data is the product, so it is re-derivable

`tools/build_coverage_curves.py` regenerates every curve from raw frequency lists and **re-derives the audited 85% and 90% gates independently**, failing the build if they disagree by more than 5%. It currently reproduces all 18 audited figures exactly.

Two filters matter and both were found by that self-check rather than by reading the code:

- **Tokens with no alphabetic character are dropped.** Omitting this shifts the 85% gate by ~3.5% for Arabic, Persian, Hindi and Japanese, where punctuation and digits are common in subtitle data.
- **Types are re-sorted by descending count.** Ties and file ordering otherwise change the head of the curve, which is where the mass is.

Confidence is recorded per language rather than assumed:

| Grade | Threshold | Languages |
|---|---|---|
| A | ≥ 50M tokens | spa, por, srp, ita, tur, ara, deu, rus, cmn, fra, ind, eng |
| B | 5M-50M | fas, vie, kor |
| C | < 5M | jpn, tha, hin, tam |

Grade C means the curve is a weak estimate. The app says so on screen rather than presenting a weak number as a strong one.

## Design: "Aurora Path × Retro Pop" (locked 2026-12-16)

The course is a winding trail: unit stations beside a progress rail, a progress ring, and
squashy gradient buttons. Dialogue renders as chat bubbles; coverage figures stay measured
numbers, never badges. No mascots, no streaks, no confetti.

Colour is a setting, not a skin: four dark palettes (Mesh default, Aurora Plum, Ember,
Glacier) live inline in Settings → Appearance and apply instantly, stored on-device only. Details and
tokens: `design/LOCKED-design-2026-12-16.md`; the exploration that led here (20 variants +
colourway lab) is `design/variants-2026-12-16.html`.

It also scales to twenty languages for free: there is nothing to illustrate.

## Build

```bash
python3 tools/build_units.py                 # unit markdown -> app/src/main/assets/course/german.json
python3 tools/check_unit_vocab.py content/german   # content gate: units use only taught words
./gradlew :app:testDebugUnitTest             # 42 JVM unit tests
./gradlew :app:lintDebug                     # lint (0 errors required)
./gradlew :app:assembleDebug                 # APK, no permissions in it
./gradlew :app:connectedDebugAndroidTest     # on-device tests (needs a connected device/emulator)
```

Requires JDK 17+ (built on 21) and Android SDK 36.

## Working on it

The content gate also runs inside every Gradle build (`checkGermanContent`, wired into `preBuild` and the unit-test tasks), so a green build means the German units still use only taught vocabulary. The same steps run in CI (`.github/workflows/android.yml`).

Course content lives in `content/german/unit-*.md` (the authored source) and ships as generated `app/src/main/assets/course/german.json`: edit the markdown, run `build_units.py`, then the checker. Progress is stored per language on-device (`lexkraft_progress_<id>`), every write commits synchronously, and language switching lives in Settings → Language. See `docs/ARCHITECTURE.md` for layers and state, and `docs/RELEASING.md` for the release checklist.

Regenerate the curves:

```bash
python3 tools/build_coverage_curves.py <raw-frequency-dir> app/src/main/assets/coverage
```

## Why there are no permissions

The manifest declares none, deliberately. All content ships in the APK; 19 curves at ~6 KB each is under 120 KB, cheaper than the code needed to handle a failed download. Progress and settings live only in app-private storage and never leave the device (`allowBackup=false` enforces this).

If that file ever grows a `<uses-permission>` line, this claim is no longer true and must change with it.

## Licence

MIT.
