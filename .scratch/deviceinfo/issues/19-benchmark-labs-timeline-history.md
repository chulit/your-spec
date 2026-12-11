# 19: Benchmark Labs + timeline + history

**What to build:** Benchmark Labs memungkinkan memilih subtes, jumlah repeat, cooldown, dan stress test berdurasi; selama run, timeline menampilkan thermal/baterai/CPU per core; hasil tersimpan sebagai histori yang bisa dibandingkan antar-run.

**Blocked by:** 18 (Benchmark Disk/GPU + results), 06 (Battery detail + history), 07 (Thermal).

**Status:** ready-for-agent

- [ ] Konfigurasi Labs (subtes, repeat, cooldown, durasi) tersimpan dan dihormati.
- [ ] Timeline menampilkan thermal, baterai, dan load core selama run.
- [ ] Histori run tersimpan di Room dan bisa dibuka ulang.
- [ ] Perbandingan dua run menampilkan delta skor dan kondisi.
- [ ] Unit test memverifikasi sampling timeline dan penyimpanan histori.
