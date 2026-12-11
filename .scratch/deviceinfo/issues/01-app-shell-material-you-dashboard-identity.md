# 01: App shell Material You + Dashboard identity

**What to build:** Aplikasi bisa dibuka dan menampilkan identitas perangkat (manufacturer, model, SoC, versi Android, patch keamanan) di Dashboard, dengan navigasi 5 tab dan tema Material You yang mengikuti wallpaper. Semua data lewat `DeviceRepository`; tersedia `FakeDeviceRepository` untuk test.

**Blocked by:** None (can start immediately).

**Status:** ready-for-agent

- [ ] Project berjalan dengan package sendiri, minSdk 29, target/compile SDK 36, Compose.
- [ ] Dynamic color aktif di API 31+ dan fallback palet M3 valid di API 29–30.
- [ ] Navigasi bawah 5 tab (Dashboard, Hardware, Tools, Benchmark, Settings) dan state antar tab terjaga.
- [ ] Dashboard menampilkan identitas perangkat dari repository, termasuk status `UNAVAILABLE` bila data tidak ada.
- [ ] Unit test ViewModel dengan fake repository membuktikan state Loading → Content → Unavailable.
