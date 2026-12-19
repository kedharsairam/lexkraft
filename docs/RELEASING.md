# LexKraft, releasing

Status: **not yet releasable.** Two owner decisions are outstanding and
nothing below may be faked around them:

1. **Publish the GitHub repo.** The in-app "Check for updates" row opens
   `github.com/kedharsairam/lexkraft/releases`, which 404s until the
   repo exists publicly. CI (`.github/workflows/android.yml`) also only
   runs once the repo is pushed.
2. **Signing key.** Other Kraft apps debug-sign deliberately; LexKraft
   has not decided. Until then every release APK is unsigned and
   uninstallable. A measurement-only locally-signed build was used once
   for performance numbers, those artifacts must never be distributed.

## Checklist when both decisions land

1. Bump `versionCode`/`versionName` in `app/build.gradle.kts`.
2. Run every gate in `ARCHITECTURE.md` (content checker, JVM tests,
   lint, both assembles, connected tests on a real device).
3. Spot-check on device at 1.0x and 2.0x font: gate, Units, a leaf
   table, Settings, Voice.
4. Build release: `./gradlew :app:assembleRelease`; sign with the
   release keystore (gitignored: `*.keystore`, `keystore.properties`).
5. `sha256sum` the signed APK into `SHA256SUMS.txt`; verify the checksum
   from a clean copy before uploading.
6. Tag `vX.Y.Z`, push, create the GitHub release with the signed APK +
   checksums attached. The in-app updates link then resolves with no
   code change.
7. Fresh-install the release APK on a second device/profile and walk
   the gate → Units → leaf flow once.
8. Update `docs/RATING-*.md` with a release-gate pass and the shared KB.

## Versioning

`versionName` is semantic (`0.1.0` today); `versionCode` is a monotonic
integer bumped on every distributed build. Content-only changes (new
units) still ship as APK updates, the whole course is in the asset.
