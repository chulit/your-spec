# 18: Benchmark Disk/GPU + results

**What to build:** Tes disk (sequential/random) dan GPU (render loop) berjalan, lalu layar hasil menampilkan skor per kategori dan skor total. Tes disk diblokir dengan peringatan bila ruang kurang dari 512 MB.

**Blocked by:** 17 (Benchmark core + running).

**Status:** done

- [x] Tes disk mengukur baca/tulis sequential dan random.
- [ ] Tes GPU berjalan dan menghasilkan skor yang stabil. (koreksi audit 2026-12-14: workload saat ini loop float di CPU, label UI diubah jadi "Komputasi float (CPU)"; render loop GPU sungguhan belum ada)
- [x] Guard storage <512 MB mencegah run gagal di tengah.
- [x] Layar hasil menampilkan kategori dan total.
- [x] Unit test memverifikasi guard dan agregasi skor.

## Comments

2026-12-14 — Koreksi audit: kategori "GPU" adalah loop trigonometri float di CPU. Label UI diubah menjadi "Komputasi float (CPU)" agar tidak mengklaim performa GPU.
