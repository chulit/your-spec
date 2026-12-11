# 02: Dashboard live metrics & health ring

**What to build:** Dashboard menampilkan gauge CPU load, RAM, baterai, dan suhu yang bergerak real-time, plus health ring yang merangkum baterai, thermal, storage, dan RAM. Pembaruan berhenti saat layar tidak terlihat.

**Blocked by:** 01 (App shell Material You + Dashboard identity).

**Status:** ready-for-human

- [x] Gauge dan health ring diperbarui minimal 1 Hz dari `DeviceRepository`.
- [x] Nilai yang tidak tersedia ditampilkan sebagai status, bukan angka 0.
- [x] Pembacaan berhenti saat halaman tidak aktif dan tidak ada kebocoran listener.
- [x] Unit test memverifikasi transisi state live, termasuk saat salah satu metrik error.
- [x] UI test menampilkan gauge dari state fake.

## Comments

- 2026-12-11: Implemented with `DeviceRepository.liveMetrics()` sampling every 1 s from `/proc/stat`, `ActivityManager`, `BatteryManager`, `StatFs`, and `PowerManager`. Verified `./gradlew :app:testDebugUnitTest` (13 tests), `:app:lintDebug`, and `./gradlew :app:connectedDebugAndroidTest` (2 Compose tests on API 31 emulator).
- 2026-12-11: Manual check on the API 31 emulator: `/proc/stat` is blocked for apps, so the CPU gauge correctly shows `Tidak tersedia` instead of a fake 0%; RAM, battery, temperature and health ring render live. Privileged CPU sampling is a later ticket.
