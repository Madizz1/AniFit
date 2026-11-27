# AniFit

Proyek aplikasi fitness rumahan Android dengan antarmuka Dark Fitness Premium, aksen hijau neon, dan tema hero anime original.

## Build APK melalui GitHub Actions (tanpa komputer)

1. Buka tab **Actions** di repositori.
2. Pilih workflow **Build AniFit Android APK**.
3. Tekan **Run workflow** lalu **Run workflow** sekali lagi.
4. Tunggu sampai workflow berstatus hijau (Success).
5. Buka hasil run, gulir ke bagian **Artifacts**, lalu unduh `AniFit-debug-apk`.
6. Ekstrak ZIP artifact dan instal `app-debug.apk` di HP Android.

## Isi proyek
Sumber proyek Android berada di arsip `AniFit_Android_Project.zip`. Workflow mengekstrak arsip tersebut lalu membangun APK debug.

## Catatan
- APK debug untuk pengujian, bukan rilis Play Store.
- Jangan menaruh password, token, atau kunci penandatanganan di repositori.
- Beberapa fitur lanjutan (video latihan offline, pengingat native, dan penjadwalan adaptif penuh) masih dalam pengembangan.
