# Evernight Wallet 0.4.0-beta — TDD Evidence

Status: implementasi domain dan verifikasi final selesai. Gate 2 telah
disetujui; milestone telah dikomit pada branch sendiri dan belum dipush.

## Scope dan kontrak

Milestone ini menyiapkan fondasi domain untuk memisahkan aset wallet menjadi:

- `available`: saldo akun dengan `includeInBalance = true`;
- `locked`: saldo akun dengan `includeInBalance = false`;
- `total`: `available + locked`.

Kontrak publiknya adalah `WalletAssetBreakdownCalculator.calculate(accountBalances)`.
Input memakai snapshot minimal `AccountBalanceSnapshot` yang membawa flag
`includeInBalance` dan `Map<AssetCode, NonZeroDouble>`. Output memakai
`WalletAssetBreakdown` dengan map per `AssetCode` untuk `available`, `locked`,
dan `total`.

Implementasi menggunakan kembali field akun yang sudah ada,
`includeInBalance`; tidak menambah field, tabel, migration Room, atau format
backup baru. Perhitungan tetap per mata uang tanpa exchange/conversion, agar
saldo lintas mata uang tidak dijumlahkan secara semu sebelum tahap dashboard.
Saldo negatif valid. Nilai yang jumlahnya tepat nol dihilangkan dari map.

## RED evidence

Tes pertama ditulis sebelum implementasi. Perintah targeted gagal pada tahap
kompilasi dengan error yang diharapkan karena seam belum tersedia:

```text
Unresolved reference 'WalletAssetBreakdownCalculator'
Unresolved reference 'AccountBalanceSnapshot'
```

Kegagalan tersebut berasal dari implementasi domain yang belum ada, bukan dari
syntax test atau dependency yang hilang.

## GREEN evidence

| # | Jaminan | Test | Result |
|---|---|---|---|
| 1 | Mixed USD 70 available + 30 locked menghasilkan total 100 | `partitions account balances and calculates total per asset` | PASS |
| 2 | Semua akun included masuk `available` | `puts all included accounts in available` | PASS |
| 3 | Semua akun excluded masuk `locked` | `puts all excluded accounts in locked` | PASS |
| 4 | Saldo negatif dipertahankan | `preserves negative balances` | PASS |
| 5 | USD dan EUR tetap terpisah tanpa exchange | `keeps currencies separate without exchange` | PASS |
| 6 | Nilai yang saling meniadakan dihapus | `removes currencies whose sums cancel to zero` | PASS |
| 7 | Input kosong menghasilkan tiga map kosong | `returns empty maps for empty account balances` | PASS |
| 8 | Rebucketing menjaga total USD 140 dan memperbarui bucket | `preserves total when an account is rebucketed` | PASS |
| 9 | Overflow finite balances gagal eksplisit, bukan menghasilkan Infinity/hilang | `fails explicitly when a bucket sum overflows` | PASS |

Perintah targeted:

```text
./gradlew :shared:domain:testDebugUnitTest --tests com.ivy.domain.usecase.wallet.WalletAssetBreakdownCalculatorTest --no-daemon
BUILD SUCCESSFUL
```

Perintah module:

```text
./gradlew :shared:domain:testDebugUnitTest --no-daemon
BUILD SUCCESSFUL in 1m
```

Suite module mencakup 9 test domain baru dengan 0 failure/error, serta test
domain existing yang tetap lulus.

## Verifikasi final dan batas perubahan

Final verification yang sudah dijalankan:

- Targeted `BackupDataUseCaseTest`: `BUILD SUCCESSFUL in 51s`, 78 tasks.
  Test import/export backup lama dan round-trip tetap lulus.
- Full `testDebugUnitTest assembleDebug`: `BUILD SUCCESSFUL in 4m43s`,
  1.632 tasks, 220 executed.
- Static verifier `verifyEvernightAlpha.ps1 -ExpectedVersion 0.4.0-beta`:
  `PASS`.
- APK debug terverifikasi sebagai package
  `com.albiyandc.evernightwallet.debug`, `versionCode 208`,
  `versionName 0.4.0-beta`, compile/target SDK 34.
- Ukuran APK: 93,854,750 bytes.
- SHA-256 APK:
  `CEFC28B08C2DCAE5457E6121BF6209E5B61E132DCF547FEB6F42A9A3C8392558`.
- Mapping drive sementara untuk path repository telah dilepas setelah build.
- Review Sol menerima perubahan tanpa temuan blocking.

Perubahan 0.4.0-beta pada slice ini terbatas pada model/kalkulator domain dan
unit test. Tidak ada perubahan pada database, migration, backup/import/export,
UI/Home, signing, dependency, atau workflow.

Gate 2 telah disetujui. Milestone telah dikomit pada branch sendiri; belum ada
push ke remote. Tidak ada klaim tes manual UI pada 0.4.0-beta karena milestone
ini belum mengubah UI.

`0.3.0-beta` tetap berstatus kuning sampai tes manual bug privasi saldo selesai.
`0.5.0-beta` belum dimulai.
