# 16: Diagnostics: Logcat, Manifest, Export

**What to build:** Alat diagnostik: pembaca logcat dengan filter level/tag, penampil manifest aplikasi lain (activity/service/permission), dan ekspor snapshot perangkat ke JSON/CSV lewat Storage Access Framework.

**Blocked by:** 11 (Tools hub + Permissions Explorer).

**Status:** ready-for-agent

- [ ] Logcat terbaca dengan filter dan dibatasi ukurannya.
- [ ] Manifest aplikasi lain menampilkan komponen dan izin.
- [ ] Ekspor menghasilkan file JSON/CSV valid di lokasi pilihan pengguna.
- [ ] Tidak ada data yang dikirim ke jaringan.
- [ ] Unit test memverifikasi format ekspor dan filter log.
