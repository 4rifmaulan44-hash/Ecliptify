# Ecliptify

[![Lisensi MIT](https://img.shields.io/badge/license-MIT-28765B)](LICENSE)

Ecliptify menampilkan nama paket dan kelas jendela Android yang sedang aktif di panel melayang. Gunakan saat menguji perpindahan layar tanpa bolak-balik ke terminal.

<img src="docs/glass.png" width="320" alt="Tampilan Ecliptify 1.1 dengan pratinjau panel bening dan pengaturan ukuran teks">

## Cara pakai

1. Instal APK di Android 7.0 (API 24) atau lebih baru.
2. Pilih **Buka aksesibilitas**, cari **Ecliptify**, lalu aktifkan layanan jika setuju.
3. Buka aplikasi lain. Geser panel untuk memindahkannya atau ketuk untuk menyalin kedua baris.
4. Di Ecliptify, atur ukuran teks, kepekatan, dan warna panel. Ketuk entri riwayat untuk menyalinnya.

**Jeda pemantauan** menyembunyikan panel dan menghapus riwayat. Pilih **Lanjutkan** untuk menampilkan panel kembali. Untuk mencabut akses sepenuhnya, matikan layanan di pengaturan Android.

## Privasi dan batasan

Layanan menerima perubahan jendela melalui `TYPE_WINDOW_STATE_CHANGED`. Android kadang melaporkan kelas dialog atau komponen sistem sebagai pengganti nama activity. Aplikasi tidak meminta izin internet atau akses ke isi tampilan. Maksimal 20 entri disimpan di RAM. Teks yang disalin masuk ke papan klip sistem.

Efek kaca halaman pengaturan memakai latar buatan aplikasi. Panel di atas aplikasi lain memakai transparansi tanpa merekam layar.

## Build debug

Gunakan Bash, Python 3, JDK 17, Android SDK Platform 30 dan Build Tools 30.0.3. Arahkan `JAVA_HOME` ke JDK dan `ANDROID_HOME` ke SDK. Jalankan dari direktori proyek.

```sh
bash build.sh
```

Hasilnya ada di `build/Ecliptify-debug.apk`. Skrip memeriksa tanda tangan APK dan menjalankan pemeriksaan alignment jika zipalign tersedia.

Untuk lingkungan Android ARM, gunakan biner aapt yang cocok dengan perangkat. Ganti lokasi alat lewat variabel berikut bila perlu.

| Variabel | Isi |
| --- | --- |
| ECLIPTIFY_SDK | Direktori SDK |
| ECLIPTIFY_JDK | Direktori JDK |
| ECLIPTIFY_AAPT | Lokasi biner aapt |
| ECLIPTIFY_ZIPALIGN | Lokasi biner zipalign |
| ECLIPTIFY_R8 | Lokasi r8.jar atau d8.jar |

Kunci debug dibuat lokal di `build/signing/`. Simpan kunci yang sama untuk memperbarui instalasi sebelumnya. Jangan pakai kunci debug untuk distribusi produksi.

## Struktur kode

- [Main.java](src/Main.java) mengelola kontrol, pratinjau, dan daftar riwayat.
- [Lens.java](src/Lens.java) menangani event aksesibilitas serta panel melayang.
- [Crystal.java](src/Crystal.java) menggambar latar dan lapisan kaca.
- [Konfigurasi layanan](res/xml/lens.xml) menentukan event yang diterima.
- [package_apk.py](tools/package_apk.py) menggabungkan resource dan bytecode.

## Lisensi

Ecliptify menggunakan [Lisensi MIT](LICENSE). Sertakan pemberitahuan hak cipta dan teks lisensi saat membagikan salinan atau bagian substansial dari kode ini.
