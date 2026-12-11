# 18: Benchmark Disk/GPU + results

**What to build:** Tes disk (sequential/random) dan GPU (render loop) berjalan, lalu layar hasil menampilkan skor per kategori dan skor total. Tes disk diblokir dengan peringatan bila ruang kurang dari 512 MB.

**Blocked by:** 17 (Benchmark core + running).

**Status:** ready-for-agent

- [ ] Tes disk mengukur baca/tulis sequential dan random.
- [ ] Tes GPU berjalan dan menghasilkan skor yang stabil.
- [ ] Guard storage <512 MB mencegah run gagal di tengah.
- [ ] Layar hasil menampilkan kategori dan total.
- [ ] Unit test memverifikasi guard dan agregasi skor.
