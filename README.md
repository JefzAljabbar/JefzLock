# JefzLock

Kunci layar berpola dengan layar hitam redup yang tetap menyala, untuk menjaga Winlator/MT4 tetap berjalan.
Push ke branch `main` -> GitHub Actions membangun APK dan membuat Release otomatis (unduh `JefzLock.apk` di tab Releases).
Update cukup dipasang di atas versi lama, tanpa uninstall (kecuali dari versi sebelum 2.2, lihat catatan di bawah).

## Riwayat versi

### 2.4
- Ketuk dua kali saat terkunci: warna dibalik (latar putih) dan kecerahan maksimum, untuk membuka di bawah terik matahari. Ketuk dua kali lagi untuk kembali ke hitam redup. Setelah dibuka dengan pola, tampilan kembali redup di kunci berikutnya.
- Ketukan biasa (satu titik) tidak lagi dianggap pola salah.

### 2.3
- Ikon aplikasi (gembok dengan pola 3x3).
- Pintasan "Kunci JefzLock" kini muncul di menu Pintasan (Shortcuts) Nova Launcher lewat CREATE_SHORTCUT, juga sebagai pintasan tekan-lama pada ikon JefzLock. Memilih ini langsung mengunci, tanpa membuka app.

### 2.2
- Perbaikan build GitHub: langkah `setup-android` dihapus (error "Failed to find package 'tools'"), SDK bawaan runner dipakai.
- Tanda tangan APK sekarang tetap (`jefz.keystore`) dan versionCode naik otomatis, jadi update bisa dipasang tanpa uninstall.
- Catatan: pemasangan pertama versi 2.2 tetap perlu uninstall versi lama yang pernah dipasang dari build sebelumnya.

### 2.1
- Tambah pintasan "Kunci JefzLock" (tanpa tampilan) untuk gestur Nova Launcher.

### 2.0
- Lockscreen pengganti dengan pola sendiri, mode layar hitam redup yang tetap menyala.
- Layanan otomatis jalan lagi setelah HP restart.

### 1.0
- Versi awal: layar hitam dan tahan 3 detik untuk membuka.
