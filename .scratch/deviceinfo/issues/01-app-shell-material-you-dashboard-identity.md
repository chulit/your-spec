# 01: App shell Material You + Dashboard identity

**What to build:** Aplikasi bisa dibuka dan menampilkan identitas perangkat (manufacturer, model, SoC, versi Android, patch keamanan) di Dashboard, dengan navigasi 5 tab dan tema Material You yang mengikuti wallpaper. Semua data lewat `DeviceRepository`; tersedia `FakeDeviceRepository` untuk test.

**Blocked by:** None (can start immediately).

**Status:** ready-for-human

- [x] Project berjalan dengan package sendiri, minSdk 29, target/compile SDK 36, Compose.
- [x] Dynamic color aktif di API 31+ dan fallback palet M3 valid di API 29–30.
- [x] Navigasi bawah 5 tab (Dashboard, Hardware, Tools, Benchmark, Settings) dan state antar tab terjaga.
- [x] Dashboard menampilkan identitas perangkat dari repository, termasuk status `UNAVAILABLE` bila data tidak ada.
- [x] Unit test ViewModel dengan fake repository membuktikan state Loading → Content → Unavailable.

## Comments

- 2026-12-11: Implemented in d7ce5fd, with review follow-ups. Verified `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`. Tab labels translated to Indonesian; `ShellExecutor`/`SystemPropertyReader` replace the direct `ProcessBuilder` call; unavailable state now renders the underlying `DataStatus`; repository errors are mapped to `DataStatus.Error`.
