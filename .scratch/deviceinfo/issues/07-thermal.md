# 07: Thermal

**What to build:** Layar thermal menampilkan status thermal Android, suhu tiap zona, thermal headroom, dan peringatan visual saat suhu tinggi.

**Blocked by:** 02 (Dashboard live metrics & health ring).

**Status:** ready-for-agent

- [ ] Status thermal dan headroom terbaca dari `PowerManager`.
- [ ] Daftar zona thermal beserta tipe dan suhu terbaca dari sysfs.
- [ ] Peringatan muncul ketika status/suhu melewati ambang.
- [ ] Data yang tidak tersedia ditandai, bukan diisi nol.
- [ ] Unit test memverifikasi pemetaan status dan ambang peringatan.
