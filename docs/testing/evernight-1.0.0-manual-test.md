# Evernight Wallet 1.0.0 — Manual Test Checklist

Status: pengujian putaran pertama selesai; tiga perbaikan sudah auto-verified dan
menunggu retest manual pada perangkat.

Hasil putaran pertama pengguna (29 Agustus 2026): bagian 2, 3, 4, 6, 7, 8,
dan 10 PASS. Bagian 5 gagal karena filter akun budget belum dapat dipilih dari
modal; bagian 9 gagal karena hasil ekspor 0 byte; bagian 11 menemukan flash tema
Light sebelum AMOLED Dark dan lag saat kalkulator nominal dibuka. Filter budget,
backup, dan flash tema sudah diperbaiki serta memiliki tes regresi otomatis.
Lag kalkulator belum dinyatakan selesai karena belum ada pengukuran runtime yang
cukup untuk membenarkan perubahan aman. Bagian 1 dan 12 belum dilaporkan.

Dokumen ini memakai data sintetis. Jangan memasukkan data keuangan pribadi,
backup pribadi, credential, atau signing key ke repository maupun laporan bug.

## Prinsip urutan tes

Urutan dibuat agar satu set data menguji sebanyak mungkin fitur:

1. siapkan dua akun dan dua kategori;
2. buat budget bulanan sebelum membuat transaksi;
3. tambahkan transaksi yang sengaja masuk dan tidak masuk filter budget;
4. cocokkan budget, Uang Tersedia, Dana Terkunci, dan Total Aset;
5. lanjutkan ke privasi, backup/restore, widget, dan performa.

Budget tidak bisa menjadi langkah teknis pertama karena filter budget memerlukan
akun/kategori. Namun budget dibuat segera setelah data referensi minimum dan
sebelum transaksi pengeluaran apa pun.

## Data uji baku

Gunakan mata uang IDR dan tanggal hari pengujian, kecuali transaksi masa depan.

| Data | Nilai |
|---|---:|
| Akun `Dompet Harian` | Uang Tersedia, saldo awal IDR 1.000.000 |
| Akun `Dana Darurat` | Dana Terkunci, saldo awal IDR 500.000 |
| Kategori | `Makan` dan `Transportasi` |
| Budget | `Makan Bulanan` |
| Limit bulanan | IDR 400.000 |
| Target mingguan | IDR 100.000 |
| Filter budget | akun `Dompet Harian`, kategori `Makan` |

Setelah seluruh transaksi pada dokumen ini dibuat, hasil yang diharapkan:

| Ringkasan | Nilai yang diharapkan |
|---|---:|
| Progres budget bulanan | IDR 40.000 dari IDR 400.000 |
| Progres target mingguan | IDR 40.000 dari IDR 100.000 |
| Uang Tersedia | IDR 1.040.000 |
| Dana Terkunci | IDR 575.000 |
| Total Aset | IDR 1.615.000 |

Transaksi masa depan tidak termasuk angka di atas.

## 0. Catat lingkungan pengujian

- [ ] Versi aplikasi menampilkan `1.0.0`.
- [ ] Catat perangkat/emulator dan versi Android.
- [ ] Catat keyboard yang digunakan, misalnya Gboard.
- [ ] Catat apakah pemasangan berupa clean install atau upgrade.
- [ ] Pastikan pengujian memakai data sintetis.

Catatan hasil:

- Perangkat:
- Android:
- Keyboard:
- Jenis instalasi:

## 1. Uji upgrade database 130 ke 131 — lakukan paling awal jika memungkinkan

Bagian ini paling baik dilakukan sebelum clean install. Gunakan build
`0.5.0-beta` yang masih memakai schema 130, lalu pasang `1.0.0` di atasnya tanpa
uninstall dan tanpa clear data.

- [ ] Pada `0.5.0-beta`, buat akun, kategori, dan budget bulanan sintetis.
- [ ] Tutup aplikasi, lalu install APK `1.0.0` sebagai upgrade.
- [ ] Buka aplikasi tanpa menghapus data.
- [ ] Aplikasi terbuka tanpa crash atau loop loading.
- [ ] Akun, kategori, budget bulanan, dan transaksi lama tetap ada.
- [ ] Budget lama tetap berperilaku bulanan dan tidak memperoleh target mingguan
  palsu.
- [ ] Budget lama dapat diedit untuk menambahkan target mingguan.

Jika APK/schema 130 tidak tersedia, tandai bagian ini `NOT RUN`, bukan `PASS`.

Hasil bagian 1: `PASS / FAIL / NOT RUN`

## 2. Periksa pembukaan awal aplikasi

- [ ] Aplikasi terbuka tanpa crash.
- [ ] Nama dan identitas yang terlihat adalah Evernight Wallet, bukan Ivy Wallet.
- [ ] Ikon launcher menampilkan ikon bawaan repository dengan benar
  pada bentuk ikon biasa, lingkaran/squircle, dan themed icon bila didukung.
- [ ] Home mempertahankan layout lama dan tidak menampilkan panel aset tambahan.
- [ ] Navigasi Home, Accounts, Budget, dan Settings dapat dibuka.
- [ ] Tidak ada dialog layanan upstream, Firebase, voting komunitas, atau release
  otomatis yang menghalangi penggunaan.

Hasil bagian 2: `PASS / FAIL`

## 3. Buat akun dan kategori dasar

- [ ] Buat akun `Dompet Harian` dengan saldo awal IDR 1.000.000.
- [ ] Pastikan akun tersebut dianggap sebagai Uang Tersedia.
- [ ] Buat akun `Dana Darurat` dengan saldo awal IDR 500.000.
- [ ] Tandai/atur akun tersebut sebagai Dana Terkunci sesuai kontrol aplikasi.
- [ ] Buat kategori `Makan`.
- [ ] Buat kategori `Transportasi`.
- [ ] Tutup dan buka kembali aplikasi; semua data tetap ada.

Hasil bagian 3: `PASS / FAIL`

## 4. Buat budget sebelum transaksi pengeluaran

- [ ] Buat budget bernama `Makan Bulanan`.
- [ ] Isi limit bulanan IDR 400.000.
- [ ] Pilih kategori `Makan`.
- [ ] Pilih hanya akun `Dompet Harian`.
- [ ] Aktifkan target mingguan opsional IDR 100.000.
- [ ] Simpan budget.
- [ ] Kartu budget menampilkan progres bulanan IDR 0 dari IDR 400.000.
- [ ] Kartu budget menampilkan progres mingguan IDR 0 dari IDR 100.000.
- [ ] Tutup dan buka kembali aplikasi; target bulanan dan mingguan tetap ada.

Validasi input:

- [ ] Nilai mingguan kosong diterima sebagai budget bulanan saja.
- [ ] Nilai mingguan nol atau negatif ditolak.
- [ ] Nilai mingguan lebih besar dari limit bulanan ditolak.
- [ ] Pembatalan modal tidak menyimpan perubahan setengah jadi.

Hasil bagian 4: `PASS / FAIL`

## 5. Buat transaksi uji secara berurutan

Setelah setiap transaksi, pastikan aplikasi tetap responsif dan tidak crash.

- [ ] Income IDR 200.000 ke `Dompet Harian`.
  Diharapkan: tidak menambah progres budget.
- [ ] Expense IDR 40.000 dari `Dompet Harian`, kategori `Makan`, tanggal hari ini.
  Diharapkan: masuk progres bulanan dan mingguan.
- [ ] Expense IDR 20.000 dari `Dompet Harian`, kategori `Transportasi`.
  Diharapkan: tidak masuk budget karena kategori berbeda.
- [ ] Transfer IDR 100.000 dari `Dompet Harian` ke `Dana Darurat`.
  Diharapkan: tidak masuk budget dan tidak mengubah Total Aset.
- [ ] Expense IDR 25.000 dari `Dana Darurat`, kategori `Makan`.
  Diharapkan: tidak masuk budget karena akun berbeda.
- [ ] Expense IDR 30.000 dari `Dompet Harian`, kategori `Makan`, dengan tanggal
  masa depan.
  Diharapkan: belum masuk progres budget atau saldo saat ini.

Hasil bagian 5: `PASS / FAIL`

## 6. Verifikasi budget bulanan dan mingguan

- [ ] Progres bulanan menunjukkan IDR 40.000 dari IDR 400.000.
- [ ] Progres mingguan menunjukkan IDR 40.000 dari IDR 100.000.
- [ ] Income, transfer, kategori berbeda, akun berbeda, dan transaksi masa depan
  tidak dihitung.
- [ ] Edit expense IDR 40.000 menjadi IDR 60.000; kedua progres menjadi IDR 60.000.
- [ ] Kembalikan expense menjadi IDR 40.000; kedua progres kembali IDR 40.000.
- [ ] Tutup dan buka kembali aplikasi; progres tidak berubah.
- [ ] Ubah budget menjadi tanpa target mingguan; progres bulanan tetap ada dan
  baris mingguan menghilang dengan bersih.
- [ ] Aktifkan kembali target mingguan IDR 100.000 untuk tes berikutnya.

Tes batas minggu, bila praktis dilakukan pada emulator:

- [ ] Transaksi minggu sebelumnya tidak masuk progres minggu aktif tetapi tetap
  dapat masuk progres bulan aktif.
- [ ] Minggu baru dimulai Senin pukul 00.00 waktu lokal.
- [ ] Tidak ada rollover sisa target dari minggu sebelumnya.
- [ ] Minggu yang melewati pergantian bulan tidak mengambil transaksi dari bulan
  yang berada di luar periode budget aktif.

Hasil bagian 6: `PASS / FAIL / PARTIAL`

## 7. Verifikasi pemisahan aset pada Accounts

- [ ] Buka tab Accounts; Home tetap tidak berubah layout.
- [ ] Uang Tersedia menunjukkan IDR 1.040.000.
- [ ] Dana Terkunci menunjukkan IDR 575.000.
- [ ] Total Aset menunjukkan IDR 1.615.000.
- [ ] Total Aset sama dengan Uang Tersedia + Dana Terkunci.
- [ ] Transfer antar kedua akun hanya memindahkan komposisi, bukan Total Aset.
- [ ] Setiap kartu akun tetap dapat dibuka dan menuju transaksi akun yang benar.
- [ ] Urutan/reorder akun dan compact mode tetap bekerja.

Hasil bagian 7: `PASS / FAIL`

## 8. Verifikasi Home dan privasi saldo

- [ ] Saldo besar Home tetap berarti Uang Tersedia, bukan Total Aset.
- [ ] Aktifkan sembunyikan saldo dari Settings.
- [ ] Kembali ke Home; nominal langsung tersembunyi.
- [ ] Tutup aplikasi sepenuhnya lalu buka kembali.
- [ ] Saldo sudah tersembunyi sejak tampilan awal, tanpa sempat berkedip terlihat.
- [ ] Reveal sementara menampilkan saldo lalu menyembunyikannya kembali.
- [ ] Reveal sementara tidak mematikan preferensi sembunyikan saldo.
- [ ] Mengubah preference saat reveal aktif langsung mengikuti preference terbaru.
- [ ] Area ringkasan nominal pada Accounts ikut tersembunyi sesuai pengaturan.

Hasil bagian 8: `PASS / FAIL`

## 9. Verifikasi backup JSON lama dan baru

Gunakan hanya backup sintetis. Simpan file backup di luar repository.

- [ ] Ekspor backup baru dari data uji saat ini.
- [ ] Pastikan ekspor selesai tanpa crash dan file dapat dipilih/dibagikan.
- [ ] Pada perangkat/emulator uji, impor kembali backup baru.
- [ ] Akun, kategori, transaksi, status dana terkunci, budget bulanan, dan target
  mingguan kembali dengan benar.
- [ ] Progres dan ringkasan aset kembali ke nilai yang diharapkan.
- [ ] Impor backup lama yang tidak memiliki `weeklyAmount`.
- [ ] Budget lama berhasil dibaca sebagai budget bulanan tanpa target mingguan.
- [ ] Tidak ada duplikasi, kehilangan data, atau crash setelah aplikasi dibuka
  kembali.

Jika backup sintetis lama tidak tersedia, tandai pengujian backup lama
`NOT RUN` dan jangan memakai backup keuangan pribadi sebagai pengganti.

Hasil bagian 9: `PASS / FAIL / PARTIAL / NOT RUN`

## 10. Verifikasi widget

- [ ] Tambahkan widget saldo.
- [ ] Tambahkan widget tambah transaksi.
- [ ] Widget dapat dimuat tanpa crash atau tampilan kosong permanen.
- [ ] Saldo widget sesuai perilaku lama dan berubah setelah transaksi baru.
- [ ] Mengetuk widget membuka layar yang benar.
- [ ] Warna dan ikon widget tidak berubah secara tidak sengaja.
- [ ] Status akun terkunci dan target mingguan tidak merusak widget.
- [ ] Restart launcher/perangkat; widget tetap tersedia.

Hasil bagian 10: `PASS / FAIL / NOT RUN`

## 11. Verifikasi keyboard dan responsivitas

Ulangi pada layar transaksi, budget, pencarian, dan input lain yang memakai
keyboard.

- [ ] Keyboard pertama kali muncul tanpa freeze panjang.
- [ ] Membuka dan menutup keyboard berulang kali tidak membuat lag memburuk.
- [ ] Mengetik cepat pada nominal dan nama tidak kehilangan karakter.
- [ ] Daftar/kartu di belakang keyboard tidak berkedip atau melompat berlebihan.
- [ ] Tombol simpan tetap terlihat/dapat dijangkau atau layar dapat digulir.
- [ ] Rotasi atau perubahan ukuran layar tidak menghapus input yang belum disimpan.
- [ ] Catat layar, aksi, durasi perkiraan, dan apakah lag hanya terjadi pertama kali.

Catatan lag keyboard:

- Layar:
- Aksi:
- Terjadi pertama kali/setiap kali:
- Perkiraan durasi:
- Dampak:

Hasil bagian 11: `PASS / FAIL`

## 12. Smoke test akhir dan restart

- [ ] Buat, edit, dan hapus satu transaksi tambahan.
- [ ] Buat, edit, dan hapus satu budget sementara.
- [ ] Navigasi cepat antar Home, Accounts, Budget, dan Settings tidak crash.
- [ ] Paksa tutup aplikasi lalu buka kembali.
- [ ] Restart perangkat/emulator lalu buka aplikasi dan widget.
- [ ] Data utama tetap ada dan angka yang diharapkan tidak berubah.
- [ ] Tidak ada crash, ANR, kehilangan data, nominal `NaN`/tak terbatas, atau
  tampilan identitas Ivy yang tersisa.

Hasil bagian 12: `PASS / FAIL`

## Ringkasan hasil

Jangan menandai `1.0.0` selesai jika ada bagian kritis `FAIL`, terutama upgrade,
budget, saldo aset, privasi, atau backup.

| Bagian | Hasil | Catatan singkat |
|---|---|---|
| Upgrade database 130 → 131 | NOT RUN | Belum dilaporkan; tetap wajib bila APK schema 130 tersedia. |
| Pembukaan awal | PASS | Putaran pertama pengguna. Retest flash AMOLED diperlukan. |
| Akun dan kategori | PASS | Putaran pertama pengguna. |
| Pembuatan budget | PASS | Putaran pertama pengguna. Selector akun baru perlu retest. |
| Transaksi uji | RETEST | Expense Dana Darurat sebelumnya ikut budget; perbaikan auto-verified. |
| Progres budget | PASS | Putaran pertama pengguna; ulangi skenario akun berbeda setelah fix. |
| Pemisahan aset | PASS | Putaran pertama pengguna. |
| Home dan privasi | PASS | Putaran pertama pengguna; flash tema startup diperbaiki dan perlu retest. |
| Backup lama/baru | RETEST | Ekspor sebelumnya 0 byte; perbaikan auto-verified, round-trip perangkat wajib. |
| Widget | PASS | Putaran pertama pengguna. |
| Keyboard/performa | PARTIAL | Lag kalkulator nominal masih perlu profiling/retest; flash tema sudah diperbaiki. |
| Smoke test akhir | NOT RUN | Belum dilaporkan. |

Keputusan akhir: `BELUM LENGKAP — RETEST DIPERLUKAN`

Bug yang ditemukan:

1. Filter akun budget tidak tersimpan dari UI: diperbaiki dan auto-verified;
   retest expense `Dana Darurat` wajib.
2. Ekspor backup menghasilkan file 0 byte: diperbaiki dan auto-verified;
   retest export lalu import file hasil ekspor wajib.
3. Frame awal Light sebelum AMOLED Dark: diperbaiki dan auto-verified; retest
   cold start wajib.
4. Lag saat kalkulator nominal dibuka: belum diperbaiki; perlu observasi runtime
   pada perangkat untuk menentukan penyebab tanpa perubahan spekulatif.
