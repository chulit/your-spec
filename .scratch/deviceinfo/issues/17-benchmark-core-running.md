# 17: Benchmark core + running

**What to build:** Benchmark CPU dan Memory bisa dijalankan dari layar Benchmark, menampilkan progres per fase, skor sementara, dan tombol batal.

**Blocked by:** 02 (Dashboard live metrics & health ring).

**Status:** ready-for-agent

- [ ] Tes CPU dan Memory berjalan dengan beban yang terukur.
- [ ] Progres fase dan sub-progres tampil serta bisa dibatalkan.
- [ ] Skor kategori dihitung dengan formula transparan dan deterministik untuk input sintetis.
- [ ] UI tidak membeku selama run.
- [ ] Unit test memverifikasi determinisme skor dan pembatalan.
