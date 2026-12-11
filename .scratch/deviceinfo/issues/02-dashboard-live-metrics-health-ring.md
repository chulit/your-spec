# 02: Dashboard live metrics & health ring

**What to build:** Dashboard menampilkan gauge CPU load, RAM, baterai, dan suhu yang bergerak real-time, plus health ring yang merangkum baterai, thermal, storage, dan RAM. Pembaruan berhenti saat layar tidak terlihat.

**Blocked by:** 01 (App shell Material You + Dashboard identity).

**Status:** ready-for-agent

- [ ] Gauge dan health ring diperbarui minimal 1 Hz dari `DeviceRepository`.
- [ ] Nilai yang tidak tersedia ditampilkan sebagai status, bukan angka 0.
- [ ] Pembacaan berhenti saat halaman tidak aktif dan tidak ada kebocoran listener.
- [ ] Unit test memverifikasi transisi state live, termasuk saat salah satu metrik error.
- [ ] UI test menampilkan gauge dari state fake.
