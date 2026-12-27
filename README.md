# Catatin — milestone 1
Kerangka project, workflow build, catatan teks (buat, edit, hapus, cari, pin, simpan otomatis).

**Status: belum pernah di-build atau dites.**

Push isi folder ini ke root repo GitHub; APK ada di tab Actions > artifact `apk`, ukurannya di ringkasan run.
APK release belum ditandatangani (belum bisa dipasang); pakai APK debug. Target < 8 MB dinilai dari release.

## Keputusan
- Package `id.riicode.catatin`.
- Tanpa Gradle wrapper; workflow memasang Gradle 8.11.1.
- Jsoup dan Haze ditambahkan saat dipakai (preview link, liquid glass).
- Versi dependensi dipilih dari yang sudah dikenal, belum dicek yang terbaru.
- Kartu memakai lapisan gelap di bawah isi putih demi kontras teks.
- `exportSchema=false` untuk versi 1; aktifkan sebelum skema diubah.
