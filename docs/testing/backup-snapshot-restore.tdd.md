# Backup Snapshot Restore — TDD Evidence

## User journey

As an Evernight Wallet user, I want an older valid Ivy/Evernight backup to
replace the current wallet snapshot so that changes made after the backup do
not remain after restore.

## Evidence

| Guarantee | Test | Type | Result |
|---|---|---|---|
| A transaction created after a backup is removed when that backup is restored | `BackupDataUseCaseTest.importing an older backup restores the transaction snapshot` | Unit | PASS |
| Legacy `450-150` JSON remains importable and exportable | `BackupDataUseCaseTest.backup compatibility with 450 (150)` | Unit | PASS |
| Weekly budget data survives a backup round trip | `BackupDataUseCaseTest.weekly budget target survives backup round trip` | Unit | PASS |
| A preloaded account cache is refreshed after restore | `BackupDataUseCaseTest.restore invalidates a preloaded account cache` | Unit | PASS |
| Cache invalidation cannot be overtaken by an in-flight memo read | `RepositoryMemoTest.invalidate waits for in-flight read before clearing memo` | Unit | PASS |
| Real Room restore replacement and rollback scenarios compile for Android instrumentation | `BackupDataUseCaseAndroidTest` | Android integration | COMPILED, NOT RUN |

## RED / GREEN

RED was captured before the production change: the synthetic backup contained
117 transactions, and restoring it over one post-backup transaction left 118.

GREEN command:

```text
./gradlew :shared:data:core:testDebugUnitTest --tests com.ivy.data.backup.BackupDataUseCaseTest --no-daemon --max-workers=1 --no-configuration-cache
```

Result: `BUILD SUCCESSFUL`; four backup tests passed with zero failures.

Additional verification completed with JBR 21 and Android SDK 34:

- `:shared:data:core:compileDebugAndroidTestKotlin` — PASS
- `:app:assembleDebug` — PASS
- `git diff --check` — PASS (line-ending warnings only)

## Known gap

The Android instrumentation tests were compiled but not executed because no
ADB device was connected. Manual validation on the target Android 16 phone is
still required. Room database rows are restored atomically; Android
SharedPreferences are a separate store and are applied only after the Room
transaction commits successfully.
