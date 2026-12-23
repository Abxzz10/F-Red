# F-Red (Android)

Aplikasi Android (Kotlin + Jetpack Compose, UI pakai [COUI](https://github.com/suqi8/coui) —
komponen bergaya ColorOS 17) hasil adaptasi bot Telegram "Fix Merah"
(`FixPy_modified.zip`). Fitur inti bot — kirim email banding lewat SMTP Gmail
dengan teks template, App Password akun pengirim, dan daftar penerima —
dipindahkan jadi aplikasi yang jalan langsung di HP, memakai internet HP itu
sendiri, tanpa perlu server/VPS sama sekali.

> Nama aplikasi ini sebelumnya "Fix Merah"; sudah diganti menjadi **F-Red**.
> Paket/`applicationId` (`com.fixmerah.app`) sengaja tidak diubah supaya tidak
> perlu konfigurasi ulang signing/Play Console kalau nanti dipakai lagi —
> hanya nama tampilan, judul, dan penamaan artifact CI yang berganti.

## UI: COUI (ColorOS 17 style)

Seluruh tampilan sudah diganti dari Material3 ke komponen asli dari pustaka
[`io.github.suqi8.coui.kmp`](https://github.com/suqi8/coui) (Maven Central,
`coui-ui` + `coui-preference`, versi 2.3.0): `COUITheme`, `Scaffold`,
`SmallTopAppBar`, `FloatingNavigationBar` (bottom bar kapsul melayang khas
ColorOS 17), `Card`/`CardListGroup`/`ArrowPreference` untuk baris pengaturan,
`OverlayDialog` + `DialogButtonBar` untuk dialog tambah data, dan seterusnya —
bukan sekadar meniru tampilannya secara manual. Warna aksen tetap merah F-Red
(`#D32F2F`) lewat parameter `primary` di `lightColorScheme()`/`darkColorScheme()`.

Karena pustaka ini memakai metadata Kotlin 2.4, proyek ikut dinaikkan ke
**Kotlin 2.1.0** (plugin `org.jetbrains.kotlin.plugin.compose` menggantikan
`composeOptions.kotlinCompilerExtensionVersion` yang lama) dan
**compileSdk/targetSdk 35**. `minSdk` tetap 24 (COUI sendiri minimal 23).
Modul blur (`coui-blur`, butuh minSdk 33) dan navigasi `coui-nav` sengaja
**tidak** dipakai di pass pertama ini — tombol/kartu/dialog memakai tampilan
solid bawaan COUI (tanpa efek blur), dan navigasi tetap memakai
Navigation-Compose yang sudah ada sebelumnya.
>
> Catatan jujur: build Android tidak bisa diuji-compile di lingkungan kerja
> saya (tidak ada Android SDK/kotlinc lokal), jadi setiap API COUI yang
> dipakai sudah dicek langsung ke source code library-nya (hasil clone
> `github.com/suqi8/coui`) supaya tidak menebak — tapi verifikasi build yang
> sesungguhnya baru terjadi saat GitHub Actions kamu jalan.

## Fitur

- **Akun Gmail (Sender)** — tambah banyak akun Gmail + App Password, diuji
  koneksi SMTP-nya otomatis saat ditambahkan, bisa dihapus.
- **Penerima Email** — daftar alamat tujuan pengiriman.
- **Template Pesan** — subjek + isi pesan; isi wajib mengandung placeholder
  `{nomor}` yang otomatis diganti nomor yang diinput.
- **Kirim Fix** — masukkan nomor, aplikasi otomatis memilih template secara
  acak dan memilih sejumlah akun Gmail (prioritas yang paling jarang dipakai),
  lalu mengirim ke semua penerima.
- **Riwayat** — log tiap pengiriman (sukses/gagal, sender yang dipakai, detail).
- **Pengaturan** — atur berapa akun Gmail dipakai bergantian setiap kirim
  (multisender), setara `/setgmail` di bot aslinya.

Semua data (akun Gmail, penerima, template, riwayat) disimpan **lokal** di
penyimpanan privat aplikasi (`context.filesDir/database/*.json`), tidak
dikirim ke mana pun selain langsung ke SMTP Gmail saat mengirim pesan.

## Apa yang TIDAK dibawa dari bot aslinya

Bot Telegram-nya melayani banyak pengguna lewat Telegram, jadi ia punya logika
yang tidak relevan untuk aplikasi pribadi di satu HP: verifikasi wajib join
grup/channel, sistem referral & limit per-user, role owner/premium, broadcast
`/bc`, sesi MTProto (Telethon) untuk `/cekid`, upload ke Catbox (`/tourl`), dan
backup otomatis ke chat Telegram. Semua itu sengaja tidak di-porting karena
tidak ada gunanya tanpa Telegram — aplikasi ini murni alat pribadi.

> Catatan: saat membaca `main.py`, ditemukan bagian kode yang rusak/korup di
> fungsi `callback_handler` (definisi fungsi dan isinya tertimpa/terpotong
> sehingga jadi syntax error). Ini tidak memengaruhi aplikasi Android karena
> logikanya ditulis ulang dari awal, tapi perlu diperbaiki dulu kalau bot
> Python-nya masih mau dipakai/dijalankan.

## Menyiapkan App Password Gmail

1. Aktifkan Verifikasi 2 Langkah di akun Google yang akan dipakai sebagai
   pengirim: https://myaccount.google.com/security
2. Buka https://myaccount.google.com/apppasswords, buat App Password baru
   (nama bebas, mis. "Fix Merah"), lalu salin kode 16 digit yang muncul.
3. Masukkan email + App Password tersebut di aplikasi (menu **Akun Gmail**).
   Password login Gmail biasa **tidak akan berfungsi**.

## Build APK lewat GitHub Actions

Workflow ada di `.github/workflows/build.yml`:

1. Push folder ini ke sebuah repo GitHub (branch `main`).
2. GitHub Actions otomatis build `assembleDebug` di setiap push, memakai
   Android SDK bawaan runner `ubuntu-latest` (tidak perlu Gradle Wrapper, jadi
   tidak ada file biner yang harus di-commit).
3. Hasil APK diunggah sebagai artifact bernama **`fred-debug-apk`**, berisi
   satu file `fred-debug-<ddmmyyyyHHMMSS>.apk` — pola nama yang sama dengan
   workflow "Build Zyro APK", jadi kalau mau dipakai bareng `zyro.sh` untuk
   auto-download APK ke folder Download, tinggal arahkan ke repo ini.
4. Bisa juga dipicu manual lewat tab **Actions → Build F-Red APK → Run workflow**.

## Struktur proyek

```
FRed/
├── .github/workflows/build.yml   # CI: build & upload APK
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/fixmerah/app/
│       │   ├── MainActivity.kt
│       │   ├── data/              # Model, penyimpanan JSON lokal, SMTP, logika kirim
│       │   └── ui/                # Layar Compose + komponen + tema
│       └── res/
├── build.gradle
└── settings.gradle
```

## Build lokal (opsional)

Proyek ini sengaja tidak menyertakan Gradle Wrapper (`gradlew`/`gradle-wrapper.jar`)
supaya tidak ada file biner yang perlu di-commit — build sepenuhnya
mengandalkan GitHub Actions di atas. Untuk build di komputer sendiri, buka
folder ini di Android Studio (akan menawarkan membuat wrapper otomatis), atau
jalankan `gradle assembleDebug` bila sudah punya Gradle 8.9+ dan Android SDK
terpasang. APK debug akan ada di `app/build/outputs/apk/debug/app-debug.apk`.
