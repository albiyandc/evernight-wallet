# Evernight Wallet Roadmap

Terakhir diperbarui: 29 Agustus 2026
Baseline commit: `710733dbe4729a437d573cdfb8429c50e617ded1`  
Lisensi: GPL-3.0

## Status Saat Ini

- Tahap selesai: `0.2.0-alpha` — fork hardening, identitas aplikasi, dan APK
  debug fork telah diverifikasi.
- `0.3.0-beta` tetap kuning — implementasi dan tes otomatis selesai; menunggu
  tes manual sebelum dinyatakan selesai.
- Tahap selesai: `0.4.0-beta` — fondasi domain dan verifikasi otomatis selesai;
  telah dikomit pada branch sendiri; belum dipush.
- `0.5.0-beta` telah diimplementasikan dan auto-verified secara lokal; Home
  tetap memakai tampilan lama, sementara ringkasan aset berada di tab Accounts.
  Verifikasi penuh lulus; tes manual belum dilakukan.
- `0.6.0-beta` telah diimplementasikan dan auto-verified secara lokal. Budget
  bulanan tetap menjadi induk, dengan target mingguan opsional; tes manual dan
  eksekusi migration pada emulator/perangkat belum dilakukan.
- `1.0.0` telah melewati tes manual putaran pertama. Filter akun budget, backup
  0 byte, flash tema startup, dan jeda awal kalkulator sudah diperbaiki serta
  auto-verified. Pengguna menerima versi ini untuk penggunaan pribadi; sisa
  penyesuaian tampilan minor dapat masuk ke patch berikutnya.
- Pemeriksaan statis, konfigurasi Gradle, `assembleDebug`, dan seluruh task
  `testDebugUnitTest` telah lulus menggunakan JBR 21 dan Android SDK API 34.

## Milestone

| Status | Versi | Fokus | Hasil | Orkestrator | Eksekutor | Pemeriksaan akhir |
|---|---|---|---|---|---|---|
| ✅ Selesai | `0.1.0-dev` | Baseline stabil | APK debug untuk pengujian | Luna | Luna | Pemeriksaan ringan |
| ✅ Selesai | `0.2.0-alpha` | Fork hardening dan identitas aplikasi | APK fork yang aman dipasang | Sol Medium | Luna | Sol Medium |
| 🟡 Berjalan | `0.3.0-beta` | Memperbaiki bug: saldo masih terlihat pada dashboard awal setelah fitur sembunyikan saldo ditekan | APK beta untuk penggunaan terbatas | Sol Medium | Luna | Sol Medium |
| ✅ Selesai | `0.4.0-beta` | Fondasi pemisahan Uang Tersedia dan Tabungan/Dana Terkunci | Implementasi domain dan verifikasi otomatis selesai; telah dikomit pada branch sendiri, belum dipush | Sol Medium | Luna | Sol Medium |
| Auto-verified | `0.5.0-beta` | Ringkasan Uang Tersedia, Tabungan/Dana Terkunci, dan Total Aset pada Accounts; Home tetap visual lama | Implementasi Accounts dan verifikasi penuh selesai; tes manual belum dilakukan | Sol Medium | Luna | Sol Medium |
| Auto-verified | `0.6.0-beta` | Budget bulanan dengan target mingguan opsional | Implementasi dan verifikasi otomatis selesai; tes manual serta migration pada perangkat masih menunggu | Sol Medium | Luna | Sol Medium |
| ✅ Stabil | `1.0.0` | Stabilisasi dan kesiapan penggunaan; tanpa fitur baru | APK pribadi dengan perbaikan regresi, shortcut Budget, dan ikon bawaan repository | Sol Medium | Luna | Sol Medium, pemeriksaan final |

## Hasil Baseline `0.1.0-dev`

- Gradle Wrapper 8.8 dapat dijalankan dengan Android Studio JBR/OpenJDK 21.
- Android SDK API 34 dan Build Tools 34.0.0 tersedia.
- Konfigurasi proyek berhasil dibaca.
- `assembleDebug` berhasil.
- APK debug tersedia di `app/build/outputs/apk/debug/app-debug.apk`.
- Tidak ada source, dependency, database, signing, atau workflow yang diubah.

Catatan lokal: path repository saat ini mengandung spasi. Proses build berhasil menggunakan pemetaan drive sementara ke path tanpa spasi karena Room/KSP menolak schema path yang mengandung spasi. Pemetaan tersebut sudah dilepas setelah build. Solusi permanen harus disetujui terlebih dahulu; pilihan paling aman adalah menggunakan lokasi clone tanpa spasi.

## Kriteria Utama Setiap Tahap

### `0.2.0-alpha` — Fork hardening

- Identitas Evernight Wallet menggunakan `com.albiyandc.evernightwallet`; build
  debug menggunakan suffix `.debug` agar dapat dipasang berdampingan.
- Integrasi Firebase Crashlytics dan Firestore polling milik upstream telah
  dilepas. Konfigurasi Google Services tidak lagi dilacak dan sekarang diabaikan.
- Signing release wajib memakai credential eksternal dan gagal tertutup bila
  credential tidak tersedia. Keystore debug publik hanya dipakai untuk build debug.
- Workflow rilis/otomatis upstream dan Dependabot telah dipindahkan ke lokasi
  nonaktif; workflow build/test yang aman tetap tersedia tetapi tidak dijalankan.
- Namespace, package Kotlin, database, migration, serta format backup/import
  tidak diubah untuk menjaga kompatibilitas data lama.
- `projects`, `assembleDebug`, dan suite penuh `testDebugUnitTest` lulus.
- APK terverifikasi sebagai `com.albiyandc.evernightwallet.debug`, version code
  `206`, version name `0.2.0-alpha`, dan label `Evernight Wallet Debug`.
- Ikon visual lama masih dipertahankan pada alpha ini dan akan ditinjau pada
  tahap identitas visual terpisah agar perubahan aset tidak dilakukan tergesa-gesa.

### `0.3.0-beta` — Perbaikan bug privasi saldo

- Bug dapat direproduksi sebelum perbaikan melalui state awal dashboard yang
  selalu dimulai `false` dan melalui state `HomeViewModel` yang tidak mengamati
  perubahan Settings.
- Saat saldo disembunyikan, nilainya tidak tampil pada dashboard awal maupun saat state layar dipulihkan.
- `SharedPrefs.HIDE_CURRENT_BALANCE` tetap dipakai sebagai key yang sama;
  observer baru memakai listener `SharedPreferences` tanpa mengubah backup JSON.
- Reveal sementara lima detik tetap bersifat lokal dan tidak menimpa pilihan
  pengguna; perubahan preference terbaru langsung mengakhiri reveal lama.
- Pembacaan sinkron awal dan observer menjadi satu-satunya sumber state privasi,
  sehingga reload dashboard tidak dapat menimpa preference yang lebih baru.
- Tidak ada regresi pada tampilan akun, transaksi, atau navigasi.
- Targeted RED/GREEN evidence tersedia di
  `docs/testing/evernight-0.3.0-beta.tdd.md`; unit test penuh, `assembleDebug`,
  pemeriksaan APK, dan review Luna telah lulus.

### `0.4.0-beta` dan `0.5.0-beta` — Pemisahan aset

- Menampilkan Uang Tersedia, Tabungan/Dana Terkunci, dan Total Aset dengan definisi yang konsisten.
- Kompatibilitas database lama dipertahankan melalui migration yang aman.
- Backup dan restore JSON lama tetap didukung.
- Tidak menggunakan `fallbackToDestructiveMigration`.
- Perubahan data diuji dengan skenario upgrade dan round-trip backup/restore.

### `0.5.0-beta` — Ringkasan pemisahan aset pada Accounts

- Home tetap menggunakan layout lama: greeting/calendar, satu saldo besar,
  kartu income/expense, cashflow, dan transaksi. Saldo besar tetap berasal dari
  `CalcWalletBalanceAct` dan berarti Uang Tersedia.
- Tab Accounts menampilkan tiga arti yang eksplisit—Uang Tersedia, Dana
  Terkunci, dan Total Aset—di area ringkasan yang sudah ada, dengan ikon vector
  repository dan tanpa mengubah kartu akun atau navigasi.
- Semua mata uang native dipertahankan terpisah dan diurutkan deterministik;
  mata uang dasar diprioritaskan jika tersedia.
- `WalletAssetBreakdownUseCase` membaca satu snapshot transaksi, hanya sampai
  waktu saat ini, dan mempertahankan aturan `settled` legacy.
- `hideTotalBalance` Accounts tetap menyembunyikan area nominal secara utuh;
  perilaku privasi Home 0.3.0 dan reveal sementara tidak diubah.
- Seluruh unit test debug, Paparazzi Accounts/Home Light/Dark, kompilasi widget,
  dan `assembleDebug` lulus secara lokal; belum ada klaim tes manual.
- Metadata lokal: `versionName 0.5.0-beta`, `versionCode 209`.
- Status handoff: review Sol dan verifikasi penuh otomatis telah lulus; tes
  manual belum dilakukan.

### `0.6.0-beta` — Budget mingguan

- Budget bulanan tetap menjadi induk dan sumber batas utama. Target mingguan
  bersifat opsional; tidak ada budget mingguan mandiri.
- Alur pembuatan mengatur nama, limit bulanan, kategori, dan akun terlebih
  dahulu, kemudian menawarkan target mingguan opsional.
- Kartu budget menampilkan progres bulan aktif dan, bila dikonfigurasi, progres
  minggu aktif. Target mingguan kembali nol setiap Senin tanpa rollover;
  progres bulanan tetap berjalan sampai periode bulanan selesai.
- Pengeluaran yang cocok dengan filter akun/kategori dihitung pada kedua
  progres. Income, transfer, dan transaksi masa depan tidak dihitung.
- Minggu memakai zona waktu lokal dari Senin 00.00 sampai Minggu selesai. Jika
  minggu melintasi batas periode bulanan, progres mingguan dibatasi pada irisan
  minggu dan periode bulanan aktif.
- Penyimpanan menambahkan `weeklyAmount` nullable melalui migration Room
  `130 -> 131` tanpa backfill. Budget dan backup lama membaca nilai `null` dan
  mempertahankan perilaku bulanan lama.
- Backup baru harus mempertahankan `weeklyAmount`; import backup JSON lama dan
  round-trip backup baru wajib diuji. `fallbackToDestructiveMigration` dilarang.
- Widget tidak diubah karena tidak membaca data budget.
- Unit test fokus dan penuh, round-trip backup, verifikasi screenshot Light/Dark,
  kompilasi APK instrumentation, serta `assembleDebug` telah lulus.
- Metadata lokal: `versionName 0.6.0-beta`, `versionCode 210`.
- Status handoff: review Sol dan verifikasi otomatis telah lulus; tes manual dan
  eksekusi migration `130 -> 131` pada emulator/perangkat belum dilakukan.

### `1.0.0` — Stabil untuk penggunaan pribadi

- Full unit test (399 test), Paparazzi, lint gate, detekt,
  instrumentation build, dan `assembleDebug` telah lulus.
- APK debug terverifikasi sebagai `versionName 1.0.0` dan `versionCode 211`.
- Migration dan kompatibilitas backup tercakup oleh pengujian otomatis;
  eksekusi migration serta import/export pada perangkat masih menunggu tes manual.
- Signing release memakai key pribadi di luar repository.
- Workflow release lama tetap nonaktif kecuali telah diaudit dan diganti dengan konfigurasi milik fork.
- Tes manual putaran pertama menemukan filter akun budget, ekspor backup 0 byte,
  flash tema startup, dan jeda awal kalkulator nominal. Semuanya sudah mendapat
  perbaikan terarah dan tes regresi; kelancaran nyata tetap dipantau saat dipakai.
- Shortcut Budget tersedia langsung dari Home tanpa merombak tampilan legacy.
- Launcher memakai kembali ikon bawaan yang telah terlacak di repository; tidak
  ada artwork eksternal yang dimasukkan ke source atau commit.
- Status dinyatakan stabil untuk pemakaian pribadi pada 1 September 2026;
  kekurangan tampilan minor tidak menghalangi fungsi utama.

## Aturan Tetap

- Pertahankan lisensi GPL-3.0 dan atribusi yang diwajibkan.
- Jangan memasukkan data keuangan pribadi, credential, secret, atau signing key ke repository.
- Jangan memperbarui dependency tanpa tahap dan persetujuan khusus.
- Jangan mengaktifkan GitHub Actions atau workflow release secara tidak sengaja.
- Jangan mengubah database secara destruktif.
- Setiap milestone dimulai dari working tree bersih dan perubahan ditinjau sebelum commit atau push.
- Luna digunakan untuk implementasi rutin; Sol Medium digunakan untuk keputusan arsitektur, perubahan berisiko, dan pemeriksaan akhir.
