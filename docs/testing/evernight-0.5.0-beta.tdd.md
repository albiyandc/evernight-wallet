# Evernight Wallet 0.5.0-beta — TDD Evidence

Status: ringkasan Accounts selesai, Home dipertahankan secara visual, review
Sol lulus, dan verifikasi penuh lokal berhasil. Tes manual belum dilakukan.

## Kontrak implementasi

- `WalletAssetBreakdownUseCase` menangkap `TimeProvider.utcNow()` sekali,
  mengambil satu snapshot transaksi bersama, membuang transaksi future-dated,
  lalu memakai snapshot current/past itu untuk saldo native tiap akun.
- Filter waktu tidak mengubah aturan `settled`; transaksi current/past tetap
  dipasok apa adanya agar sama dengan semantik current-balance legacy Home.
- `AccountsAssetBreakdown` adalah immutable presentation snapshot berbasis
  `ImmutableList`; domain map tidak diekspos ke composable Home atau Accounts.
- Mata uang native dipertahankan terpisah. Mata uang dasar diprioritaskan bila
  ada; sisanya diurutkan deterministik berdasarkan asset code.
- Home tetap memiliki satu saldo besar dari jalur `CalcWalletBalanceAct`, tanpa
  label/icon/row aset baru atau mata uang tambahan.
- Accounts menampilkan Uang Tersedia, Dana Terkunci, dan Total Aset dengan
  nominal native terpisah, ikon vector repository, dan label terlokalisasi.
- `hideTotalBalance` tetap menyembunyikan area ringkasan Accounts; tidak ada
  perubahan pada state reveal sementara Home.

## RED evidence

Tes kontrak urutan semua mata uang Accounts ditulis sebelum implementasi
presentation. Kompilasi focused Accounts gagal dengan error yang diharapkan:

```text
Unresolved reference 'toAccountsAssetAmounts'
Unresolved reference 'AccountsAssetAmount'
```

Tes use case juga menuntut constructor menerima `TransactionRepository` dan
overload saldo menerima transaction snapshot sebelum wiring implementasi.

## GREEN evidence

| Jaminan | Test | Result |
|---|---|---|
| Base currency diprioritaskan dan semua nominal dipertahankan | `AccountsAssetBreakdownTest.prioritizes the configured currency while keeping every amount` | PASS |
| Urutan native deterministik saat base tidak ada | `AccountsAssetBreakdownTest.uses deterministic native order when preferred currency is absent` | PASS |
| Empty state memakai fallback currency | `AccountsAssetBreakdownTest.uses the configured currency as an empty fallback` | PASS |
| Future transaction dikecualikan; current/past dipakai semua akun, repository dan `utcNow()` sekali | `calculates available locked and total balances from every account` | PASS |
| Home baseline Light/Dark | `HomePaparazziTest` — 2 cases | PASS |
| Accounts summary Light/Dark, compact/non-compact | `AccountsTabPaparazziTest` — 4 cases | PASS |
| State reveal/visibility 0.3 tetap lulus | `BalanceVisibilityTest` — 5 cases | PASS |

Perintah focused yang lulus:

```text
./gradlew --no-daemon --no-configuration-cache :shared:domain:testDebugUnitTest \
  --tests com.ivy.domain.usecase.wallet.WalletAssetBreakdownUseCaseTest
BUILD SUCCESSFUL

./gradlew --no-daemon --no-configuration-cache :feature:home:testDebugUnitTest
BUILD SUCCESSFUL

./gradlew --no-daemon --no-configuration-cache :feature:accounts:testDebugUnitTest
BUILD SUCCESSFUL

./gradlew --no-daemon --no-configuration-cache :feature:home:recordPaparazziDebug :feature:accounts:recordPaparazziDebug
BUILD SUCCESSFUL

./gradlew --no-daemon --no-configuration-cache \
  :feature:home:verifyPaparazziDebug :feature:accounts:verifyPaparazziDebug
BUILD SUCCESSFUL in 2m 57s
228 actionable tasks: 3 executed, 225 up-to-date
```

Build path menggunakan pemetaan drive sementara karena path clone mengandung
spasi; mapping dilepas setelah proses. Verifikasi final parent:

```text
./gradlew --no-daemon --no-configuration-cache testDebugUnitTest \
  :feature:home:verifyPaparazziDebug \
  :feature:accounts:verifyPaparazziDebug assembleDebug
BUILD SUCCESSFUL in 1m 51s
1632 actionable tasks: 28 executed, 1604 up-to-date
```

Verifikasi ini mencakup seluruh unit test debug, Paparazzi Home dan Accounts,
kompilasi widget, serta APK debug lengkap.

Catatan visual: Home kembali ke source dan test seam pre-0.5; hasil render
Light/Dark tampak sama saat inspeksi. Renderer lokal menghasilkan byte PNG yang
sedikit berbeda dari blob HEAD, sehingga verifikasi memakai hasil record lokal.

## Metadata dan handoff

- `versionName = 0.5.0-beta`
- `versionCode = 209`
- ROADMAP menandai tahap sebagai auto-verified lokal setelah review Sol, Home
  tetap visual lama, dan ringkasan aset tersedia di Accounts; tes manual belum
  dilakukan.
- Tidak ada perubahan database, migration, backup JSON, dependency, signing,
  applicationId, namespace, atau workflow.
