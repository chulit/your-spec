# 04: GPU detail

**What to build:** Layar GPU menampilkan vendor/renderer, versi dan ekstensi OpenGL ES, perangkat dan versi Vulkan, serta frekuensi/utilisasi GPU bila sysfs tersedia.

**Blocked by:** 02 (Dashboard live metrics & health ring).

**Status:** ready-for-human

- [x] Vendor, renderer, dan versi GL ES terbaca tanpa membuat konteks yang bocor.
- [x] Daftar perangkat Vulkan dan versi API ditampilkan bila didukung.
- [x] Frekuensi/utilisasi GPU ditampilkan dari sysfs dengan status bila tidak ada.
- [x] UI tetap aman saat perangkat tidak mendukung Vulkan.
- [x] Unit test memetakan hasil kosong/tidak didukung ke state yang benar.

## Comments

- 2026-12-11: Implemented. `probeGlEs()` reads GL strings via a throwaway 1x1 pbuffer EGL context (ES 3, fallback ES 2; unbind + destroy surface/context + terminate in `finally`, no leak) once per `gpuDetail()` flow; sysfs freq/util re-read every 1 s. Vulkan support + highest API version (1.0–1.3) via `PackageManager.FEATURE_VULKAN_HARDWARE_VERSION` probe. Sysfs: Adreno `kgsl-3d0` (`gpuclk`, `min/max_gpuclk`, `gpu_busy_percentage`), fallback Mali `misc/mali0/device/clock`; all missing → `Tidak tersedia`. `GpuViewModel`/`GpuDetailScreen` mirror the CPU pattern (Loading/Content/Unavailable, stop on background). Tab Perangkat is now a hub (CPU + GPU); both detail screens got a TopAppBar + back, and the Hardware bottom item stays selected on sub-routes.
- Batasan jujur: tidak ada API Java publik untuk enumerasi perangkat fisik Vulkan — entri perangkat tunggal memakai nama renderer GL (GPU fisik yang sama), dicatat di kode; versi Vulkan hanya di-probe sampai 1.3; jumlah core GPU tidak ditampilkan (tidak ada sumber yang andal); path sysfs (terutama `min/max_gpuclk` kgsl dan `clock` Mali) best-effort dan belum dites di perangkat nyata.
- Tests: `GpuSysfsTest` (parser + fixture Adreno/Mali/kosong), `VulkanProbeTest` (versi tertinggi + format), `GpuViewModelTest` (6 test: Loading → Content, update, kosong → Unavailable, error → Unavailable, stop, `isEmpty`). `CpuViewModelTest` test-double diperbarui untuk method interface baru `gpuDetail()`.
- Verifikasi BELUM dijalankan dari sesi ini (tidak ada shell di Mac dari sini): jalankan `./gradlew :app:testDebugUnitTest :app:lintDebug` dan `./gradlew :app:connectedDebugAndroidTest`, lalu cek tab Perangkat > GPU di emulator/perangkat (khususnya EGL di perangkat nyata vs emulator).
- Commit tiket 03 dulu sebelum commit tiket 04, supaya tetap satu commit per tiket.
