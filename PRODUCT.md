# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

- **Primary:** Pemilik perangkat pribadi serta developer dan *power-user* Android yang menginstal aplikasi melalui sideload atau GitHub Releases OTA (`chulit/your-spec`).
- **Job & situation:** Memantau kondisi perangkat secara real-time (CPU, GPU, RAM, baterai, thermal), menginspeksi spesifikasi hardware dan izin aplikasi, menjalankan alat diagnostik sistem/jaringan, serta mengukur performa lewat benchmark lokal.

## Product Purpose

Memberikan visibilitas penuh atas kondisi hardware, sistem, jaringan, dan performa perangkat Android tanpa paywall, akun, iklan, atau telemetri. Keberhasilan berarti pengguna dapat memeriksa metrik yang jujur, mendiagnosis masalah perangkat/jaringan, dan membandingkan hasil benchmark lokal dalam satu aplikasi Material You yang ringan.

## Positioning

- **100% offline & zero telemetry:** Tidak ada backend, akun, analytics, crash reporting eksternal, atau iklan; satu-satunya akses jaringan pengguna adalah utilitas jaringan lokal (LAN/ping/DNS/port) dan pemeriksaan rilis OTA opsional ke GitHub Releases.
- **Semua fitur terbuka tanpa billing:** Task manager, wakelocks, screen time, network usage, permissions explorer, network mapper, Wi-Fi scanner, GNSS, logcat, manifest explorer, floating overlay, widget, dan benchmark labs tersedia penuh.
- **Kejujuran sumber data:** Setiap metrik membawa status eksplisit (`Available`, `Unavailable`, `PermissionRequired`, `PrivilegeRequired`, `Error`) dan tidak pernah menampilkan angka palsu atau fallback fiktif.

## Operating Context

- **Distribusi & pembaruan:** Sideload APK bertanda tangan yang dibangun otomatis lewat GitHub Actions dengan Semantic Versioning berbasis *Conventional Commits*, serta pembaruan OTA in-app melalui GitHub Releases.
- **Lingkungan perangkat:** Android 10+ (`minSdk = 29`, `targetSdk = 36`), mencakup perangkat non-root maupun perangkat dengan Shizuku/root.
- **Bahasa produk:** Bahasa Indonesia sebagai bahasa antarmuka utama saat ini, dengan rencana penambahan dukungan Bahasa Inggris di masa depan (kode dan identifier tetap Bahasa Inggris).

## Capabilities and Constraints

- **Stack teknis:** Single-module `:app`, Kotlin, Jetpack Compose, Material 3 / Material You (`dynamicColor` pada Android 12+ dengan palet fallback), manual DI di `AppContainer`, SQLite lokal (`battery_sample`, `app_usage_daily`, `bench_run`), dan `SharedPreferences` (`AppPreferencesStore`).
- **Arsitektur data:** `DeviceRepository` sebagai satu-satunya pintu data ke domain/UI; `FakeDeviceRepository` sebagai test double deterministik.
- **Batasan sistem Android:** Pembacaan `/proc/stat`, daftar proses berjalan, service, dan wakelock dapat dibatasi oleh SELinux/Android 10+ pada perangkat non-privilege; aplikasi wajib menurunkan detail secara jujur dengan panduan izin/privilege (`NONE | SHIZUKU | ROOT`).
- **Belum diputuskan:** Pengubahan `applicationId` (`dev.kholid.deviceinfo`) ke namespace baru atau penambahan *string resources* Bahasa Inggris (`values-en`).

## Brand Commitments

- **Nama produk:** YourSpec.
- **Integritas aset:** Seluruh implementasi, ikon, dan kode dibangun mandiri tanpa menyalin aset atau kode aplikasi pihak ketiga.

## Evidence on Hand

- Aplikasi fungsional lengkap untuk seluruh 5 tab (`Dashboard`, `Hardware`, `Tools`, `Benchmark`, `Settings`), *floating monitor service*, dan *home screen widget* beserta unit test pada `app/src/test/`.
- Spesifikasi awal dan daftar tiket terdokumentasi di `.scratch/deviceinfo/spec.md` dan `.scratch/deviceinfo/issues/`.
- Belum ada screenshot uji perangkat fisik atau `DESIGN.md` formal.

## Product Principles

1. **Kejujuran data di atas segalanya:** Tampilkan status `Unavailable`, `PermissionRequired`, atau `PrivilegeRequired` dengan langkah pemulihan yang jelas, bukan angka nol atau tebakan.
2. **Privasi mutlak:** Semua data historis baterai, pemakaian aplikasi, dan skor benchmark tetap tersimpan lokal di perangkat.
3. **Degradasi anggun (graceful degradation):** Fitur lanjutan memanfaatkan Shizuku/root bila tersedia, tetapi aplikasi tetap penuh guna dan tidak crash pada perangkat standar tanpa izin khusus.
4. **Efisiensi daya & responsivitas:** Sampling berhenti otomatis saat layar/layar overlay mati dan operasi berat berjalan di background dengan opsi pembatalan.

## Accessibility & Inclusion

- Target sentuh minimum 48×48 dp, kontras mengikuti token Material 3 (light & dark), `contentDescription` untuk grafik/gauge, dukungan *font scale* sistem, dan penghormatan terhadap pengaturan *Remove animations* (`ANIMATOR_DURATION_SCALE`).
