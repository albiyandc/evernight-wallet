# Evernight Wallet 1.0.0 — Stabilization and Verification Plan

Status: kandidat stabil setelah putaran perbaikan pertama; implementasi fitur
baru tidak termasuk tahap ini. Verifikasi otomatis terbaru selesai pada
29 Agustus 2026; retest manual terarah masih menunggu.

## Scope lock

Tahap `1.0.0` hanya menyiapkan kandidat stabil dari `0.6.0-beta`:

- Tidak ada fitur produk baru.
- Tidak ada migration database baru atau perubahan format database.
- Tidak ada perubahan dependency atau pembaruan versi dependency.
- Tidak ada perubahan workflow GitHub, layanan eksternal, atau permission CI.
- Tidak ada perubahan signing, application ID, namespace, atau kontrak backup.
- Signing release tetap fail-closed dan hanya memakai credential eksternal di
  luar repository.
- Workflow release/otomatis upstream tetap nonaktif. Tidak ada workflow yang
  dijalankan sebagai bagian dari tahap ini.

## Verification gate

Jalankan pemeriksaan lokal yang sudah tersedia di repository menggunakan JBR 21
dan Android SDK API 34, tanpa mengubah environment permanen:

- full `testDebugUnitTest`;
- Paparazzi record/verify yang sudah digunakan oleh modul terkait;
- `lint` dengan task yang tersedia;
- `detekt` dengan task yang tersedia;
- `assembleDebugAndroidTest`;
- `assembleDebug`;
- pemeriksaan metadata APK (`versionName 1.0.0`, `versionCode 211`);
- pemeriksaan konfigurasi release secara dry-run/fail-closed saja.

Pemeriksaan release tidak boleh menghasilkan artefak release yang dipublikasikan,
mengakses signing key repository, menjalankan workflow, atau melakukan push.
Jika credential release tidak tersedia, hasil yang diharapkan adalah kegagalan
tertutup yang menjelaskan prasyarat tanpa fallback ke signing yang tidak aman.

## Acceptance criteria

- Kandidat debug tetap dapat dikonfigurasi dan dibangun dari working tree bersih.
- Seluruh verifikasi otomatis yang tersedia lulus, atau gap-nya terdokumentasi
  dengan penyebab yang dapat ditindaklanjuti.
- Metadata aplikasi menunjukkan `1.0.0` dan version code `211`.
- Database, backup/import JSON lama, Home, widget, identitas aplikasi, dan
  signing tidak mengalami perubahan perilaku di luar hasil `0.6.0-beta`.
- Tidak ada secret, credential, signing key, atau data keuangan pribadi yang
  masuk ke repository.
- Tes manual alur utama dan penggunaan terbatas dilakukan setelah kandidat
  ini ditinjau; tahap belum boleh ditandai selesai sebelum tes tersebut lulus.

## Hasil verifikasi otomatis

- JBR/OpenJDK `21.0.10`, Android SDK API 34, dan Build Tools 34.0.0 tersedia.
- Full `testDebugUnitTest`: PASS dengan 399 test, 0 failure, dan 0 skipped.
  Eksekusi gabungan awal mengalami timeout coroutine saat resource contention;
  suite terkait dan full suite kemudian lulus konsisten dengan satu worker.
- Full `verifyPaparazziDebug`: PASS. Enam golden identitas yang masih memuat
  nama/URL Ivy lama direkam ulang agar cocok dengan Evernight; layout produk
  tidak diubah.
- `lintDebug`: PASS. Dua temuan Compose lama pada `CategoriesRow` tetap tercatat
  di laporan dan sudah tercakup baseline lint proyek; tidak ada error baru yang
  menggagalkan gate.
- Root `detekt`: PASS setelah 26 temuan dirapikan tanpa perubahan perilaku.
- `:shared:data:core:assembleDebugAndroidTest`: PASS. APK instrumentation untuk
  migration dapat dibangun; migration belum dieksekusi pada perangkat/emulator.
- `assembleDebug`: PASS.
- Pemeriksa APK: PASS untuk application ID debug Evernight, `versionName 1.0.0`,
  dan `versionCode 211`.
- Dry-run `:app:assembleRelease`: gagal tertutup sesuai desain karena
  `SIGNING_KEYSTORE_PATH` eksternal tidak tersedia; tidak ada fallback ke debug
  signing dan tidak ada artefak release yang dipublikasikan.
- Pemeriksaan diff dan pola credential tidak menemukan secret, signing key,
  data pribadi, perubahan dependency, workflow, namespace, application ID,
  atau migration tambahan untuk tahap `1.0.0`.

## Hasil putaran perbaikan setelah tes manual

- Modal budget sekarang menyediakan selector akun bergaya legacy dan menyimpan
  ID akun terpilih. Tes regresi membuktikan expense kategori sama dari `Dana
  Darurat` tidak masuk budget yang hanya memilih `Dompet Harian`.
- Ekspor backup sekarang gagal jelas bila tujuan tidak dapat dibuka dan menulis
  ZIP melalui output stream yang ditutup dengan benar. Tes unit membuktikan ZIP
  tidak kosong; tes Android round-trip dikompilasi dan memeriksa file hasil
  ekspor sebelum mengimpornya kembali.
- Startup menahan readiness sampai tema tersimpan selesai diterapkan. Tes
  regresi membuktikan Home tidak dipublikasikan ketika pembacaan AMOLED Dark
  masih tertahan.
- Snapshot selector akun Light/Dark direkam dan diverifikasi. Full unit test,
  Paparazzi, detekt, lint, instrumentation build, `assembleDebug`, dan metadata
  APK kembali PASS setelah perubahan.
- Lag kalkulator nominal belum diklaim selesai. Pemeriksaan statis dan Compose
  metrics tidak menghasilkan penyebab runtime yang terverifikasi; perubahan
  spekulatif sengaja tidak dibuat.
- Launcher icon debug dan release diganti memakai artwork PNG transparan yang
  diberikan pengguna. Seluruh density, round icon, adaptive foreground, dan
  monochrome/themed icon dihasilkan ulang tanpa mengubah manifest atau identitas
  paket; `assembleDebug` kembali PASS.

## Checklist tes manual pengguna

- Pasang APK debug kandidat dan pastikan aplikasi dapat dibuka tanpa crash.
- Jika memungkinkan, pasang sebagai upgrade dari build sebelumnya agar data
  lokal tetap ada; jangan hapus data aplikasi sebelum mengecek upgrade.
- Periksa Home: saldo tersembunyi sejak frame awal dan reveal sementara tetap
  bekerja tanpa mengubah preferensi.
- Periksa Accounts: Uang Tersedia, Dana Terkunci, dan Total Aset benar; opsi
  sembunyikan nominal tetap menyembunyikan seluruh ringkasan.
- Periksa budget: limit bulanan tetap utama, target mingguan opsional, progres
  mingguan sesuai transaksi dan tidak mengganggu progres bulanan.
- Ekspor backup, lalu uji impor backup lama dan backup baru pada data uji yang
  tidak memuat informasi keuangan pribadi.
- Periksa widget saldo dan tambah transaksi untuk memastikan perilaku serta
  warna lama tidak berubah.
- Laporkan crash, nominal yang keliru, kehilangan data, atau perbedaan tampilan
  sebelum kandidat ditandai selesai, dikomit, ditag, atau dirilis.

## Handoff

Luna menangani perubahan rutin yang terbatas pada metadata dan dokumentasi.
Sol meninjau hasil verifikasi, konfigurasi release fail-closed, serta risiko
stabilitas sebelum keputusan commit atau push. Commit, tag, release, dan push
berada di luar dokumen rencana ini dan memerlukan persetujuan eksplisit.
