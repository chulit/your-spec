# PLAN — Rebuild "DevCheck-style" Device Info App (Personal Use, All Pro Features Unlocked)

> **Tujuan:** membangun ulang aplikasi info perangkat ala DevCheck 6.74 dari nol, Kotlin murni, untuk dipakai sendiri di perangkat pribadi. Semua fitur yang di DevCheck dikunci Pro **dibuka tanpa billing**.
> **Bukan tujuan:** mempublikasikan ke Play Store, menjual, atau mendistribusikan.
> **Referensi hasil RE:** lihat `ANALYSIS-DevCheck-6.74.md` (bukti, endpoint, gate Pro, evidence ID).

---

## 0. Prinsip & Batasan Hukum (penting)

| Boleh | Tidak boleh |
|---|---|
| Membangun ulang **fungsi** (ide fitur tidak berhak cipta) | Menyalin **kode** hasil decompile ke project baru |
| Memakai **API publik Android** untuk membaca data perangkat | Memakai ulang **aset** milik DevCheck (`devices.db`, `oui.db`, `socs.json`, `scene_v4.bin`, ikon, layout, string) |
| Memakai nama internal berbeda & package sendiri | Memakai nama/trademark "DevCheck" / logo flar2 |
| Meng-unlock semua fitur di app **sendiri** | Mem-patch APK DevCheck, membobol billing, atau memakai entitlement server `billing.flar2.com` |
| Belajar dari struktur & daftar fitur | Menyalin resource drawable/string/layout |

**Keputusan:** aplikasi baru, package `dev.kholid.deviceinfo` (atau bebas), signing key sendiri, tanpa Play Billing. Semua data berasal dari Android SDK + `/proc` + `/sys` + `dumpsys` (opsional via Shizuku/root untuk yang butuh privilege).

---

## 1. Target Produk

- **Platform:** Android, `minSdk 29` (Android 10), `targetSdk 36`, `compileSdk 36`.
- **Bahasa:** Kotlin 2.x.
- **UI:** Jetpack Compose + **Material 3 / Material You** — dynamic color (Monet) dari wallpaper, tipografi & shape M3, motion M3. Bukan XML seperti aslinya.
- **Arsitektur:** single module `:app` dengan package per fitur + layer `data/domain/ui`. Tanpa Hilt di awal (manual DI / `object` singleton), tambah Hilt bila sudah besar.
- **Async:** Coroutines + Flow; **Room** untuk histori; **DataStore** untuk setting; **WorkManager** untuk sampling berkala.
- **Distribusi:** sideload APK ke perangkat sendiri (debug/release signed).
- **Tanpa** analytics, crash reporting, iklan, atau server backend.

### Prinsip teknis
- Semua pembacaan data di `Dispatchers.IO`, dibungkus `Result`/sealed class.
- Setiap sumber data punya fallback: API → `/proc` → `/sys` → `dumpsys` → `null`.
- Tidak ada network permission kecuali fitur network test (ping/DNS) yang memang perlu.
- UI reaktif: `StateFlow<DeviceSnapshot>` diperbarui tiap 1–2 detik untuk dashboard live.

---

## 2. Matriks Fitur (semua Pro = gratis di app kita)

Legenda: **F** = fitur, **Src** = sumber data utama, **Priv** = butuh privilege.

### 2.1 Device & Hardware
| Fitur | Src | Priv | Layar |
|---|---|---|---|
| Model, brand, device, product, fingerprint, build | `Build.*`, `ro.*` props | – | Dashboard / System |
| Android version, SDK, security patch | `Build.VERSION.*` | – | System |
| SoC (nama, vendor, core count, cluster) | `/proc/cpuinfo`, `ro.soc.*`, sysfs cpufreq | – | CPU |
| Frekuensi per-core (min/max/current) | `/sys/devices/system/cpu/cpu*/cpufreq/*` | – | CPU |
| Governor, cluster topology, big.LITTLE | sysfs | – | CPU |
| GPU vendor/model/cores/freq | `EGL`, `ro.hardware.egl`, sysfs kgsl/mali | – | GPU |
| Vulkan/OpenGL capabilities | `Vulkan`, `EGL14` | – | GPU |
| RAM total/available, swap, type | `ActivityManager.MemoryInfo`, `/proc/meminfo`, `ro.*` | – | Memory |
| Storage total/free, filesystem, type | `StatFs`, `StorageManager`, `ro.*` | – | Storage |
| Display resolusi, density, refresh rate, HDR | `DisplayMetrics`, `Display.Mode` | – | Display |
| Layar: ukuran inci, panel, notch/cutout | `DisplayCutout`, `ro.*` | – | Display |
| Sensor list + nilai live | `SensorManager` | – | Sensors |
| Kamera: daftar, resolusi, aperture, focal, OIS, zoom | `CameraManager`, `CameraCharacteristics` | – | Camera |
| Bluetooth versi, fitur, codec | `BluetoothAdapter`, `BluetoothClass` | – | Connectivity |
| Wi-Fi standard, band, security (sekitar) | `WifiManager`, `ScanResult` | lokasi | Connectivity |
| NFC, IR blaster, biometrics, eSIM/dual SIM | `PackageManager`, `NfcAdapter`, `ConsumerIrManager`, `BiometricManager`, `TelephonyManager` | – | Connectivity |
| USB devices, gamepad, audio gear, drive | `UsbManager`, `InputManager`, `AudioManager`, `StorageManager` | – | USB |
| Battery: level, health, temp, voltage, current, cycles | `BatteryManager`, `BatteryManager.BATTERY_PROPERTY_*`, sysfs `power_supply` | – | Battery |
| Thermal (zona, status, headroom) | `PowerManager.getThermalHeadroom`, sysfs `thermal_zone*` | – | Thermal |

### 2.2 Tools / Diagnostics (Pro di DevCheck)
| Fitur | Src | Priv | Catatan |
|---|---|---|---|
| Task Manager (proses + service) | `ActivityManager.getRunningAppProcesses`, `getRunningServices` | – (terbatas di A10+) | Detail PSS via `Debug.MemoryInfo` |
| Wakelocks & alarm | `dumpsys power`, `dumpsys alarm`, `UsageStatsManager` | Shizuku/root untuk lengkap | Parse output dumpsys |
| Screen time per app | `UsageStatsManager.queryUsageStats` | akses usage | Butuh `PACKAGE_USAGE_STATS` |
| Network usage per app | `NetworkStatsManager` | akses usage | 7/30 hari |
| Permissions explorer | `PackageManager.getInstalledPackages(GET_PERMISSIONS)` | – | Kelompokkan per izin |
| Network mapper (scan LAN) | ARP/`/proc/net/arp` + ping sweep + DNS reverse | – | Tanpa root: ARP lokal saja |
| Network utilities | `InetAddress.isReachable`, socket TCP, DNS | – | Ping/traceroute/DNS/port |
| Wi-Fi scanner (band/channel/security) | `WifiManager.startScan` + `ScanResult` | lokasi | Legal & mudah |
| GPS status (satelit, akurasi, TTFF) | `LocationManager`, `GnssStatus.Callback` | lokasi | – |
| Battery monitoring histori | sampling WorkManager + Room | – | Chart harian/mingguan |
| Floating monitors | `SYSTEM_ALERT_WINDOW` + overlay Compose/View | izin overlay | CPU/GPU/RAM/battery/network |
| Widgets | `AppWidgetProvider` + Glance | – | battery/RAM/storage/temp |
| Logcat reader | `Runtime.exec("logcat -d")` | – | Batasi buffer |
| Manifest viewer | `PackageManager` | – | – |
| Backup/export info | tulis JSON/CSV ke SAF | – | – |

### 2.3 Benchmark
| Fitur | Implementasi | Catatan |
|---|---|---|
| CPU benchmark | native/JNI atau Kotlin (integer/float/crypto workload) | Hindari menyalin `scene_v4.bin` |
| Memory benchmark | copy/bandwidth/latency | – |
| Disk benchmark | sequential/random read-write | butuh ruang ≥512 MB |
| GPU benchmark | OpenGL ES / Vulkan render loop | – |
| Benchmark suites & skor | formula sendiri, bobot transparan | simpan histori Room |
| **Benchmark Labs** | pilih subtes, repeat, cooldown, stress | Pro di aslinya → bebas |
| **Run timeline** | sampling thermal/battery/core selama run | grafik realtime |
| Device rank/leaderboard | **opsional, lokal saja** (tanpa server) | Tidak mengirim data |

> Untuk personal use, skor benchmark tidak perlu dibandingkan online. Simpan lokal dan bandingkan antar-run.

---

## 3. Arsitektur Project

```
app/
 ├─ src/main/java/dev/kholid/deviceinfo/
 │   ├─ MainActivity.kt                // Compose host + nav
 │   ├─ DeviceInfoApp.kt               // Application, DI container
 │   ├─ core/
 │   │   ├─ shell/ShellExecutor.kt     // exec, optional Shizuku/root
 │   │   ├─ sysfs/Sysfs.kt             // read /sys, /proc
 │   │   ├─ props/AndroidProps.kt      // getprop cache
 │   │   ├─ time/Formatters.kt
 │   │   └─ result/Result.kt
 │   ├─ data/
 │   │   ├─ device/                    // builders + repository
 │   │   ├─ cpu/  gpu/  memory/  storage/  display/
 │   │   ├─ battery/  thermal/  sensor/  camera/
 │   │   ├─ connectivity/  usb/  packages/
 │   │   ├─ usage/                     // UsageStats, NetworkStats
 │   │   ├─ benchmark/                 // engine + Room entities
 │   │   └─ settings/                  // DataStore
 │   ├─ domain/                        // model + use case
 │   ├─ ui/
 │   │   ├─ theme/                     // Material You: dynamic color, tokens, type, shape
 │   │   ├─ components/                // Card, Gauge, LineChart, Bar
 │   │   ├─ dashboard/  cpu/  gpu/  memory/  storage/
 │   │   ├─ battery/  thermal/  sensors/  camera/
 │   │   ├─ connectivity/  usb/  tools/  benchmark/
 │   │   ├─ monitors/                  // overlay service
 │   │   └─ widgets/                   // Glance
 │   ├─ service/
 │   │   ├─ MonitorService.kt          // foreground, overlay
 │   │   ├─ BatterySamplingWorker.kt
 │   │   └─ BenchmarkRunService.kt
 │   └─ privilege/
 │       ├─ ShizukuManager.kt
 │       └─ RootManager.kt             // libsu
 └─ src/main/cpp/                      // optional native benchmark
```

### Dependency (awal)
```toml
kotlin = "2.x"
compose-bom = "2025.x"
androidx.activity:activity-compose
androidx.navigation:navigation-compose
androidx.lifecycle:lifecycle-runtime-compose
androidx.room:room-runtime + ksp compiler
androidx.datastore:datastore-preferences
androidx.work:work-runtime-ktx
androidx.glance:glance-appwidget
dev.rikka.shizuku:api + provider   // opsional
com.github.topjohnwu.libsu:core    // opsional
```
Tanpa OkHttp/Retrofit (tidak ada backend).

---

## 3.5 Design System — Material You (Material 3)

Seluruh UI memakai **Material 3 Expressive / Material You**. Tidak ada warna hardcoded; semua dari token tema.

### 3.5.1 Dynamic Color (Monet)
```kotlin
@Composable
fun DeviceInfoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors          // fallback palet sendiri
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
```
- **API 31+**: warna otomatis mengikuti wallpaper user (Material You).
- **API 29–30**: fallback palet M3 buatan sendiri (`LightColors`/`DarkColors`) dengan role yang sama.
- Settings: toggle **"Warna dinamis"** (default ON) + opsi **aksen** (bila dinamis OFF). Simpan di DataStore.
- **Jangan** memakai warna brand tetap; status (hijau/kuning/merah untuk thermal) diturunkan dari `colorScheme.error/tertiary` atau token status khusus yang tetap terbaca di light/dark.

### 3.5.2 Token warna yang dipakai
| Kebutuhan UI | Token M3 |
|---|---|
| Background layar | `surface` |
| Kartu | `surfaceContainerLow` / `surfaceContainer` |
| Kartu menonjol / aktif | `surfaceContainerHigh` |
| Teks utama | `onSurface` |
| Teks sekunder | `onSurfaceVariant` |
| Aksen utama (tombol, gauge) | `primary` / `onPrimary` |
| Aksen sekunder (grafik) | `secondary`, `tertiary` |
| Error / panas / kritis | `error` / `onErrorContainer` |
| Divider / outline | `outlineVariant` |

Grafik (CPU/GPU/RAM/temp) memakai `primary`, `tertiary`, `secondary`, `error` berurutan — otomatis selaras wallpaper.

### 3.5.3 Tipografi
- Font sistem (Roboto / device default), **tanpa** font custom.
- Skala M3: `displaySmall` untuk skor besar, `headlineSmall` untuk judul kartu, `titleMedium` untuk label, `bodyMedium` untuk isi, `labelSmall` untuk unit.
- Angka metrik memakai `FontFeatureSetting("tnum")` (tabular numbers) agar tidak "geser" saat live update.
- Satuan (MHz, °C, GB) dirender `labelSmall` + `onSurfaceVariant`.

### 3.5.4 Shape & Elevation
- `small` 8dp (chip/ikon), `medium` 12dp (kartu), `large` 16–24dp (sheet/dialog), `extraLarge` 28dp untuk hero card.
- Elevasi minim: utamakan **tonal surface** (`surfaceContainer*`) daripada shadow.
- Kartu utama dashboard: `extraLarge` + `surfaceContainerLow`.

### 3.5.5 Komponen M3 wajib
- Navigasi: `NavigationBar` + `NavigationBarItem` (5 tab).
- Aksi: `FilledTonalButton`, `FilledButton`, `TextButton`, `IconButton`.
- Pilihan: `SegmentedButton` (rentang 1H/7D/30D), `FilterChip`, `AssistChip`.
- Info: `Card` / `OutlinedCard`, `ListItem`, `Badge`, `LinearProgressIndicator` (determinate), `CircularProgressIndicator` ring.
- Input: `Slider` (cooldown/repeat), `Switch` (toggle), `DropdownMenu`.
- Overlay/sheet: `ModalBottomSheet` untuk detail proses/sensor.
- Snackbar untuk feedback (export, izin).

### 3.5.6 Motion (M3)
- Transisi antar tab: `Crossfade` / shared axis.
- Angka live: `animateFloatAsState` (200–300 ms) untuk gauge/bar.
- Expand/collapse kartu: `animateContentSize`.
- Predictive back (`android:enableOnBackInvokedCallback="true"`).
- Hormati `Settings.Global.ANIMATOR_DURATION_SCALE` (reduced motion).

### 3.5.7 Aksesibilitas
- Kontras teks ≥ 4.5:1; jangan mengandalkan warna saja untuk status (tambah ikon/label).
- Touch target ≥ 48dp.
- `contentDescription` untuk gauge/chart (mis. "CPU 42 persen").
- Dukung font scale besar (hindari tinggi fix).
- Light & dark sama-sama diuji.

### 3.5.8 Layout
- Edge-to-edge (`enableEdgeToEdge`), padding dari `WindowInsets.systemBars`.
- Grid adaptif: 1 kolom phone, 2 kolom tablet/foldable (`WindowSizeClass`).
- Dashboard: kartu ringkasan 2 kolom di layar lebar.

---

## 4. Sumber Data Konkret (resep per fitur)

### 4.1 Props & Build
```kotlin
// cache sekali di Application
val props = mapOf(
  "ro.product.manufacturer" to Build.MANUFACTURER,
  "ro.product.model" to Build.MODEL,
  "ro.board.platform" to getprop("ro.board.platform"),
  "ro.soc.manufacturer" to getprop("ro.soc.manufacturer"),
  "ro.soc.model" to getprop("ro.soc.model"),
)
```
`getprop(name)` → `Runtime.getRuntime().exec(arrayOf("getprop", name))` atau baca via `android.os.SystemProperties` (reflection, tidak stabil → pakai exec).

### 4.2 CPU
- Info: `/proc/cpuinfo` (Processor, BogoMIPS, Features, Hardware).
- Cluster: baca `/sys/devices/system/cpu/cpu*/cpufreq/related_cpus` atau `cpu_capacity`.
- Freq: `scaling_cur_freq`, `cpuinfo_min_freq`, `cpuinfo_max_freq` (kHz).
- Governor: `scaling_governor`.
- Load: `/proc/stat` delta tiap 1 dtk → persen per core.
- Suhu core: `/sys/class/thermal/thermal_zone*/temp` (cari `type` mengandung cpu).

### 4.3 GPU
- Vendor/EGL: `GLES20.glGetString(GL_VENDOR/RENDERER/VERSION)`.
- Vulkan: `vkEnumeratePhysicalDevices` via JNI atau `Vulkan.getInstance().physicalDevices` (min API 24).
- Freq/usage: sysfs `kgsl-3d0/gpuclk`, `gpu_busy_percentage`, atau Mali `gpuinfo`.

### 4.4 Memori & Storage
- `ActivityManager.MemoryInfo` → total/avail/lowMemory/threshold.
- `/proc/meminfo` → Cached, SwapTotal, SwapFree.
- `StatFs(path).totalBytes/availableBytes`.
- Tipe storage: `StorageManager.storageVolumes` + `isRemovable`.

### 4.5 Baterai
```kotlin
val bm = getSystemService(BatteryManager::class.java)
bm.getLongProperty(BATTERY_PROPERTY_CHARGE_COUNTER)   // µAh
bm.getLongProperty(BATTERY_PROPERTY_CURRENT_NOW)      // µA
bm.getIntProperty(BATTERY_PROPERTY_CAPACITY)          // %
```
- Health/cycle: sysfs `/sys/class/power_supply/battery/cycle_count`, `health`, `charge_full`, `charge_full_design`.
- Estimasi health = `charge_full / charge_full_design * 100`.
- Chart histori: simpan `(timestamp, level, current, temp)` tiap 15 menit via WorkManager → Room.

### 4.6 Thermal
- `PowerManager.getThermalHeadroom(0..10)` (API 30+).
- `ThermalService`/`getCurrentThermalStatus()` (API 29+).
- Zona: `/sys/class/thermal/thermal_zone*/{type,temp}`.

### 4.7 Sensor
- `SensorManager.getSensorList(TYPE_ALL)`; untuk live: register listener, tampilkan 3 axis + timestamp.
- Klasifikasi: motion / position / environment.

### 4.8 Kamera
- `CameraManager.cameraIdList`; tiap kamera baca `CameraCharacteristics`:
  `SENSOR_INFO_PIXEL_ARRAY_SIZE`, `LENS_INFO_AVAILABLE_APERTURES`, `LENS_INFO_AVAILABLE_FOCAL_LENGTHS`,
  `CONTROL_AF_AVAILABLE_MODES` (OIS detection), `SCALER_AVAILABLE_MAX_DIGITAL_ZOOM`, `FLASH_INFO_AVAILABLE`.
- Untuk spek marketing (nama sensor) tidak tersedia dari API → **kosongkan** atau isi manual perangkat sendiri. Jangan pakai `camera_specs.json` milik DevCheck.

### 4.9 Usage & Network (butuh izin khusus)
- Screen time: `UsageStatsManager.queryUsageStats(INTERVAL_DAILY, start, end)` → `totalTimeInForeground`.
- Network per app: `NetworkStatsManager.queryDetailsForUid(...)` (butuh `PACKAGE_USAGE_STATS`).
- Pandu user membuka Settings → Special access → Usage access.

### 4.10 Privileged (opsional)
- **Shizuku**: jalankan `pm list packages`, `dumpsys`, `cmd` via `Shizuku.newProcess(...)`.
- **Root**: libsu `Shell.cmd("dumpsys ...").exec()`.
- Hanya dipakai bila tersedia; jika tidak, fitur turun ke versi non-privileged.

---

## 5. Layar & Navigasi

```
Bottom nav:
[ Dashboard ] [ Hardware ] [ Tools ] [ Benchmark ] [ Settings ]

Dashboard
 ├─ Device card (model, SoC, Android, patch)
 ├─ Health ring (battery, thermal, storage, RAM)
 ├─ Live gauges (CPU load, GPU, RAM, temp)
 └─ Quick actions (battery monitor, monitors, widgets)

Hardware
 ├─ CPU        (cores, cluster, freq live, governor)
 ├─ GPU        (vendor, renderer, freq, Vulkan/GL)
 ├─ Memory     (total/avail/swap, top proses)
 ├─ Storage    (volume, free, fs, type)
 ├─ Display    (resolusi, density, refresh, HDR, cutout)
 ├─ Battery    (kapasitas, health, siklus, suhu, arus)
 ├─ Thermal    (zona + status)
 ├─ Sensors    (list + live values)
 ├─ Camera     (list + karakteristik)
 ├─ Connectivity (BT, Wi-Fi, NFC, SIM, IR)
 └─ USB

Tools (semua Pro dibuka)
 ├─ Task Manager
 ├─ Wakelocks & Alarms
 ├─ Screen Time
 ├─ Network Usage
 ├─ Permissions Explorer
 ├─ Network Mapper
 ├─ Network Utilities (ping/traceroute/DNS/port)
 ├─ Wi-Fi Scanner
 ├─ GPS Status
 ├─ Logcat Reader
 ├─ Manifest Viewer
 └─ Backup / Export

Benchmark
 ├─ Home (device info + tombol run)
 ├─ Running (progress, ring, cancel)
 ├─ Results (skor + timeline thermal/battery/core)
 ├─ Labs (pilih subtes, repeat, cooldown, stress)
 └─ History (Room)

Settings
 ├─ Tema: Warna dinamis (Material You), mode terang/gelap, aksen (fallback)
 ├─ Satuan (°C/°F)
 ├─ Interval sampling
 ├─ Izin (usage access, overlay, lokasi)
 └─ Shizuku/root status
```

---

## 6. Overlay Monitor & Widget

### Overlay
- `Service` foreground (`FOREGROUND_SERVICE_SPECIAL_USE`), `WindowManager` + `TYPE_APPLICATION_OVERLAY`.
- Mode: compact (1 baris) / expanded (grafik mini).
- Pilih metrik: CPU, GPU, RAM, battery, network, FPS (via `Choreographer`).
- Drag + snap ke tepi; simpan posisi di DataStore.
- Berhenti otomatis saat layar mati (`ACTION_SCREEN_OFF`).

### Widget
- Glance `AppWidget` untuk: battery, RAM, storage, temperature.
- Update tiap 15–30 menit (min interval Android) + manual refresh.

---

## 7. Room Schema (histori)

```kotlin
@Entity("battery_sample")
data class BatterySample(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val ts: Long, val level: Int, val currentUa: Long,
  val tempC: Float, val voltageMv: Int
)

@Entity("bench_run")
data class BenchRun(
  @PrimaryKey val runId: String,
  val startedAt: Long, val finishedAt: Long,
  val overall: Double, val categoryJson: String,
  val deviceHash: String, val thermalJson: String
)

@Entity("app_usage_daily")
data class AppUsageDaily(
  @PrimaryKey val key: String, // pkg + tanggal
  val pkg: String, val date: String,
  val foregroundMs: Long, val rxBytes: Long, val txBytes: Long
)
```

---

## 8. Roadmap Milestone

### M0 — Fondasi (2–3 hari)
- [ ] Buat project Compose, package `dev.kholid.deviceinfo`, minSdk 29.
- [ ] **Material You**: `dynamicLightColorScheme`/`dynamicDarkColorScheme` (API 31+) + fallback palet M3 untuk API 29–30.
- [ ] Token tipografi M3 (tabular numbers), shape scale, edge-to-edge.
- [ ] Bottom bar `NavigationBar` + navigasi.
- [ ] `ShellExecutor`, `Sysfs`, `AndroidProps`.
- [ ] Permission flow (pull-to-refresh izin).

**Definition of done:** app jalan, dashboard kosong, tema Material You mengikuti wallpaper, light/dark OK.

### M1 — Device core (3–4 hari)
- [ ] Model/Build/SoC/props.
- [ ] CPU (cluster, freq live, load graph).
- [ ] Memory, Storage, Display.
- [ ] Dashboard health ring + gauges.

**DoD:** semua info dasar akurat di perangkat target.

### M2 — Battery, Thermal, Sensors (3–5 hari)
- [ ] Battery detail + cycle + health.
- [ ] Thermal zona + headroom + status.
- [ ] Sensor list & live values.
- [ ] Camera characteristics.

**DoD:** data live stabil, tidak crash saat sensor tidak ada.

### M3 — Connectivity & USB (2–3 hari)
- [ ] Wi-Fi scan (band/channel/security).
- [ ] Bluetooth info, NFC, SIM, IR.
- [ ] USB/gamepad/audio/storage.
- [ ] GPS status (satelit, TTFF).

**DoD:** izin runtime benar, fallback jika hardware tidak ada.

### M4 — Tools Pro (5–7 hari)
- [ ] Usage access flow.
- [ ] Screen time + network usage.
- [ ] Permissions explorer.
- [ ] Task manager + wakelocks (Shizuku/root opsional).
- [ ] Network mapper + utilities.
- [ ] Logcat + manifest viewer + export.

**DoD:** seluruh Tools berfungsi tanpa billing.

### M5 — Benchmark (5–7 hari)
- [ ] Engine CPU/memory/disk/GPU.
- [ ] Scoring formula transparan.
- [ ] Running screen + progress + cancel.
- [ ] Results + timeline sampling.
- [ ] Labs (repeat/cooldown/stress).
- [ ] Room history + chart.

**DoD:** run 5–10 menit selesai, histori tersimpan.

### M6 — Overlay & Widget (3–4 hari)
- [ ] Foreground monitor service.
- [ ] Overlay drag/snap + pilih metrik.
- [ ] Glance widget battery/RAM/storage/temp.

**DoD:** overlay tidak mengganggu, widget update benar.

### M7 — Polish (3–5 hari)
- [ ] Empty/error/loading states.
- [ ] Format angka & satuan.
- [ ] Dark mode & aksesibilitas (kontras, touch target, font scale) + verifikasi Material You di API 31+ dan fallback API 29–30.
- [ ] Export/backup JSON.
- [ ] Uji di 2–3 perangkat/emulator.

**DoD:** siap dipakai harian, signing release.

**Total estimasi:** ±4–6 minggu pengerjaan santai (1 orang).

---

## 9. Risiko & Mitigasi

| Risiko | Dampak | Mitigasi |
|---|---|---|
| API OEM tidak konsisten (sysfs beda) | data kosong/salah | layer fallback + tandai "tidak tersedia" |
| Android 14+ batasi `getRunningAppProcesses` | task manager terbatas | pakai `UsageStats` + Shizuku opsional |
| Izin `PACKAGE_USAGE_STATS` tidak bisa diminta langsung | fitur usage mati | arahkan ke Settings + deteksi status |
| Overlay diblokir OEM | monitor tidak muncul | cek `Settings.canDrawOverlays`, panduan |
| Benchmark bikin panas/throttle | skor tidak stabil | cooldown, thermal guard, label kondisi |
| Waktu habis di fitur sekunder | proyek mandek | kerjakan M0–M2 dulu, sisanya inkremental |

---

## 10. Testing

- **Unit:** parser sysfs/dumpsys (string → model) dengan fixture teks.
- **Instrumented:** permission flow, Room DAO, WorkManager.
- **Manual:** jalankan di perangkat target + 1 emulator (API 29 & 36).
- **Benchmark sanity:** ulang 3× di kondisi dingin, cek variansi.
- **Baterai:** pastikan sampling tidak menguras (≤1%/jam).

---

## 11. Struktur Deliverable

```
Mobile/
 ├─ PLAN.md                        // dokumen ini
 ├─ ANALYSIS-DevCheck-6.74.md      // hasil RE (referensi)
 ├─ app/                           // project Android Studio
 └─ design/
    ├─ screens.md                  // wireframe teks per layar
    └─ data-sources.md             // tabel sumber data & fallback
```

---

## 12. Yang TIDAK akan dipakai dari APK asli

- ❌ Kode decompile apa pun (hanya dipakai sebagai *peta fitur*).
- ❌ `assets/databases/devices.db`, `oui.db`, `socs.json`, `camera_specs.json`.
- ❌ `assets/benchscene/scene_v4.bin`, `main.jar`, blob PairIP.
- ❌ Resource (layout, drawable, string, ikon), nama "DevCheck", logo, package `flar2.devcheck`.
- ❌ Endpoint `api.devcheck.app` / `billing.flar2.com` dan mekanisme entitlement.

Semua diganti implementasi sendiri atau data publik (contoh: daftar OUI dari IEEE, data SoC diisi manual).

---

## 13. Langkah Berikutnya (aksi konkret)

1. Konfirmasi 3 keputusan: **package name**, **target perangkat/Android**, dan apakah mau **Shizuku/root** untuk Tools.
2. Saya scaffold project Compose (`M0`) di folder `app/`.
3. Implement `M1` sampai dashboard hidup.
4. Iterasi `M2` → `M7` sesuai roadmap.

> Status dokumen: **v1 build plan**. Bagian analisis asli tetap ada di `ANALYSIS-DevCheck-6.74.md`.
