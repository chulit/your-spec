# 03: CPU detail

**What to build:** Layar CPU menampilkan topologi cluster (little/big/prime), kapasitas tiap cluster, frekuensi min/max/current per core, governor/policy, fitur CPU, dan grafik load per core.

**Blocked by:** 02 (Dashboard live metrics & health ring).

**Status:** ready-for-human

- [x] Data topologi dan frekuensi terbaca dari `/proc` dan sysfs dengan fallback yang jelas.
- [x] Grafik load per core memakai delta `/proc/stat` dan stabil tanpa lonjakan palsu.
- [x] Governor dan policy frekuensi ditampilkan per cluster.
- [x] Status `UNAVAILABLE`/`ERROR` muncul bila sysfs tidak dapat dibaca.
- [x] Unit test parser memakai fixture teks `/proc/cpuinfo`, `/proc/stat`, dan cpufreq.

## Comments

- 2026-12-11: Implemented. `AndroidDeviceRepository.cpuDetail()` reads cluster topology + governor + freq from `/sys/devices/system/cpu/cpufreq/policy*` and per-core freq from `cpu*/cpufreq`, with `/proc/cpuinfo` for hardware/arch/BogoMIPS/features; missing values render as `Tidak tersedia` via `Metric.missing()`, empty detail maps to `CpuUiState.Unavailable`. Per-core load is a live bar (`LinearProgressIndicator`) fed by `/proc/stat` per-core deltas. Parser unit tests with text fixtures: `ProcCpuInfoTest`, `ProcStatTest`, `CpuFreqTest`.
- 2026-12-11 (finishing fixes): `cpuDetail()` sampled the first frame immediately after `previous`, so the first load divided by a near-zero delta and spiked to 0%/100% on first paint — now delay-then-sample like `liveMetrics()`. Per-core freq now falls back to the owning policy's freq when the kernel only exposes the policy dir (no `cpu*/cpufreq`). Added `CpuViewModelTest` (Loading → Content, live update, empty → Unavailable, repository error → Unavailable with reason, stop ignores later samples); `FakeDeviceRepository` gained a `cpuDetail` constructor param for it.
- Catatan: "grafik load per core" diwujudkan sebagai bar live per core, bukan chart deret-waktu — kalau mau sparkline histori, itu tiket lanjutan.
- Verifikasi BELUM dijalankan dari sesi ini (tidak ada shell di Mac dari sini): jalankan `./gradlew :app:testDebugUnitTest :app:lintDebug` dan `./gradlew :app:connectedDebugAndroidTest`, lalu cek tab Perangkat > CPU di emulator/perangkat.
