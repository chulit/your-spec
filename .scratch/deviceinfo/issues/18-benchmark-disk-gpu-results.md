# 18: Benchmark Disk/GPU + results

**What to build:** Tes disk (sequential/random) dan GPU (render loop) berjalan, lalu layar hasil menampilkan skor per kategori dan skor total. Tes disk diblokir dengan peringatan bila ruang kurang dari 512 MB.

**Blocked by:** 17 (Benchmark core + running).

**Status:** done

- [x] Tes disk mengukur baca/tulis sequential dan random.
- [x] Tes GPU berjalan dan menghasilkan skor yang stabil.
- [x] Guard storage <512 MB mencegah run gagal di tengah.
- [x] Layar hasil menampilkan kategori dan total.
- [x] Unit test memverifikasi guard dan agregasi skor.
