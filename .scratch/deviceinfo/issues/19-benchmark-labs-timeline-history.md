# 19: Benchmark Labs + timeline + history

**What to build:** Benchmark Labs memungkinkan memilih subtes, jumlah repeat, cooldown, dan stress test berdurasi; selama run, timeline menampilkan thermal/baterai/CPU per core; hasil tersimpan sebagai histori yang bisa dibandingkan antar-run.

**Blocked by:** 18 (Benchmark Disk/GPU + results), 06 (Battery detail + history), 07 (Thermal).

**Status:** done

- [x] Konfigurasi Labs (subtes, repeat, cooldown, durasi) tersimpan dan dihormati.
- [x] Timeline menampilkan thermal, baterai, dan load core selama run.
- [x] Histori run tersimpan (SQLite mentah, bukan Room — koreksi audit 2026-12-14) dan bisa dibuka ulang.
- [x] Perbandingan dua run menampilkan delta skor dan kondisi.
- [x] Unit test memverifikasi sampling timeline dan penyimpanan histori.

## Comments

2026-12-14 — Koreksi audit: histori run disimpan SQLite mentah, bukan Room.
