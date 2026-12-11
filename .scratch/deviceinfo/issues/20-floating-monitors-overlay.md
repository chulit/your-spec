# 20: Floating monitors overlay

**What to build:** Overlay monitor menampilkan metrik pilihan (CPU/GPU/RAM/temp/network) di atas aplikasi lain, bisa digeser dan posisinya disimpan, serta berhenti otomatis saat layar mati.

**Blocked by:** 02 (Dashboard live metrics & health ring), 06 (Battery detail + history), 07 (Thermal).

**Status:** ready-for-agent

- [ ] Foreground service menampilkan overlay dengan izin `SYSTEM_ALERT_WINDOW`.
- [ ] Pengguna bisa memilih metrik dan menggeser/menyimpan posisi.
- [ ] Overlay berhenti saat layar mati atau dinonaktifkan.
- [ ] Pemakaian baterai overlay wajar dan tidak bocor.
- [ ] Unit test memverifikasi state service dan pemilihan metrik.
