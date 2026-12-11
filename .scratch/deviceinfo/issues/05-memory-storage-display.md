# 05: Memory, Storage & Display

**What to build:** Tiga layar hardware: Memory (total/tersedia/cached/swap + proses teratas), Storage (total/terpakai/bebas per volume, filesystem, removable), dan Display (resolusi, density, ukuran inci, refresh rate, HDR, cutout).

**Blocked by:** 01 (App shell Material You + Dashboard identity).

**Status:** ready-for-agent

- [ ] Memory membaca `ActivityManager.MemoryInfo` dan `/proc/meminfo` beserta daftar proses teratas.
- [ ] Storage menampilkan semua volume dari `StorageManager`/`StatFs`.
- [ ] Display menampilkan mode refresh yang didukung dan yang aktif, plus HDR dan cutout.
- [ ] Setiap layar menampilkan status bila data tidak tersedia.
- [ ] Unit test memverifikasi pemetaan model dari nilai mentah.
