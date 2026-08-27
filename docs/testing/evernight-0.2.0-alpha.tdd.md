# Evernight Wallet 0.2.0-alpha TDD Evidence

## Scope

This document records the focused red/green check and final local verification
for the fork-hardening changes in milestone `0.2.0-alpha`.

The check is intentionally static and read-only. It verifies public seams that
must be true before the APK build is accepted: fork identity, removal of
upstream Firebase integration, external release signing, disabled mutating
workflows, and user-facing fork URLs.

## RED

Command, run before the implementation changes:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\verifyEvernightAlpha.ps1
```

Result: `FAIL` (exit code `1`). The baseline failed the expected assertions for
the Evernight application identity/version, Firebase integration, external
signing configuration, disabled workflows, and fork URLs.

## GREEN

Command, run after the implementation changes:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\verifyEvernightAlpha.ps1
```

Result: `Evernight 0.2.0-alpha verification: PASS` (exit code `0`).

## Final local verification

All Gradle commands used Android Studio JBR/OpenJDK 21 and Android SDK API 34.
The temporary `Z:` drive mapping avoided the known Room/KSP path-with-spaces
limitation and was removed after each run.

- `gradlew projects`: **PASS**; root project `EvernightWallet`.
- `gradlew :feature:poll:impl:testDebugUnitTest`: **PASS**.
- `gradlew assembleDebug`: **PASS**.
- `gradlew testDebugUnitTest`: **PASS** in 6m 24s; 1072 actionable tasks.
- `gradlew :app:assembleRelease --dry-run` without signing environment variables:
  **EXPECTED FAIL** before release packaging, requiring an external
  `SIGNING_KEYSTORE_PATH`.
- `:ci-actions:base:test` and `:ci-actions:pr-description-check:test`:
  **NOT RUN / ENVIRONMENT BLOCKED** because these JVM-only modules require an
  exact JDK 17 toolchain, which is not installed locally. No JDK was installed
  or environment configuration changed; the approved Android build continues
  to use JBR 21.
- Static fork-hardening verification: **PASS**.
- `git diff --check`: **PASS**; only line-ending conversion warnings were emitted.

The generated APK was inspected with Android Build Tools 34.0.0:

- Package: `com.albiyandc.evernightwallet.debug`
- Version code: `206`
- Version name: `0.2.0-alpha`
- Label: `Evernight Wallet Debug`
- SHA-256: `15435C4FDD4335819FC0E4C4B50136B199E02612526B6080012AC7E38F6FE44A`

## Verification boundary

- No dependency versions were updated.
- No database, migration, backup format, namespace, or Kotlin package was
  changed.
- No release workflow, GitHub Actions workflow, signing key, or secret was
  executed or created.
- Dedicated lint, Detekt, screenshot-test, and instrumentation-test tasks were
  not run for this milestone. Paparazzi-backed tests that are part of
  `testDebugUnitTest` did execute successfully.
- No checkpoint commit was created because the user explicitly requested no
  commit or push during this milestone work.
