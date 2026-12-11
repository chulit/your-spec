# 07: Thermal

**What to build:** Layar thermal menampilkan status thermal Android, suhu tiap zona, thermal headroom, dan peringatan visual saat suhu tinggi.

**Blocked by:** 02 (Dashboard live metrics & health ring).

**Status:** done

- [x] Status thermal dan headroom terbaca dari `PowerManager`.
- [x] Daftar zona thermal beserta tipe dan suhu terbaca dari sysfs.
- [x] Peringatan muncul ketika status/suhu melewati ambang.
- [x] Data yang tidak tersedia ditandai, bukan diisi nol.
- [x] Unit test memverifikasi pemetaan status dan ambang peringatan.
