# Evernight Wallet 0.6.0-beta — Plan and Verification Evidence

## Product contract

- A monthly budget is always the parent and primary limit.
- `weeklyAmount` is an optional pacing target attached to that monthly budget;
  weekly-only budgets do not exist.
- Creating a budget captures the monthly amount and existing category/account
  filters first, then offers an optional weekly target.
- The budget card keeps the existing monthly progress and adds weekly progress
  only when `weeklyAmount` is configured.
- Weekly progress resets every Monday with no rollover. Monthly progress keeps
  the repository's existing monthly-period behavior.
- Weekly expenses use the intersection of the current local ISO week and the
  active monthly budget range, so a week crossing a monthly boundary cannot
  leak expenses between monthly periods.
- Income, transfers, and future transactions do not count. Existing account,
  category, and base-currency conversion behavior remains applicable.
- The widget is out of scope because it does not consume budget data.

## Persistence and compatibility

- Add nullable `weeklyAmount` to the stored budget contract.
- Add a forward-only Room migration from schema 130 to 131 using a nullable
  column/default `NULL`; do not backfill old rows.
- Existing rows and old JSON backups decode to `weeklyAmount = null` and retain
  their current monthly-only behavior.
- New JSON backups round-trip the optional weekly target.
- Do not use `fallbackToDestructiveMigration` and do not alter unrelated
  database, signing, application identity, workflow, or dependency surfaces.

## TDD task list

1. Add failing persistence/mapping tests proving old budgets default to no
   weekly target and new weekly values round-trip.
2. Add a failing migration test for schema 130 to 131 and a failing old-backup
   import compatibility test.
3. Add failing pure range tests for Monday boundaries, month intersections,
   timezone-local dates, and year transitions.
4. Add failing calculation tests for monthly and weekly progress, filters,
   expense-only behavior, future exclusion, and currency conversion seams.
5. Implement the minimal entity, migration, mapping, calculation, ViewModel,
   modal, and old-style UI changes required to make the tests green.
6. Add/update screenshot coverage for light/dark budget states while preserving
   the existing Ivy visual language.
7. Update version metadata, roadmap status, and a factual TDD evidence report.
8. Run focused tests, backup/migration checks available locally, Paparazzi,
   full debug unit tests, and `assembleDebug`; document any device-only gap.
9. Run Sol correctness, database/backup, security/privacy, and UI-fidelity
   review before Gate 2.

## Acceptance criteria

- A user cannot create a weekly target without a valid monthly parent amount.
- Weekly target input is optional, positive when present, and no greater than
  the monthly limit.
- Old budgets and old backups behave exactly as monthly-only budgets.
- Monthly and weekly progress are independently visible and correctly labeled.
- No private finance data, credentials, release signing material, or external
  service configuration is introduced.

## Gate 2 evidence — 28 August 2026

- Focused weekly-budget calculation and persistence compatibility tests: PASS.
- Full repository `testDebugUnitTest`: PASS (`1076` tasks; `3` executed and
  `1073` up-to-date on the final full run).
- Budget Paparazzi Light/Dark record and verification: PASS.
- Room migration instrumentation APK compilation (`assembleDebugAndroidTest`):
  PASS. The migration test has not been executed on an emulator or device.
- Application `assembleDebug`: PASS.
- Evernight APK metadata verification: PASS (`versionName 0.6.0-beta`,
  `versionCode 210`).
- Debug APK size: `93,907,130` bytes.
- Debug APK SHA-256:
  `7B33C853F1F41F2C5638241EB85C52DBAF2CC3466A5FEF4CD442B9B4BDD6358A`.
- Environment: Android Studio JBR/OpenJDK `21.0.10`, Android SDK API 34, and
  Build Tools 34.0.0.
- No dependency version, Home, widget, workflow, signing, application identity,
  namespace, credential, or external-service configuration was changed.
- No `fallbackToDestructiveMigration` was introduced. Test finance values are
  synthetic and contain no personal data.

## Gate 2 status

Automatic verification and Sol review are complete with no blocking finding.
The milestone remains **auto-verified**, not manually completed, until the user
tests the budget flow and migration `130 -> 131` is executed on an emulator or
physical device. No commit or push is included in this gate.
