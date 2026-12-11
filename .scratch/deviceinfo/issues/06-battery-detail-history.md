# 06: Battery detail + history

**What to build:** Layar baterai menampilkan level, suhu, tegangan, arus, health sistem, kapasitas desain vs terukur, dan cycle count; histori sampling tersimpan lokal dan bisa dilihat untuk 1H/24H/7D.

**Blocked by:** 02 (Dashboard live metrics & health ring).

**Status:** ready-for-agent

- [ ] Detail baterai terbaca dari `BatteryManager` dan sysfs `power_supply` dengan fallback.
- [ ] Sampling berkala menyimpan data ke Room tanpa menguras baterai.
- [ ] Chart histori mendukung rentang 1H/24H/7D dan menangani data kosong.
- [ ] UI menyatakan `UNAVAILABLE` bila cycle/health tidak diekspos perangkat.
- [ ] Unit test DAO dan ViewModel rentang waktu.
