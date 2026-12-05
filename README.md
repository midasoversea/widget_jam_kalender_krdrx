# Widget Jam Kalender

Widget Android bergaya jam analog dan kalender bulanan dalam satu panel.

## Fitur awal
- Jam analog dengan jarum jam, menit, dan detik.
- Kalender bulanan dengan awal pekan Minggu.
- Tanggal hari ini diberi lingkaran kuning.
- Bahasa bulan dan hari menggunakan Bahasa Indonesia.
- Widget diperbarui saat waktu/tanggal berubah dan melalui alarm berkala.
- Tombol refresh pada panel widget.

## Build
Build APK debug melalui GitHub Actions: buka tab **Actions**, jalankan workflow **Android CI**, lalu unduh artefak `app-debug`.

Persyaratan build: JDK 17, Android SDK 35, Gradle 8.9.

## Memasang widget
1. Instal APK.
2. Tekan lama layar utama Android.
3. Pilih Widget.
4. Cari **Jam Kalender Krdrx** lalu seret ke layar utama.
5. Atur ukuran widget agar mendekati rasio lebar 2:1.

## Catatan pembaruan
Android mengatur pembatasan proses latar belakang. Pembaruan alarm satu menit bersifat inexact, sehingga sistem dapat menundanya terutama saat Doze mode.
