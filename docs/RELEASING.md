# LexKraft, releasing

Status: **0.1.0 is published.** The GitHub repo is public and CI is
green on every push. Preview releases are signed with the stable local
debug key (the same key as development builds on this machine), so
preview APKs install and update normally. A dedicated release keystore
remains a future decision before any wide distribution; until then,
preview releases stay labelled as developer-signed.

## Checklist for a preview release

1. Bump `versionCode`/`versionName` in `app/build.gradle.kts` if this
   is a new version (0.1.0 keeps versionCode 1).
2. Run every gate in `ARCHITECTURE.md` (content checker, JVM tests,
   lint, both assembles, connected tests on a real device).
3. Spot-check on device at 1.0x and 2.0x font: gate, Units, a leaf
   table, Settings, Voice.
4. Build release: `./gradlew :app:assembleRelease`. Sign the unsigned
   APK with the stable local debug keystore (`~/.android/debug.keystore`,
   alias `androiddebugkey`) using `apksigner` from the build-tools.
   Rename the signed output to `lexkraft-<version>.apk`.
5. `sha256sum` the signed APK into `SHA256SUMS.txt`; verify the checksum
   from a clean copy before uploading.
6. Tag `vX.Y.Z`, push, create the GitHub release with the signed APK +
   checksums attached. The in-app updates link resolves with no code
   change.
7. Install the signed release APK on a device and walk the gate to
   Units to leaf flow once. The signature matches development builds,
   so it installs as an update with data preserved.
8. Update the local rating record and the shared KB.

## Versioning

`versionName` is semantic (`0.1.0` today); `versionCode` is a monotonic
integer bumped on every distributed build. Content-only changes (new
units) still ship as APK updates, the whole course is in the asset.
