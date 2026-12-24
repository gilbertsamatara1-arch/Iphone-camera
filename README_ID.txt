GS iPhone Camera Pro — proyek awal Android

Target: Samsung Galaxy A06 4G (SM-A065F/DS), Android 16.
Package: com.gilbert.gsiphonecamera

STATUS:
Ini adalah SOURCE PROJECT Android Studio, bukan APK siap instal.
APK belum dikompilasi atau diuji pada perangkat fisik.

Fitur prototipe yang sudah disiapkan:
- Preview kamera belakang
- Ambil foto kualitas prioritas
- Simpan foto ke Pictures/GS_iPhone_Camera
- Rekam video FHD dan simpan ke Movies/GS_iPhone_Camera
- Toggle torch/flash
- Tombol zoom 1x dan percobaan 0.5x sesuai kemampuan kamera

Belum diimplementasikan:
- Pemrosesan warna/saturasi/ketajaman ala iPhone
- Live Photo sesungguhnya (foto + klip pendek)
- Stabilisasi video aktif yang terverifikasi
- Flash biru sebagai efek pascaproses
- Pemilihan lensa ultra-wide fisik; 0.5x hanya bisa jika perangkat benar-benar menyediakan kamera/lensa yang mendukungnya.

CARA BUILD:
1. Ekstrak ZIP.
2. Buka folder GS_iPhone_Camera_Pro lewat Android Studio versi terbaru.
3. Pastikan Android SDK Platform 36 terpasang.
4. Tunggu Gradle Sync selesai.
5. Pilih Build > Build Bundle(s) / APK(s) > Build APK(s).
6. APK debug biasanya ada di app/build/outputs/apk/debug/app-debug.apk.

Catatan kompatibilitas:
Kompilasi membutuhkan Android Studio, Android SDK 36, JDK yang didukung, dan koneksi internet untuk mengunduh dependensi Gradle. Uji pada Galaxy A06 sebelum distribusi.
