# DevCheck 6.74 — Reverse Engineering & Verification Plan

> Target: `DevCheck-Device-System-Info_6.74_apkcube.apks`
> Tujuan: memastikan keaslian, memahami fitur (termasuk Pro), dan mencatat semua temuan agar bisa diverifikasi ulang.
> Metode: REA (artifact graph + JADX headless 0.7.1), `aapt2`, `apksigner`, `dexdump`. Analisis **statis**, app tidak dijalankan.

---

## 0. Status

| Item | Status | Bukti |
|---|---|---|
| Instalasi JADX provider | ✅ Selesai | `REA_JADX_MCP_JAR=/Users/kholid/tools/jadx/jadx-headless-mcp-0.7.1-all.jar`, sha256 `6e5eacf5…` |
| Inventaris artefak | ✅ | `ev_0ae76c2e…` |
| Manifest & permission | ✅ | `aapt2 dump badging/permissions` |
| Verifikasi signature | ✅ | `apksigner verify --print-certs` |
| Dekompilasi fitur inti | ✅ | method evidence di bawah |
| Pemetaan fitur Pro | ✅ | enum `jk1` + 9 titik `od.j()` |
| Analisis native `.so` | ⬜ Belum | — |
| Uji runtime / PairIP dinamis | ⬜ Belum | — |

---

## 1. Identitas Artefak

| Field | Nilai |
|---|---|
| Nama file | `DevCheck-Device-System-Info_6.74_apkcube.apks` |
| SHA-256 (arsip) | `be3de387b754a17221d1e45576616f15bfcddec099a43b80a83d05afb04ff5a4` |
| Ukuran | 27.926.914 byte |
| Format | ZIP (bundletool `.apks`): 1 base + 7 split |
| Sumber watermark | `APKCube.txt` → `APKCube/1 https://apkcube.com/ pkg=flar2.devcheck vc=674` |
| Package | `flar2.devcheck` |
| Version | `6.74` (versionCode `674`) |
| SDK | minSdk 29, targetSdk 36, compileSdk 37 |
| ABI split | `arm64-v8a` saja |
| DPI split | `ldpi, mdpi, tvdpi, xhdpi, xxhdpi, xxxhdpi` |

### Isi `.apks`
```
APKCube.txt
base.apk                     28,894,001 B   sha256 9b41efe7ad8e25ecc0dafb9d46ade5550d2b66cbea80510d227cfa2ecbf25abf
split_config.arm64_v8a.apk    5,095,881 B   sha256 7688700ed43102cd…
split_config.ldpi.apk           556,247 B
split_config.mdpi.apk           543,605 B
split_config.tvdpi.apk          580,590 B
split_config.xxhdpi.apk       1,134,083 B
split_config.xhdpi.apk          715,978 B
split_config.xxxhdpi.apk      1,621,800 B
```

> Catatan: hanya ABI arm64 → **tidak bisa dipasang di perangkat 32-bit-only**.

### Struktur `base.apk`
| Item | Nilai |
|---|---|
| `classes.dex` | 5.564.580 B, DEX 037, 4.405 class_defs (REA menghitung 4.145 class unik), 28.698 string, 30.844 method id |
| Native libs (di split arm64) | `libbenchmarksuite.so`, `libdevcheck.so`, `libpairipcore.so`, `libvulkan_info.so` |
| Assets penting | `databases/devices.db` (4,3 MB), `databases/oui.db` (2,1 MB), `socs.json`, `camera_specs.json`, `benchscene/scene_v4.bin` (11,9 MB), `main.jar` (libsu), `[16-char random]` = blob PairIP `\0IAP` |
| resources | 1.517 resource |

---

## 2. Keaslian & Integritas (bukti kuat)

| Pemeriksaan | Hasil |
|---|---|
| Signer | `CN=elementalx.org, OU=Development, O=elementalx, L=Ottawa, ST=Ontario, C=CA` |
| Cert SHA-256 | `f816aa5ff72263d1a9a6afb81e4c25e72fbf9002444f80a6e043f080c7010990` |
| Cert SHA-1 | `eea505590523a0be70cc6a1f1002cb571db82c2b` |
| Signature scheme | v3 = true; v1/v2 = false; v3.1/v4 = false (normal untuk targetSdk 36) |
| **Google Play SourceStamp** | **Verified: true** (Google Inc., RSA 4096) → byte-code cocok dengan yang diregistrasi Google saat upload |
| Sama di semua split? | Ya, cert SHA-256 identik di 7 split |
| PairIP | `libpairipcore.so` + `com/pairip/VMRunner` + asset `\0IAP` → proteksi anti-tamper Play |

**Kesimpulan:** ini APK Play asli yang didistribusikan ulang; bukan repack/mod. Satu-satunya tambahan pihak ketiga adalah file teks `APKCube.txt` di wrapper `.apks`.

---

## 3. Permission (33 deklarasi)

Fungsional, sesuai aplikasi info perangkat:
- Lokasi: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`
- Bluetooth: `BLUETOOTH`, `BLUETOOTH_ADMIN`, `BLUETOOTH_CONNECT`, `BLUETOOTH_SCAN` (`neverForLocation`)
- Telepon/jaringan: `READ_PHONE_STATE`, `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `CHANGE_WIFI_STATE`
- Sistem: `PACKAGE_USAGE_STATS`, `DUMP`, `BATTERY_STATS`, `QUERY_ALL_PACKAGES`, `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`
- Hardware: `CAMERA`, `RECORD_AUDIO`, `TRANSMIT_IR` (opsional), `VIBRATE`, `USE_BIOMETRIC`, `USE_FINGERPRINT`
- Billing: `com.android.vending.BILLING`
- Root/Shizuku: `moe.shizuku.manager.permission.API_V23`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `REQUEST_DELETE_PACKAGES`, `POST_NOTIFICATIONS`
- Internal: `flar2.devcheck.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`

Tidak ada permission mencurigakan di luar kebutuhan fitur.

---

## 4. Komponen Manifest

Total 105 komponen. Yang exported:
- `flar2.devcheck.MainActivity`
- `BatteryMonitor2BootReceiver`
- 4 widget config activity (`batteryWidget`, `batteryHistoryWidget`, `barDetailWidget`, `dashWidget`)
- `rikka.shizuku.ShizukuProvider` (authority `flar2.devcheck.shizuku`)
- AndroidX: `SystemJobService`, `ProfileInstallReceiver`, `DiagnosticsReceiver`

Provider non-exported: `PreferenceProvider`, `FileProvider` (`flar2.devcheck.benchmark.share`).

Flag manifest: `allowBackup=true`, `extractNativeLibs=false`, custom `networkSecurityConfig`, `debuggable` tidak ada.

---

## 5. Arsitektur Kode

### Paket utama
| Paket | Isi |
|---|---|
| `flar2.devcheck` | 180 class milik app |
| `androidx.appcompat/preference/work/core/media/recyclerview/...` | UI & WorkManager |
| `com.google` | Play Billing + GSF |
| `com.pairip` | VMRunner/anti-tamper Play |
| `com.topjohnwu.superuser` | libsu (root shell helper, `assets/main.jar`) |
| `rikka.shizuku` | Shizuku API |
| `defpackage.*` | class R8-obfuscated (helper, billing manager, dll.) |

### Komponen kunci non-obfuscated
- `nativebridge/{MainBridge,RootBridge,GpuBridge,VulkanBridge,BenchSuiteBridge,ThermalHeadroomNative}`
- `ui.root.{IRootAidlInterface,IShizukuAidlInterface,ProcessData,a,b}`, `ui.shizuku.ShizukuProcessService`
- `mydevice.MyDeviceActivity`, `benchmarkSuite.backend.{BenchmarkSubmission,a,b}`
- `hwData.{DeviceInfo,a,b,c,...}`

---

## 6. Root / Shizuku — hasil dekompilasi

### `flar2.devcheck.ui.root.a#a` — `ev_d31497b05e12a62500566b8c8b2f3a8a4cc2bc5b6aed7d2d02312da708f78006`
```java
ArrayList a() {
    ActivityManager am = (ActivityManager) appCtx.getSystemService("activity");
    List<RunningAppProcessInfo> procs = am.getRunningAppProcesses();
    int[] pids = ...;
    Debug.MemoryInfo[] mem = am.getProcessMemoryInfo(pids);
    // -> ProcessData(pid, processName, totalPss/1024)
}
```
→ hanya daftar proses + PSS (fitur RAM/process list). Bukan shell.

### `flar2.devcheck.nativebridge.RootBridge#a` — `ev_da2e37a31d60c8f0e3197e4bb4249869402df696f18064d6e1fb69a861b9a30f`
```java
static int a() {
    if (!dc1.a()) return 0;
    try { return nativeKernelSuVersion(); } catch (Throwable t) { return 0; }
}
```
→ hanya baca versi KernelSU via JNI `libdevcheck.so`.

### Shizuku
`ui.shizuku.ShizukuProcessService` + AIDL `IShizukuAidlInterface` dipakai sebagai transport privileged untuk API sistem yang sama. Root memakai `assets/main.jar` (libsu) yang dijalankan hanya atas aksi user.

**Tidak ditemukan** eksekusi perintah arbitrer / hidden shell.

---

## 7. Telemetri & Endpoint Jaringan

Daftar host yang muncul di dex (lengkap):
```
https://api.devcheck.app        (19 referensi)
https://billing.flar2.com       (4)
https://devcheck.app
https://play.google.com
https://api.ipify.org
https://dontkillmyapp.com
https://xdaforums.com
https://github.com
http(s)://schemas.android.com, developer.android.com, commons.apache.org
```
Tidak ada SDK iklan/analytics/atribusi pihak ketiga.

### 7.1 Report hardware — `flar2.devcheck.hwData.b#d` — `ev_16095bc88e1a4bae2d1b0d04c2fc70f70e3085afcf66e9df1cd5bc305531a1d2`
POST `https://api.devcheck.app/api/reportHardware[/full|-unverified]`, body **JSON plaintext**:
```json
{
  "hardwareHash": "…",
  "androidSDKVersion": …,
  "devcheckVersion": …,
  "isRooted": bool,
  "securityPatchLevel": "…",
  "stockFirmware": bool,
  "manufacturerHint": "…",
  "<monthly tick flag>": true
}
```
Encoding: `defpackage.xt1#c` hanya `getBytes(UTF-8)` + `RequestBody` — **tidak dienkripsi**.

### 7.2 Hardware hash — `flar2.devcheck.hwData.c#c` — `ev_c5e04707ed92cdbb5224d598023d0283c1bdbe88e5065946fbc2053103f1517b`
```java
SHA-256( manufacturer | model | device | product | ramSizeEst | diskSizeEst )
```
Tidak memakai `ANDROID_ID`, IMEI, serial, atau akun Google.
Implikasi privasi: pseudonim **per model+RAM+storage**, stabil dan sama untuk semua unit konfigurasi identik.

### 7.3 MyDevice — `flar2.devcheck.mydevice.MyDeviceActivity#I` — `ev_94863637ba59eaefb814bef5db36ff4965cd674778060d02162e1a711e79487d`
GET `https://api.devcheck.app/api/myDevice?hash=<hardwareHash>` (debounce 5 menit).

### 7.4 Benchmark submit — `defpackage.qn#g` — `ev_4e32251613e6e6576e4cb7befa694c7c813439843f8881e8ad76edbfb3213fe0`
- `…/reportBenchmark/full-unverified` (tanpa auth) — `flar2.devcheck.benchmarkSuite.backend.b#b` (`ev_b9544fea…`)
- `…/reportBenchmark/full` dengan header `Authorization: Bearer <jwt>` (verified)
- Body: `BenchmarkSubmission { hardwareHash, device, scores, health, performanceMode, subtests, runId, … }` JSON plaintext.

### 7.5 Integrity check
POST `…/api/integrityCheck`, header Bearer, body `{"requestHash":"…"}` (nonce 32 byte), dipicu dari menu Tools "Play Integrity check" (`ToolsActivity#z`).

### 7.6 Billing sync — `defpackage.cm#run` — `ev_c827fdca49b568625552cefd734b1c0c06f571a8bd4c22603e2615586c930f59`
POST `https://billing.flar2.com/v1/purchase/sync`:
```json
{ "appId":"devcheck", "anonId":"…", "originalJson":"<Play receipt>",
  "signature":"<Play signature>", "appVersion":"6.74-674", "origin":"hydrate"? }
```
Status: `GET /v1/purchase/status?appId=devcheck&anonId=…&…` mengembalikan `{"entitlements":[…]}`.

---

## 8. Fitur (peta lengkap per layar)

### 8.1 Gratis
| Area | Activity/Class | Isi |
|---|---|---|
| Dashboard | `MainActivity`, `MyDeviceActivity` | ringkasan perangkat, skor kesehatan |
| Hardware | `hwData.*`, `nativebridge.*` | SoC/CPU/cluster/freq, GPU, RAM, storage, layar, Vulkan/OpenGL |
| Baterai | `battery.BatteryCheckActivity`, `BatteryMonitor.BatteryActivity` | kapasitas, siklus, health, suhu |
| Sensor | `sensors.SensorActivity`, `temperature.*` | semua sensor, thermal |
| Kamera | `camera_specs.json` | spesifikasi kamera |
| Konektivitas | `tools.BluetoothActivity`, `tools.WifiActivity` (dasar), `networkMapper` (Pro), `tools.GpsActivity` (Pro) | status jaringan |
| Sistem | `tools.CPUActivity`, `systemGraphs.SystemGraphsActivity`, `opengl.OpenGLInfoActivity`, `vulkanInfo.*` | grafik & info |
| Tes | `tests.*` (Accelerometer, Brightness, Button, Charging, Display, Earpiece, Flashlight, Haptic, Hdr, Headset, Light, Mic, MultiTouch, Proximity, Screen, Speakers, Vib) | tes hardware manual |
| Benchmark dasar | `benchmarkSuite.ui.BenchmarkSuiteActivity` | skor + riwayat |
| Backup/manifest | `backup.BackupActivity`, `manifest.ManifestActivity` | info paket |
| Logcat/USB dasar | `tools.LogcatReaderActivity`, `tools.USBActivity` (Pro untuk detail) | diagnostik |

### 8.2 Pro — 15 gate (enum `defpackage.jk1`)
| # | Enum | Fitur | Gate call-site |
|---|---|---|---|
| 1 | `BATTERY_MONITOR` | Battery monitoring historis | `fi#a`, `kh#i`, `kh#n`, `q60#onClick`, `sp#onClick`, `PaywallActivity#onCreate` |
| 2 | `FLOATING_MONITORS` | Overlay CPU/GPU/temp/RAM/battery/network | `q60#onClick` |
| 3 | `WIDGETS` | Widget home screen | `bj#onClick`, `c60#onClick`, `j5#onClick`, `xh#onClick` |
| 4 | `TASK_MANAGER` | Proses & service detail | `ToolsActivity#z` |
| 5 | `WAKELOCKS` | Wake locks/alarm/doze | `ToolsActivity#z` |
| 6 | `NETWORK_MAPPER` | Scan perangkat LAN | `ToolsActivity#z` |
| 7 | `NETWORK_UTILITIES` | Ping/traceroute/DNS/port | `ToolsActivity#z` |
| 8 | `WIFI_SCANNER` | Band/channel/security Wi-Fi | `k31#a` |
| 9 | `NETWORK_USAGE` | Data per app 7/30 hari | `ToolsActivity#z` |
| 10 | `SCREEN_TIME` | Screen time per app | `ToolsActivity#z` |
| 11 | `PERMISSIONS_EXPLORER` | Permission semua app | `ToolsActivity#z` |
| 12 | `GPS_STATUS` | Satelit/akurasi/TTFF | `ToolsActivity#z` |
| 13 | `USB_CHECK` | Detail USB/gamepad/audio/drive | `ToolsActivity#z` |
| 14 | `BENCHMARK_LABS` | Lab tes individual + stress | `hl#d0`, `im#onClick`, `tk#onClick` |
| 15 | `RUN_TIMELINE` | Timeline thermal/battery/core | `hm#onClick`, `sm#onClick` |

Gate tambahan di luar enum:
- **Tema/warna** → `MainActivity#onOptionsItemSelected` (`this.W.d()`)
- **Play Integrity check** → `ToolsActivity#z` (`this.H.d()`)

### 8.3 Teks marketing Pro (resource)
- "Unlock network tools, app insights and more utilities."
- "Unlock advanced tools, detailed monitoring and performance history."
- "All DevCheck Pro features included."
- Benefit list: battery monitoring, benchmark labs & run timeline, customization, network mapper, monitors, network usage, connection diagnostics, permissions explorer, screen time, task manager, run timeline, USB details, wakelocks, widgets, Wi-Fi scanner, GPS.

---

## 9. Mekanisme Pro / Billing (kode)

### 9.1 Gate terpusat
```java
// defpackage.io#d
public final boolean d() { return this.b.a.j(); }

// defpackage.od#j  — sumber kebenaran premium
public final boolean j() {
    if (this.D) return true;                 // flag hasil verifikasi server
    return Boolean.TRUE.equals(h().d());     // evaluasi produk yang dibeli
}
```
Redirect paywall: `dg2.z0(Context, jk1)`.

### 9.2 Produk
- Subscription/lifetime: `devcheck.lifetime`, `devcheck.monthly`, `devcheck.annual`
- Varian lama/one-time: `devcheck_pro`, `devcheck_pro2`, `devcheck_pro3`, `devcheck_pro_friend_price` (resource string)
- Opsi bayar UI: Monthly / Annual / Lifetime; ada free trial; restore pembelian lama via nomor order Play.

### 9.3 Alur entitlement
1. Play Billing ambil purchase → POST ke `billing.flar2.com/v1/purchase/sync`.
2. Server balas status premium; app juga GET `/v1/purchase/status?appId=devcheck&anonId=…`.
3. Respons `entitlements[]`: `productId`, `kind` (`subscription`/one-time), `premium`, `expiryMs`, `refunded`.
4. Cache: SharedPreferences `legacy_store/blob_current`; token `current_entitlements_v1`, legacy `legacy_entitlement_v1` (lewat encrypted prefs Keystore). Kunci status `subw`, `lcr`.
5. `od.D` diset → semua gate `od.j()` true.

### 9.4 Catatan keamanan
Premium tidak bisa dibalik hanya dengan mengedit SharedPreferences biasa karena token entitlement + validasi server. Tidak ditemukan backdoor gate lokal.

---

## 10. PairIP / Anti-tamper

- `libpairipcore.so` (608 KB), `com.pairip.VMRunner`, `com.pairip.application.Application`, `com.pairip.InitContextProvider`.
- Asset `[A-Za-z0-9]{16}` berheader `\0IAP` = bytecode VM PairIP; method terlindungi dijalankan di VM, sehingga source JADX tampak tipis/stub.
- PairIP **tidak** menghalangi analisis manifest/komponen/fitur; hanya menyembunyikan sebagian implementasi.

---

## 11. Evidence (rujukan)

| Temuan | Evidence ID |
|---|---|
| Inventaris artefak | `ev_0ae76c2edba588a946198e1e0006acff062a31e73daa4223ca9c1ffdc33b0304` |
| Root process list | `ev_d31497b05e12a62500566b8c8b2f3a8a4cc2bc5b6aed7d2d02312da708f78006` |
| RootBridge KernelSU | `ev_da2e37a31d60c8f0e3197e4bb4249869402df696f18064d6e1fb69a861b9a30f` |
| Report hardware payload | `ev_16095bc88e1a4bae2d1b0d04c2fc70f70e3085afcf66e9df1cd5bc305531a1d2` |
| Hardware hash | `ev_c5e04707ed92cdbb5224d598023d0283c1bdbe88e5065946fbc2053103f1517b` |
| MyDevice GET | `ev_94863637ba59eaefb814bef5db36ff4965cd674778060d02162e1a711e79487d` |
| Benchmark submit/auth | `ev_4e32251613e6e6576e4cb7befa694c7c813439843f8881e8ad76edbfb3213fe0`, `ev_b9544fea3b30d083940a29944fdf2fce39dab93bb2348c7904d3e74e95e37bdf` |
| Billing sync | `ev_c827fdca49b568625552cefd734b1c0c06f571a8bd4c22603e2615586c930f59` |
| Pro gate enum | `ev` dari `defpackage.jk1#<clinit>` |
| Premium check | `od#j` / `io#d` (trace 9 referensi) |

> Evidence ID lengkap tersimpan di output `rea` (JSON) di `/tmp` dan dapat diperoleh ulang dengan perintah pada bagian 12.

---

## 12. Cara Reproduksi

```bash
# 1. Siapkan JADX provider
export REA_JADX_MCP_JAR=/Users/kholid/tools/jadx/jadx-headless-mcp-0.7.1-all.jar
export JAVA_HOME=/opt/homebrew/opt/openjdk@17
R=/Users/kholid/.nvm/versions/node/v24.20.0/bin/rea

# 2. Bongkar .apks
cd /Users/kholid/Documents/Project/Mobile
unzip -o DevCheck-Device-System-Info_6.74_apkcube.apks -d extract

# 3. Verifikasi signature
~/Library/Android/sdk/build-tools/35.0.1/apksigner verify --print-certs extract/base.apk

# 4. Analisis paket
$R inspect-android-package extract/base.apk --format json
$R search-android-classes extract/base.apk "flar2.devcheck" --format json

# 5. Dekompilasi method tertentu
$R inspect-android-class extract/base.apk defpackage.jk1 --format json
$R inspect-android-method extract/base.apk defpackage.jk1 "<clinit>" --format json
$R inspect-android-method extract/base.apk defpackage.od j --format json

# 6. Trace pemakaian gate
$R trace-android-references extract/base.apk defpackage.od --method-name j --format json

# 7. Cek pemakaian enum Pro di disassembly
dexdump -d extract/dex/classes.dex > /tmp/dis.txt
grep -n "Ljk1;" /tmp/dis.txt
```

---

## 13. Rencana Lanjutan (TODO)

- [ ] **Analisis native** `libdevcheck.so`, `libbenchmarksuite.so`, `libvulkan_info.so` (Ghidra/IDA belum terkonfigurasi; Hopper belum ada).
- [ ] **PairIP**: identifikasi versi & method yang divirtualisasi; bandingkan dengan APK Play asli (jika ada sampel lain).
- [ ] **Uji runtime** di emulator/perangkat arm64: konfirmasi gate Pro muncul & paywall redirect, tanpa melakukan pembelian.
- [ ] **Audit privasi lanjutan**: pastikan tidak ada pengiriman `hardwareHash` ke pihak ketiga; cek `api.ipify.org` (IP publik) konteks pemakaian.
- [ ] **Cek database aset** (`devices.db`, `oui.db`) — sumber data, ukuran, apakah ada PII.
- [ ] **Bandingkan versi** 6.74 vs rilis Play terbaru (diff kelas/endpoint).
- [ ] **Dokumentasi akhir**: rapikan tabel fitur gratis/Pro menjadi matriks per layar.
- [ ] **Bersihkan** `extract/` (~80 MB) setelah analisis selesai.

---

## 14. Kesimpulan

1. **Asli**: signature elementalx.org + Google Play SourceStamp terverifikasi; tidak ada indikasi repack/malware.
2. **Fitur**: aplikasi info perangkat lengkap; Pro mengunci 15 area (monitoring, tools jaringan, widget, benchmark labs, dll.) plus tema & Play Integrity check.
3. **Gate Pro** terpusat di `od.j()`; premium hanya dari Play Billing + server `billing.flar2.com`, bukan flag lokal yang mudah dimanipulasi.
4. **Telemetri** terbatas pada data hardware non-identitas (hash model+RAM+disk), plaintext JSON, tanpa SDK iklan.
5. **Batas analisis**: PairIP menyembunyikan sebagian kode; native library & runtime belum diperiksa.
