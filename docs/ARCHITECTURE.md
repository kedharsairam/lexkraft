# LexKraft, architecture

Single-activity Jetpack Compose app. No backend and no DI framework:
the layering is package-level and enforced by dependency direction
(UI to core/audio, never the reverse). The only network use in the app
is the user-triggered update check (`core/update`).

## Layers

| Package | Owns | Rules |
|---|---|---|
| `ui/` | Screens, shared components (Blocks, Tables, DialogTable, Icons), theme (`Instrument`, `Palettes`) | Talks to `LexViewModel` state and callbacks; never touches SharedPreferences or assets directly |
| `core/content/` | `CourseModel` (the unit/leaf/block schema), `CourseRepository` (asset decode), `VocabParsing` (vocabulary groups + finished-units form counting) | Pure Kotlin except the repository's AssetManager read |
| `core/coverage/` | `CoverageCurve`, `Meter`, `CefrBand`, `CoverageRepository` | Pure Kotlin, no Android imports, the unit-tested evidence engine |
| `core/progress/` | Four stores over SharedPreferences: progress, language, palette, voice | Every write is a synchronous `commit()`, a leaf mark must survive an immediate process kill |
| `audio/` | `Speaker` (on-device TextToSpeech, per-locale voice filtering with fallback) | No microphone, no permissions; TTS state is Compose snapshot state |

## State

`LexViewModel` (AndroidViewModel) holds app state: selected palette and
language, the loaded course (`Result<CourseDoc>?`, null = loading), leaf
`done` set, the reading-meter report, and the `Speaker` (created per
locale, shut down in `onCleared`). Course parsing runs on
`Dispatchers.IO` behind a defined loading surface; failures land on a
distinct load-failure screen with retry.

Navigation and scroll state stay in the composition
(`rememberSaveable`): a sealed `Dest` (Home / Unit / Meter / Settings
section), `BackHandler` mapping system back onto the in-app stack, and
per-leaf scroll states. Process death therefore restores where the
learner was, while the ViewModel restores what they had done.

## Content pipeline

```
content/german/unit-NN.md   (authored source of truth)
  -> tools/build_units.py   (markdown -> asset)
  -> assets/course/german.json
  -> CourseRepository       (strict decode; failure is a defined state)
```

`tools/check_unit_vocab.py` is the content gate: a unit may use only
German it taught. It runs in CI and as the Gradle `checkGermanContent`
task, wired into `preBuild` and the unit-test tasks, a green build
means the content gate passed. Coverage curves regenerate via
`tools/build_coverage_curves.py`, which independently re-derives the
audited 85%/90% gates and fails on disagreement.

## Testing

- **JVM unit tests** (32): coverage engine against audited corpus
  figures, CEFR band boundaries, the bundled course asset's shape,
  vocab parsing/counting, store persistence semantics (fake
  SharedPreferences, including a commit-vs-apply regression guard),
  palette contrast recomputation, inline-markdown parsing.
- **Instrumented tests** (6, on device): course asset loads through the
  real repository; a five-step UI journey through the real activity
  (gate → Units → leaf done → Settings/palette → Voice → Meter).
- **Lint**: 0 errors required (`lintDebug` in CI and locally).

## Build gates (local = CI)

```
python3 tools/check_unit_vocab.py content/german
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease
./gradlew :app:connectedDebugAndroidTest   # needs a device/emulator
```

Toolchain is version-catalog pinned: AGP 8.9.1, Kotlin 2.1.10,
Compose BOM 2025.02.00, compileSdk/targetSdk 36, JDK 21 locally.
See `RELEASING.md` for the (owner-gated) signing/publishing steps.
