# 03: CPU detail

**What to build:** Layar CPU menampilkan topologi cluster (little/big/prime), kapasitas tiap cluster, frekuensi min/max/current per core, governor/policy, fitur CPU, dan grafik load per core.

**Blocked by:** 02 (Dashboard live metrics & health ring).

**Status:** ready-for-agent

- [ ] Data topologi dan frekuensi terbaca dari `/proc` dan sysfs dengan fallback yang jelas.
- [ ] Grafik load per core memakai delta `/proc/stat` dan stabil tanpa lonjakan palsu.
- [ ] Governor dan policy frekuensi ditampilkan per cluster.
- [ ] Status `UNAVAILABLE`/`ERROR` muncul bila sysfs tidak dapat dibaca.
- [ ] Unit test parser memakai fixture teks `/proc/cpuinfo`, `/proc/stat`, dan cpufreq.
