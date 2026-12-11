# SPEC — DeviceInfo (personal rebuild of DevCheck with Pro features unlocked)

> Status: draft spec untuk implementasi.
> Bahasa produk: Indonesia (UI string), kode & identifier: Inggris.
> Referensi analisis: `ANALYSIS-DevCheck-6.74.md`. Rencana build: `PLAN.md`.

---

## Problem Statement

Saya memakai aplikasi info perangkat (DevCheck) untuk memantau kondisi HP: CPU/GPU, RAM, storage, baterai, thermal, sensor, dan menjalankan benchmark. Masalahnya:

1. Banyak fitur yang saya butuhkan (monitoring baterai, floating monitor, widget, task manager, wakelock, network tools, screen time, permissions explorer, benchmark labs, run timeline) dikunci di balik langganan Pro.
2. Saya tidak ingin bergantung pada aplikasi pihak ketiga yang mengirim telemetri ke server luar, memakai PairIP/anti-tamper, dan tidak bisa saya sesuaikan.
3. Saya ingin tampilan yang menyatu dengan HP saya (Material You), bukan tema tetap.
4. Saya ingin membangun dan memodifikasi sendiri, untuk dipakai di perangkat pribadi.

## Solution

Membangun aplikasi Android baru dari nol (Kotlin + Jetpack Compose + Material You) yang menyediakan:

- Dashboard kondisi perangkat real-time (health ring, gauge CPU/GPU/RAM/temp).
- Halaman hardware lengkap: CPU, GPU, memory, storage, display, battery, thermal, sensors, camera, connectivity, USB.
- Semua fitur "Pro" dibuka tanpa billing: battery monitoring, floating monitors, widget, task manager, wakelocks, network mapper/utilities, Wi-Fi scanner, network usage, screen time, permissions explorer, GPS status, USB detail, benchmark labs, run timeline.
- Benchmark lokal dengan histori, tanpa leaderboard/server.
- Tema Material You (warna mengikuti wallpaper) dengan fallback untuk Android 10–11.
- 100% offline: tidak ada backend, akun, analytics, atau iklan.

Aplikasi di-sideload ke perangkat sendiri, signing key sendiri, package `dev.kholid.deviceinfo`.

## User Stories

### Fondasi & navigasi
1. Sebagai pengguna, saya ingin aplikasi bisa dibuka tanpa login/akun, sehingga saya langsung bisa melihat info perangkat.
2. Sebagai pengguna, saya ingin navigasi bawah dengan 5 tab (Dashboard, Hardware, Tools, Benchmark, Settings), sehingga semua fitur mudah dijangkau.
3. Sebagai pengguna, saya ingin state halaman tetap hidup saat berpindah tab, sehingga data live tidak reload dari nol.
4. Sebagai pengguna, saya ingin aplikasi berjalan edge-to-edge tanpa tertutup status/navigation bar, sehingga tampilan terasa modern.
5. Sebagai pengguna, saya ingin aplikasi tetap bisa dipakai tanpa izin khusus, dengan fitur yang butuh izin ditandai jelas.

### Dashboard
6. Sebagai pengguna, saya ingin melihat model, SoC, versi Android, dan patch keamanan di kartu utama, sehingga saya tahu perangkat yang sedang dipakai.
7. Sebagai pengguna, saya ingin health ring yang merangkum baterai, thermal, storage, dan RAM, sehingga kondisi keseluruhan terlihat sekali pandang.
8. Sebagai pengguna, saya ingin gauge CPU/GPU/RAM/temperature yang bergerak real-time, sehingga saya bisa memantau beban saat bermain game.
9. Sebagai pengguna, saya ingin melihat proses teratas berdasarkan pemakaian RAM di dashboard, sehingga saya tahu apa yang berat.
10. Sebagai pengguna, saya ingin pull-to-refresh untuk memuat ulang semua metrik, sehingga data bisa dipaksa segar.
11. Sebagai pengguna, saya ingin indikator "data tidak tersedia" saat sensor/API tidak ada, sehingga saya tidak melihat angka palsu.

### CPU
12. Sebagai pengguna, saya ingin melihat jumlah core, cluster (little/big/prime), dan kapasitas tiap cluster, sehingga saya paham topologi CPU.
13. Sebagai pengguna, saya ingin melihat frekuensi min/max/current per core, sehingga saya tahu apakah CPU throttle.
14. Sebagai pengguna, saya ingin melihat governor dan policy frekuensi, sehingga saya paham cara kernel mengatur daya.
15. Sebagai pengguna, saya ingin grafik load per core, sehingga saya bisa melihat distribusi beban.
16. Sebagai pengguna, saya ingin melihat fitur CPU (ABI, flags, BogoMIPS) dari `/proc/cpuinfo`, sehingga spesifikasi teknis tersedia.
17. Sebagai pengguna, saya ingin melihat suhu per core bila tersedia, sehingga saya bisa mendeteksi panas berlebih.

### GPU
18. Sebagai pengguna, saya ingin melihat vendor dan renderer GPU, sehingga saya tahu GPU yang dipakai.
19. Sebagai pengguna, saya ingin melihat versi OpenGL ES dan ekstensinya, sehingga kompatibilitas game jelas.
20. Sebagai pengguna, saya ingin melihat perangkat Vulkan dan versi API, sehingga saya bisa cek dukungan Vulkan.
21. Sebagai pengguna, saya ingin melihat frekuensi dan utilisasi GPU bila sysfs tersedia, sehingga saya bisa memantau beban GPU.
22. Sebagai pengguna, saya ingin melihat jumlah core/unit GPU bila terbaca, sehingga spesifikasi lebih lengkap.

### Memory & storage
23. Sebagai pengguna, saya ingin melihat RAM total, tersedia, cached, dan swap, sehingga saya tahu kondisi memori.
24. Sebagai pengguna, saya ingin melihat daftar proses teratas pemakai RAM, sehingga saya bisa menemukan aplikasi boros.
25. Sebagai pengguna, saya ingin melihat total/terpakai/bebas storage per volume, sehingga saya tahu kapasitas tersisa.
26. Sebagai pengguna, saya ingin melihat tipe filesystem dan apakah volume removable, sehingga saya paham media penyimpanan.
27. Sebagai pengguna, saya ingin melihat estimasi kecepatan baca/tulis dari benchmark disk, sehingga saya tahu kualitas storage.

### Display
28. Sebagai pengguna, saya ingin melihat resolusi, density, dan ukuran layar inci, sehingga spesifikasi layar jelas.
29. Sebagai pengguna, saya ingin melihat refresh rate yang didukung dan yang aktif, sehingga saya bisa cek mode layar.
30. Sebagai pengguna, saya ingin melihat dukungan HDR dan color gamut, sehingga saya tahu kemampuan panel.
31. Sebagai pengguna, saya ingin melihat posisi cutout/notch, sehingga layout info akurat.

### Baterai
32. Sebagai pengguna, saya ingin melihat level, suhu, tegangan, dan arus sekarang, sehingga saya tahu kondisi pengisian.
33. Sebagai pengguna, saya ingin melihat kapasitas desain vs kapasitas terukur, sehingga saya bisa memperkirakan health baterai.
34. Sebagai pengguna, saya ingin melihat cycle count bila tersedia, sehingga saya tahu usia pemakaian.
35. Sebagai pengguna, saya ingin melihat status health dari sistem, sehingga saya mendapat peringatan resmi.
36. Sebagai pengguna, saya ingin melihat grafik histori level/suhu/arus, sehingga saya bisa melihat pola pemakaian.
37. Sebagai pengguna, saya ingin histori baterai tersimpan lokal dan bisa difilter 1H/24H/7D, sehingga analisis jangka panjang mungkin.

### Thermal
38. Sebagai pengguna, saya ingin melihat status thermal Android, sehingga saya tahu apakah perangkat throttling.
39. Sebagai pengguna, saya ingin melihat suhu tiap zona thermal, sehingga saya bisa memantau komponen tertentu.
40. Sebagai pengguna, saya ingin melihat thermal headroom, sehingga saya tahu seberapa dekat ke batas.
41. Sebagai pengguna, saya ingin peringatan visual saat suhu tinggi, sehingga saya bisa berhenti menjalankan beban berat.

### Sensor
42. Sebagai pengguna, saya ingin melihat daftar semua sensor beserta vendor dan tipe, sehingga saya tahu hardware sensor.
43. Sebagai pengguna, saya ingin melihat nilai live sensor (3 axis + timestamp), sehingga saya bisa menguji sensor.
44. Sebagai pengguna, saya ingin sensor dikelompokkan (motion/position/environment), sehingga mudah dicari.
45. Sebagai pengguna, saya ingin bisa pause/resume pembacaan sensor, sehingga tidak boros baterai.

### Kamera
46. Sebagai pengguna, saya ingin melihat daftar kamera (depan/belakang), sehingga saya tahu konfigurasi kamera.
47. Sebagai pengguna, saya ingin melihat resolusi sensor, aperture, focal length, dan zoom maksimum, sehingga spesifikasi kamera jelas.
48. Sebagai pengguna, saya ingin melihat dukungan OIS/AF/flash, sehingga saya tahu kemampuan kamera.
49. Sebagai pengguna, saya ingin data kamera yang tidak tersedia ditandai "tidak diketahui", sehingga tidak menampilkan spek karangan.

### Konektivitas & USB
50. Sebagai pengguna, saya ingin melihat status Wi-Fi (SSID, IP, standar, band, keamanan), sehingga koneksi saat ini jelas.
51. Sebagai pengguna, saya ingin scan jaringan Wi-Fi sekitar (SSID, channel, band, RSSI, security), sehingga saya bisa memilih channel terbaik.
52. Sebagai pengguna, saya ingin melihat versi dan fitur Bluetooth, sehingga saya tahu dukungan codec/peripheral.
53. Sebagai pengguna, saya ingin melihat status NFC, IR blaster, dan biometrik, sehingga saya tahu fitur perangkat.
54. Sebagai pengguna, saya ingin melihat info SIM, operator, dan eSIM/dual SIM, sehingga info seluler lengkap.
55. Sebagai pengguna, saya ingin melihat perangkat USB yang terpasang (gamepad, audio, drive), sehingga saya tahu apa yang terhubung.
56. Sebagai pengguna, saya ingin melihat detail GPS (satelit terlihat/dipakai, akurasi, TTFF), sehingga saya bisa cek kualitas sinyal.

### Tools (Pro unlocked)
57. Sebagai pengguna, saya ingin melihat daftar proses berjalan dengan PID dan memori, sehingga saya bisa memantau beban sistem.
58. Sebagai pengguna, saya ingin melihat service berjalan per aplikasi, sehingga saya tahu apa yang aktif di background.
59. Sebagai pengguna, saya ingin melihat wakelock dan alarm yang aktif, sehingga saya bisa menemukan penyebab baterai boros.
60. Sebagai pengguna, saya ingin melihat screen time per aplikasi hari ini dan 7 hari, sehingga saya tahu kebiasaan pemakaian.
61. Sebagai pengguna, saya ingin melihat pemakaian data per aplikasi (7/30 hari), sehingga saya bisa menghemat kuota.
62. Sebagai pengguna, saya ingin melihat izin yang diminta tiap aplikasi, sehingga saya bisa audit privasi.
63. Sebagai pengguna, saya ingin scan perangkat di jaringan lokal (IP, MAC, hostname, vendor OUI), sehingga saya tahu siapa yang terhubung.
64. Sebagai pengguna, saya ingin menjalankan ping, traceroute, DNS lookup, dan cek port TCP, sehingga saya bisa mendiagnosis koneksi.
65. Sebagai pengguna, saya ingin membaca logcat dengan filter level/tag, sehingga saya bisa debug masalah.
66. Sebagai pengguna, saya ingin melihat manifest aplikasi lain (activity/service/permission), sehingga saya bisa memeriksa paket.
67. Sebagai pengguna, saya ingin mengekspor data perangkat ke JSON/CSV, sehingga saya bisa menyimpan arsip.

### Benchmark
68. Sebagai pengguna, saya ingin menjalankan benchmark CPU, memory, disk, dan GPU, sehingga saya punya skor pembanding.
69. Sebagai pengguna, saya ingin melihat progres dan fase benchmark saat berjalan, sehingga saya tahu prosesnya tidak hang.
70. Sebagai pengguna, saya ingin membatalkan benchmark kapan saja, sehingga saya tidak terkunci.
71. Sebagai pengguna, saya ingin melihat ringkasan skor per kategori dan skor total, sehingga hasil mudah dibaca.
72. Sebagai pengguna, saya ingin melihat timeline thermal/baterai/CPU selama run, sehingga saya tahu apakah perangkat throttle.
73. Sebagai pengguna, saya ingin mengatur subtes, jumlah repeat, dan cooldown (Lab), sehingga saya bisa menguji bagian tertentu.
74. Sebagai pengguna, saya ingin menjalankan stress test dengan durasi tertentu, sehingga saya bisa menguji stabilitas.
75. Sebagai pengguna, saya ingin histori benchmark tersimpan dan bisa dibandingkan antar-run, sehingga saya bisa melihat perubahan performa.
76. Sebagai pengguna, saya ingin peringatan saat storage tidak cukup untuk tes disk, sehingga run tidak gagal di tengah.

### Overlay & widget
77. Sebagai pengguna, saya ingin menampilkan overlay monitor CPU/GPU/RAM/temp di atas aplikasi lain, sehingga saya bisa memantau saat bermain.
78. Sebagai pengguna, saya ingin memilih metrik yang tampil di overlay, sehingga tidak mengganggu layar.
79. Sebagai pengguna, saya ingin menggeser dan menyimpan posisi overlay, sehingga nyaman dipakai.
80. Sebagai pengguna, saya ingin overlay berhenti otomatis saat layar mati, sehingga hemat baterai.
81. Sebagai pengguna, saya ingin widget baterai/RAM/storage/temp di home screen, sehingga info terlihat tanpa membuka app.

### Tema & pengaturan
82. Sebagai pengguna, saya ingin UI Material You yang warnanya mengikuti wallpaper, sehingga aplikasi terasa menyatu dengan sistem.
83. Sebagai pengguna, saya ingin bisa mematikan warna dinamis dan memilih aksen, sehingga saya punya kontrol.
84. Sebagai pengguna, saya ingin mode terang/gelap mengikuti sistem, sehingga nyaman di berbagai kondisi.
85. Sebagai pengguna, saya ingin memilih satuan suhu °C/°F, sehingga sesuai kebiasaan.
86. Sebagai pengguna, saya ingin mengatur interval sampling baterai, sehingga bisa menyeimbangkan detail vs hemat daya.
87. Sebagai pengguna, saya ingin melihat status izin (usage access, overlay, lokasi) dan cara memperbaikinya, sehingga fitur bisa diaktifkan.
88. Sebagai pengguna, saya ingin melihat status Shizuku/root dan memilih mode privilege, sehingga Tools lanjutan bisa dipakai bila tersedia.

### Privasi & kualitas
89. Sebagai pengguna, saya ingin aplikasi tidak mengirim data ke internet, sehingga privasi terjaga.
90. Sebagai pengguna, saya ingin aplikasi tetap berfungsi offline penuh, sehingga tidak butuh koneksi.
91. Sebagai pengguna, saya ingin setiap nilai yang gagal dibaca menampilkan alasan (izin/hardware), sehingga saya tidak bingung.
92. Sebagai pengguna, saya ingin aplikasi tidak crash saat hardware tertentu tidak ada, sehingga tetap bisa dipakai di perangkat lain.
93. Sebagai pengguna, saya ingin aplikasi hemat baterai saat di background, sehingga monitoring tidak menguras daya.
94. Sebagai pengguna, saya ingin teks dan tombol mudah dibaca/ditekan (aksesibilitas), sehingga nyaman dipakai.
95. Sebagai pengguna, saya ingin aplikasi bisa di-sideload dan di-update manual dengan aman, sehingga saya memegang kendali penuh.

## Implementation Decisions

### Produk & batasan
- Package `dev.kholid.deviceinfo`; signing key sendiri; hanya sideload (bukan Play).
- Tidak ada backend, akun, billing, analytics, crash reporting, atau iklan.
- Tidak memakai ulang kode/aset/resource/nama DevCheck. Semua implementasi baru.
- minSdk 29, targetSdk 36, compileSdk 36, Kotlin, Jetpack Compose, Material 3 / Material You.

### Arsitektur
- Single module `:app`, package per fitur, layer `data/domain/ui`.
- **Satu seam utama:** interface `DeviceRepository` menjadi satu-satunya pintu data perangkat ke domain/UI.
- Semua sumber data (Android API, `/proc`, `/sys`, `dumpsys`, Shizuku/root) diimplementasikan di belakang `DeviceRepository` (implementasi produksi) dan `FakeDeviceRepository` (test).
- `DeviceRepository` mengembalikan `Flow` untuk data live dan `suspend` untuk snapshot/aksi.
- ViewModel hanya bergantung pada `DeviceRepository`; UI hanya bergantung pada state ViewModel.
- Manual DI di `AppContainer` (tanpa Hilt di v1).

### Interface kontrak (inti)
```kotlin
interface DeviceRepository {
    fun deviceSnapshot(): Flow<DeviceSnapshot>
    fun cpu(): Flow<CpuInfo>
    fun gpu(): Flow<GpuInfo>
    fun memory(): Flow<MemoryInfo>
    fun storage(): Flow<List<StorageVolume>>
    fun display(): Flow<DisplayInfo>
    fun battery(): Flow<BatteryInfo>
    fun thermal(): Flow<ThermalInfo>
    fun sensors(): Flow<List<SensorInfo>>
    fun sensorReadings(type: Int): Flow<SensorReading>
    fun cameras(): Flow<List<CameraInfo>>
    fun connectivity(): Flow<ConnectivityInfo>
    fun usbDevices(): Flow<List<UsbDeviceInfo>>
    fun processes(): Flow<List<ProcessInfo>>
    fun wakelocks(): Flow<List<WakelockInfo>>
    fun screenTime(range: TimeRange): Flow<List<AppUsage>>
    fun networkUsage(range: TimeRange): Flow<List<AppNetworkUsage>>
    fun permissionsAudit(): Flow<List<AppPermissions>>
    fun scanLan(): Flow<LanScanResult>
    suspend fun networkProbe(request: NetworkProbeRequest): NetworkProbeResult
    fun nearbyWifi(): Flow<List<WifiNetwork>>
    fun gnssStatus(): Flow<GnssInfo>
    suspend fun readLogcat(filter: LogcatFilter): List<LogEntry>
    suspend fun exportSnapshot(): ExportDocument
    fun privilegeStatus(): Flow<PrivilegeStatus>
    suspend fun benchmark(request: BenchmarkRequest): Flow<BenchmarkProgress>
    fun benchmarkHistory(): Flow<List<BenchmarkRun>>
}
```
Model domain utama: `DeviceSnapshot`, `Metric`, `CpuInfo`, `GpuInfo`, `MemoryInfo`, `StorageVolume`, `DisplayInfo`, `BatteryInfo`, `ThermalInfo`, `SensorInfo`, `SensorReading`, `CameraInfo`, `ConnectivityInfo`, `UsbDeviceInfo`, `ProcessInfo`, `WakelockInfo`, `AppUsage`, `AppNetworkUsage`, `AppPermissions`, `LanScanResult`, `WifiNetwork`, `GnssInfo`, `LogEntry`, `BenchmarkRequest`, `BenchmarkProgress`, `BenchmarkRun`, `ExportDocument`, `PrivilegeStatus`.

### Status data & error
- Setiap field/domain membawa `DataSourceStatus`: `AVAILABLE`, `UNAVAILABLE`, `PERMISSION_REQUIRED`, `PRIVILEGE_REQUIRED`, `ERROR(message)`.
- UI menampilkan nilai atau alasan; tidak pernah menampilkan placeholder palsu.
- Repository tidak melempar exception ke UI; error dipetakan ke status.

### Privilege
- `PrivilegeMode = NONE | SHIZUKU | ROOT`.
- `ShellExecutor` abstraksi di bawah repository: `run(command)` → output/exit.
- Implementasi: normal `Runtime.exec`, Shizuku `newProcess`, root libsu.
- Fitur yang butuh privilege mendeteksi mode dan memberi status `PRIVILEGE_REQUIRED` bila tidak ada.

### Persistensi
- Room: `battery_sample`, `bench_run`, `app_usage_daily`.
- DataStore: tema (dynamic color, dark mode, aksen), satuan suhu, interval sampling, posisi overlay, pilihan metrik overlay.
- Tidak menyimpan data pribadi di luar perangkat.

### UI / Material You
- `dynamicLightColorScheme`/`dynamicDarkColorScheme` pada API 31+, fallback palet M3 pada API 29–30.
- Semua warna dari token M3; tanpa hex hardcoded.
- Tipografi M3, tabular numbers untuk metrik live, shape scale M3, edge-to-edge.
- `NavigationBar` 5 tab; `ModalBottomSheet` untuk detail; `SegmentedButton` untuk rentang waktu.
- Motion M3: `animateFloatAsState`, `animateContentSize`, `Crossfade`, predictive back; hormati reduced motion.
- Aksesibilitas: kontras, touch target 48dp, `contentDescription` untuk chart/gauge, dukung font scale.

### Data source per domain (keputusan)
- CPU: `/proc/cpuinfo`, `/proc/stat`, `/sys/devices/system/cpu/cpu*/cpufreq/*`, thermal_zone.
- GPU: `GLES20.glGetString`, Vulkan instance, sysfs kgsl/mali.
- Memory: `ActivityManager.MemoryInfo`, `/proc/meminfo`.
- Storage: `StatFs`, `StorageManager`.
- Display: `DisplayMetrics`, `Display.Mode`, `DisplayCutout`.
- Battery: `BatteryManager` + sysfs `power_supply`.
- Thermal: `PowerManager.getThermalHeadroom`, `getCurrentThermalStatus`, sysfs.
- Sensor: `SensorManager`.
- Camera: `CameraManager` + `CameraCharacteristics`.
- Connectivity: `WifiManager`, `BluetoothAdapter`, `NfcAdapter`, `ConsumerIrManager`, `TelephonyManager`, `BiometricManager`.
- USB: `UsbManager`, `InputManager`, `AudioManager`.
- Usage/network: `UsageStatsManager`, `NetworkStatsManager`.
- Permissions: `PackageManager.getInstalledPackages(GET_PERMISSIONS)`.
- LAN: `/proc/net/arp` + ping sweep + reverse DNS.
- Network probe: `InetAddress`, socket TCP, DNS.
- GNSS: `LocationManager` + `GnssStatus.Callback`.
- Logcat: `logcat -d` dengan filter.
- Benchmark: engine Kotlin/JNI sendiri; formula transparan; sampling thermal/battery/core.

### Benchmark
- `BenchmarkRequest` berisi daftar subtes, repeat, cooldown, durasi stress.
- `BenchmarkProgress` = fase (CPU/MEMORY/DISK/GPU), progress, sub-progress, skor sementara, metrik thermal.
- Skor disimpan di `bench_run` (Room), tanpa upload.
- Guard: cek storage ≥512 MB untuk tes disk; batalkan bila suhu kritis.

### Material You & settings
- Toggle "Warna dinamis" default ON (API 31+), aksen manual bila OFF, mode terang/gelap mengikuti sistem dengan override.
- Satuan °C/°F, interval sampling, posisi overlay, metrik overlay tersimpan di DataStore.

### Navigasi
- Dashboard, Hardware (CPU/GPU/Memory/Storage/Display/Battery/Thermal/Sensors/Camera/Connectivity/USB), Tools, Benchmark, Settings.
- Setiap layar memiliki ViewModel dengan state `Loading | Content | Error/Status`.

### Non-goals teknis
- Tidak ada ranking online, akun, sync, atau backend.
- Tidak ada Play Billing/entitlement.
- Tidak ada reuse aset DevCheck.

## Testing Decisions

### Prinsip
- Tes menguji **perilaku eksternal**, bukan detail implementasi: kontrak `DeviceRepository`, keluaran state ViewModel, dan perilaku UI yang terlihat.
- Satu seam: `DeviceRepository` + `FakeDeviceRepository` sebagai test double. Parser internal (`/proc`, `/sys`, `dumpsys`) diuji lewat seam repository dengan fake filesystem/executor, bukan diakses langsung dari UI.
- Semua test harus deterministik: waktu, random, dan I/O di-inject.

### Modul yang diuji
1. **Repository (unit):**
   - Parsing `/proc/cpuinfo`, `/proc/stat` delta, cpufreq, `/proc/meminfo`, thermal_zone, power_supply, `/proc/net/arp`.
   - Pemetaan error → `DataSourceStatus`.
   - Deteksi privilege NONE/SHIZUKU/ROOT dan status `PRIVILEGE_REQUIRED`.
   - Benchmark engine: determinisme skor untuk input sintetis (tanpa hardware).
2. **ViewModel (unit):**
   - `DashboardViewModel`, `CpuViewModel`, `BatteryViewModel`, `BenchmarkViewModel`, `ToolsViewModel`.
   - State saat loading, sukses, dan status tidak tersedia/izin kurang.
   - Pembatalan benchmark.
3. **UI (Compose instrumented):**
   - Dashboard menampilkan gauge dari fake state.
   - Layar menampilkan pesan izin dan tombol aksi.
   - Settings mengubah tema/satuan dan tercermin di UI.
4. **Persistensi (instrumented):**
   - Room DAO: insert/query histori baterai dan benchmark.
   - DataStore: round-trip setting.
5. **Manual di perangkat:**
   - Akurasi data nyata pada perangkat target, hemat baterai, overlay, widget.

### Prior art
- Belum ada kode di repo (greenfield). Pola yang ditetapkan: fake-first repository test + state-driven ViewModel test + Compose UI test dengan fake state. Jadikan pola ini standar untuk semua fitur berikutnya.

### Kriteria tes yang baik (contoh)
- Baik: "saat `cpu().emit(status = PERMISSION_REQUIRED)`, layar CPU menampilkan pesan izin dan tidak menampilkan angka 0".
- Buruk: "memastikan `Sysfs.read()` dipanggil 3 kali" (detail implementasi).

## Out of Scope

- Publikasi ke Play Store, monetisasi, billing, langganan, restore purchase.
- Leaderboard/ranking online, akun pengguna, sinkronisasi cloud.
- Menyalin kode, aset, database, ikon, layout, string, nama, atau logo DevCheck.
- Mem-patch atau membobol aplikasi DevCheck asli.
- Dukungan iOS/desktop.
- Emulator x86 (target utama perangkat arm64 fisik).
- Fitur yang butuh hardware yang tidak ada di perangkat target (ditampilkan sebagai tidak tersedia).
- PairIP, anti-tamper, atau bypass keamanan apa pun.

## Further Notes

- **Referensi fitur** diambil dari hasil RE di `ANALYSIS-DevCheck-6.74.md`; implementasi wajib baru, bukan salinan.
- **Estimasi:** M0–M1 ±1 minggu, M2–M3 ±1 minggu, M4–M5 ±2 minggu, M6–M7 ±1,5 minggu (1 orang, santai).
- **Risiko utama:** perbedaan sysfs antar-OEM; batasan `getRunningAppProcesses` di Android 10+; izin `PACKAGE_USAGE_STATS`; overlay diblokir OEM. Mitigasi: status fallback eksplisit dan panduan izin.
- **Keputusan terbuka:** package name final, perangkat target utama, apakah Shizuku/root dipasang.
- **Tracker:** belum ada issue tracker terkonfigurasi di workspace ini. Untuk mempublikasikan spec dan label `ready-for-agent`, jalankan `/setup-matt-pocock-skills` terlebih dahulu.
