# Pembuka File APK — APK Aja

Aplikasi Android offline buatan [APK Aja](https://apkaja.com/apk/pembuka-apk/). Hanya memasang APK yang kamu percayai. Periksa SHA-256 sertifikat jika APK dikirim orang lain. Tanpa iklan, tanpa pelacakan.

## Fitur

- **Membuka dan memeriksa file APK**: pilih file `.apk` dari penyimpanan, aplikasi menampilkan nama aplikasi, nama paket, versi (name + kode), minSdk/targetSdk, ukuran file, izin yang diminta, dan **SHA-256 sertifikat penandatangan**.
- **Memasang APK** langsung dari layar yang sama lewat PackageInstaller sesi (tanpa perlu mengatur ulang file) — cukup izinkan “Pasang aplikasi tak dikenal” untuk Pembuka File APK.
- Membaca **ikon aplikasi** di dalam APK dan menampilkan ringkasan jumlah izin; cocok untuk mengecek file APK kiriman orang lain sebelum dipasang.
- Semua proses berjalan lokal di HP; **tanpa iklan, tanpa internet, tanpa pelacakan**.
- APK yang boleh dipilih bebas (dari browser, WhatsApp, atau file manager) — aplikasi tidak mengunduh apa pun dari internet.

## Patokan perhitungan

| Bagian | Patokan |
|---|---|
| Info baca | PackageManager.getPackageArchiveInfo() — label, paket, versionName, longVersionCode, minSdk, targetSdk, izin |
| Sertifikat | SHA-256 dari SigningInfo (API 28+) atau signatures (API 24–27) |
| Pemasangan | PackageInstaller.Session MODE_FULL_INSTALL + commit PendingIntent |
| Berkas sementara | APK disalin ke folder cache aplikasi (dihapus saat aplikasi ditutup/di-cache ulang) |



## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-apkopener-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/pembuka-apk/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-apkopener-1.0.0.apk
```

Bandingkan dengan isi `apkaja-apkopener-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.apkopener` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | REQUEST_INSTALL_PACKAGES |
| Ukuran APK | lihat aset rilis |

## Privasi

Aplikasi tidak punya izin internet. File APK hanya dibaca di perangkat lalu disalin ke cache internal untuk dibaca PackageManager dan dipasang; tidak ada yang diunggah ke server.

## Struktur proyek

```
AndroidManifest.xml          manifest
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
src/com/apkaja/apkopener/MainActivity.java
```

Aplikasi ini ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/apkopener-1.0.0.apk + dist/apkopener-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**APK File Opener & Installer** — offline Android app to inspect an APK (label, package, version, SDK levels, size, permissions, signer SHA-256) and install it via PackageInstaller session. No ads, no internet. MIT.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)
