# LexKraft, architecture

Single-activity Jetpack Compose app. No backend and no DI framework:
the layering is package-level and enforced by dependency direction
(UI to core/audio, never the reverse). The only network use in the app
is the user-triggered update check (`core/update`); sharing happens
only through the system share sheet or a mailto intent the learner taps.

## Layers

| Package | Owns | Rules |
|---|---|---|
| `ui/` | Screens, shared components (Blocks, Tables, DialogTable/DialogParts, Icons), theme (`Instrument`, palettes), `AppRoot` composition/routing | Talks to `LexViewModel` state and callbacks; screens may open intents, but never read assets or construct stores directly (repositories in core own both) |
| `core/content/` | `CourseModel` (the unit/leaf/block schema), `CourseRepository` (course asset decode + creator templating), `HeritageRepository` (UNESCO dataset), `VocabParsing` (vocabulary groups + finished-units form counting) | Pure Kotlin except the repositories' AssetManager reads |
| `core/coverage/` | `CoverageCurve`, `Meter`, `CefrBand`, `CoverageRepository` | Pure Kotlin, no Android imports, the unit-tested evidence engine |
| `core/progress/` | Stores over SharedPreferences: per-language progress, language, palette (+ text scale), voice (+ per-character cast), creator profile, review schedule, story choices, mission checkmarks | Every write is a synchronous `commit()`: a leaf mark, grade, choice or checkmark must survive an immediate process kill |
| `audio/` | `Speaker` (on-device TextToSpeech, per-locale voice filtering with fallback, per-character casting with pitch fallbacks) | No microphone, no permissions; TTS state is Compose snapshot state |

## State

`LexViewModel` (AndroidViewModel) holds app state: selected palette,
text scale, language, creator profile, loaded course
(`Result<CourseDoc>?`, null = loading), leaf `done` set, review
schedule, story choices, cast assignments, the reading-meter report,
and the `Speaker` (created per locale, shut down in `onCleared`).
Course parsing runs on `Dispatchers.IO` behind a defined loading
surface; failures land on a distinct load-failure screen with retry.
Derived facts (country from creator city, job/study from creator
reason) are computed properties of the profile, never stored twice.

Navigation lives in `NavState` (saveable) routed by `ui/AppRoot.kt` (MainActivity only creates the ViewModel and calls setContent): Home, Unit leaf, Meter,
Settings root plus sections, Creator, Review, Phrases, Session.
`openUnitAt` deliberately clears settings and tab destinations,
because Settings outrank units in destination priority and opening
an episode from a settings sub-page (story map, level check) must
actually navigate. System back maps onto the same stack.

## Story branching conventions

Authored markdown encodes conditional lines that the player filters
in display and in playback (including Shadow):

- `CHOICE A` / `CHOICE B` dialog rows are tappable options. Each
  `CHOICE A` starts a new group; stored keys are `scope#group`
  (legacy plain-scope keys still read as group 0).
- Lines prefixed `[1]` / `[2]` belong to that option of the current
  group and appear only once it is chosen. `[DE]` / `[AT]` / `[CH]`
  lines follow the creator-city country; `[JOB]` / `[STUDY]` lines
  follow the creator reason.
- A `[1]` / `[2]` quote in a Live leaf follows the choice stored
  for the unit's Scene leaf (group 0). With no stored choice, both
  variants show.

Pure helpers for tag parsing and visibility live next to
`DialogTable` and are pinned by `BranchLogicTest`.

## Content pipeline

```
content/german/unit-NN.md   (authored source of truth, 49 units)
content/spanish/unit-NN.md  (pilot, 1 unit)
  -> tools/build_units.py   (markdown -> per-language asset)
  -> assets/course/<language>.json
  -> CourseRepository       (strict decode; failure is a defined state)
```

`tools/check_unit_vocab.py` is the German content gate: a unit may
use only German it taught (earlier units plus its own vocabulary
section; branch tags are stripped before tokenising). It runs in CI
and as the Gradle `checkGermanContent` task, wired into `preBuild`,
so a green build means the content gate passed. `tools/build_unesco.py`
regenerates the bundled heritage dataset from the official UNESCO
XML (`assets/data/unesco.json`); coverage curves regenerate via
`tools/build_coverage_curves.py`, which independently re-derives the
audited 85%/90% gates and fails on disagreement.

## Testing

- **JVM unit tests** (67): coverage engine against audited corpus
  figures, CEFR band boundaries, bundled course asset shapes
  (German and Spanish pilot), vocab parsing/counting, store
  persistence semantics (fake SharedPreferences, including a
  commit-vs-apply regression guard), review ladder, branch-tag
  logic, German number words, palette contrast recomputation,
  inline-markdown parsing, NavState contract.
- **Instrumented tests** (13, on device): course assets load through
  the real repository; an ordered UI journey through the real
  activity (first-run gate, creator, trail, leaf done, settings,
  voice, meter, language picker, update check, rotation, recreate
  restore).
- **Lint**: 0 errors required (`lintDebug` in CI and locally).

## Build gates (local = CI)

```
python3 tools/check_unit_vocab.py
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease
./gradlew :app:connectedDebugAndroidTest   # needs a device/emulator
```

Toolchain is version-catalog pinned: AGP 8.9.1, Kotlin 2.1.10,
Compose BOM from the catalog, compileSdk/targetSdk 36, JDK 21 locally.
See `RELEASING.md` for the (owner-gated) signing/publishing steps.
