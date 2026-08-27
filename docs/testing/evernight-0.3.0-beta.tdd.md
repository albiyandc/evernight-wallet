# Evernight Wallet 0.3.0-beta TDD Evidence

## Scope

This document records the focused TDD cycle for the balance-privacy bug:
when `HIDE_CURRENT_BALANCE` is enabled, the dashboard must start hidden and a
living dashboard must observe Settings changes without changing the legacy
preference key or backup format.

No database, Room schema, migration, backup/import code, dependency version,
application identity, signing configuration, or workflow was changed by this
milestone.

## User journeys

- As a user who enabled hidden balance, I want the dashboard to start hidden so
  that my balance is not briefly exposed on the first frame.
- As a user changing the hidden-balance setting, I want an already-open
  dashboard to update immediately.
- As a user viewing a hidden balance, I want the existing temporary five-second
  reveal to remain available without changing the persisted preference.

## RED

Tests were added before the production implementation. The first targeted
compile failed for the intended missing implementation:

```text
e: SharedPrefsTest.kt:41:36 Unresolved reference 'observeBoolean'.
```

Command:

```powershell
./gradlew :shared:base:testDebugUnitTest --tests com.ivy.base.legacy.SharedPrefsTest
```

The command initially also required the already-approved local Android SDK
environment; it was rerun with Android Studio JBR 21 and the existing SDK API
34 path. No environment was installed or permanently changed.

## GREEN

The implementation adds `SharedPrefs.observeBoolean`, backed by a
`SharedPreferences` listener, and a small `BalanceVisibilityState` that keeps
persisted privacy state separate from the temporary reveal state.

| # | What is guaranteed | Test file or command | Test type | Result | Evidence |
|---|---|---|---|---|---|
| 1 | The legacy hide-balance key emits its current value and later Settings changes to existing observers. | `SharedPrefsTest.kt:observeBoolean emits stored value and subsequent preference changes` / `:shared:base:testDebugUnitTest --tests com.ivy.base.legacy.SharedPrefsTest` | unit | PASS | `BUILD SUCCESSFUL in 1m 6s` |
| 2 | A persisted hidden preference is effective before dashboard composition. | `BalanceVisibilityTest.kt:persisted hidden preference is applied before the first frame` | unit | PASS | `:feature:home:testDebugUnitTest --tests com.ivy.home.BalanceVisibilityTest` |
| 3 | Both Settings values are respected by dashboard state (`true` hides, `false` shows). | `BalanceVisibilityTest.kt:settings changes update the living dashboard state` | unit | PASS | `BUILD SUCCESSFUL in 2m 11s` |
| 4 | Temporary reveal shows the balance and restores the persisted hidden state after expiry. | `BalanceVisibilityTest.kt:temporary reveal does not change the persisted preference` | unit | PASS | `BUILD SUCCESSFUL in 2m 11s` |
| 5 | A newer privacy preference immediately overrides an active temporary reveal. | `BalanceVisibilityTest.kt:new hidden preference wins over an active temporary reveal` | unit | PASS | Final focused suite passed in `53s` |
| 6 | Cancelling preference observation unregisters its Android listener. | `SharedPrefsTest.kt:observeBoolean unregisters its listener when collection is cancelled` | unit | PASS | Final focused suite passed in `32s` |

## Implementation boundary

- `SharedPrefs.HIDE_CURRENT_BALANCE` remains unchanged.
- `HomeViewModel` reads the persisted preference synchronously for its initial
  Compose state, then observes the same preference for live updates.
- The five-second reveal is local UI state and does not write to
  `SharedPreferences`.
- Existing `ShouldHideBalanceAct` and backup serialization remain intact for
  compatibility with old app data and JSON backups.
- Version metadata is now `0.3.0-beta` with the next monotonic version code.

## Coverage and known gaps

The two targeted unit-test tasks pass. After review refinements, the final
combined `testDebugUnitTest assembleDebug` run also passes
(`BUILD SUCCESSFUL in 1m 24s`, 1,632 actionable tasks). An earlier full
run hit the pre-existing property test
`ExportCsvUseCasePropertyTest` with `UncompletedCoroutinesError`; that test
passed immediately when isolated (`BUILD SUCCESSFUL in 2m`) and the subsequent
full-suite rerun passed, so no unrelated production code was changed.

The resulting APK was inspected with Android SDK Build Tools 34.0.0:

- package: `com.albiyandc.evernightwallet.debug`
- version code: `207`
- version name: `0.3.0-beta`
- compile/target SDK: `34`
- size: `93,854,750` bytes
- SHA-256: `1469CFC6ED67EE6250A666A862C031214C9EBEB0C8B1403579A457E03FA079DF`

The repository verifier passes with
`scripts/verifyEvernightAlpha.ps1 -ExpectedVersion 0.3.0-beta`. Lint, Detekt,
screenshot tests, and instrumentation tests were not run because they are not
part of this focused bug-fix verification ladder.

The milestone was committed to its own feature branch only after the user
approved Gate 2. Manual device/emulator verification remains pending, so the
roadmap keeps `0.3.0-beta` yellow rather than marking it complete.
