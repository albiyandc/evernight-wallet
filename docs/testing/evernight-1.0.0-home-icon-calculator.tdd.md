# Evernight Wallet 1.0.0 — Home and Calculator Evidence

Date: 2026-08-30

## Scope

- Add a direct Budget shortcut to the Home header without redesigning Home.
- Keep the repository's default launcher assets and exclude external artwork.
- Reduce the initial Home → Add Expense keypad hitch without changing the
  calculator's established appearance or behavior.

## User journeys

1. Open Home and tap the Budget shortcut; the Budget screen opens directly.
2. Install the app; Android uses the repository's default legacy, round,
   adaptive, and monochrome launcher assets.
3. Open the app, choose Add Expense, and enter an amount after the editor data
   is ready; the same legacy calculator is shown.

## TDD evidence

### Home Budget shortcut

- RED: `HomeBudgetShortcutTest` initially failed because
  `budgetShortcutDestination` did not exist.
- GREEN: the focused unit test passes after wiring the existing Budget screen
  destination into a legacy-style header button.
- Visual regression: Home Paparazzi Light and Dark snapshots were deliberately
  re-recorded for the new button, then `verifyPaparazziDebug` passed.

### Expense calculator startup

- RED: `AmountModalLaunchPolicyTest` initially failed because
  `shouldAutoShowAmountModal` did not exist.
- GREEN: the focused unit test passes for new/not-ready, new/ready, and existing
  transaction cases.
- Production behavior: the amount modal now waits for the ViewModel's initial
  account/category/currency data load. Calculator layout and input logic are
  unchanged.

### Launcher icon

- Main and release variants use the tracked WebP launcher resources from the
  repository baseline at every Android density.
- No external illustration or generated derivative is present in the source
  tree or intended commit.

## Verification commands and result

- Focused Home and edit-transaction unit tests: PASS.
- Home Paparazzi verification after recording intentional goldens: PASS.
- Full debug APK assembly with JBR 21 and Android SDK: PASS.

## Known verification limits

- Unit tests verify the keypad display policy, not device frame timing.
- The perceived keyboard hitch requires continued observation on the reported
  Poco X6 Pro running Android 16.
- No personal finance data is included in these tests or artifacts.
