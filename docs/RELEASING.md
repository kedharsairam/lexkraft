# LexKraft, releasing

Status: **0.2.1 is published:** the first production-signed release
(GitHub release `v0.2.1`, `lexkraft-0.2.1.apk` SHA-256
`800ec3a6595fbf8318f90025e3667eb4f31d455d4cff76713889712b6cba779b`).
The GitHub repo is public and CI is green on every push. Releases
from 0.2.1 onward are signed with the dedicated production keystore
at `~/.keystores/lexkraft-release.jks`
(alias `lexkraft`, cert SHA-256
`ea789bdd93425822842dbecf1ed4466448704ec7f8bc7a3fa3e8bd615748bde3`),
wired through `~/.gradle/lexkraft-signing.properties`
(both outside the repo, mode 600, never committed). Gradle applies the
signing config only when that properties file exists, so CI builds
stay unsigned and green. **Losing the keystore or its password files
means no compatible update can ever be signed again: back both files
up offline.** The earlier 0.2.0 release was signed with the previous
stable local debug key, so moving from 0.2.0 to 0.2.1 needed a clean
install (signature change); releases from 0.2.1 onward share the
production signature and update normally.

## Checklist for a preview release

1. Bump `versionCode`/`versionName` in `app/build.gradle.kts` if this
   is a new version (0.1.0 keeps versionCode 1).
2. Run every gate in `ARCHITECTURE.md` (content checker, JVM tests,
   lint, both assembles, connected tests on a real device).
3. Spot-check on device at 1.0x and 2.0x font: gate, Units, a leaf
   table, Settings, Voice.
4. Build release: `./gradlew :app:assembleRelease`. With the signing
   properties file present the APK is signed directly
   (`app-release.apk`, production cert above); without it (CI) the
   build stays unsigned. Verify with `apksigner verify --print-certs`.
   Rename the signed output to `lexkraft-<version>.apk`.
5. `sha256sum` the signed APK into `SHA256SUMS.txt`; verify the checksum
   from a clean copy before uploading.
6. Tag `vX.Y.Z`, push, create the GitHub release with the signed APK +
   checksums attached. The in-app updates link resolves with no code
   change.
7. Install the signed release APK on a device and walk the gate to
   Units to leaf flow once. Production-signed builds differ in
   signature from debug builds: the first production-signed release
   needs a clean install (uninstall first), later ones update
   normally.
8. Update the local rating record and the shared KB.

## Versioning

`versionName` is semantic (`0.1.0` today); `versionCode` is a monotonic
integer bumped on every distributed build. Content-only changes (new
units) still ship as APK updates, the whole course is in the asset.
