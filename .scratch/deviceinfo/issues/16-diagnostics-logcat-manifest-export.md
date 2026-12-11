# 16: Diagnostics: Logcat, Manifest, Export

**What to build:** Alat diagnostik: pembaca logcat dengan filter level/tag, penampil manifest aplikasi lain (activity/service/permission), dan ekspor snapshot perangkat ke JSON/CSV lewat Storage Access Framework.

**Blocked by:** 11 (Tools hub + Permissions Explorer).

**Status:** done

- [x] Logcat terbaca dengan filter dan dibatasi ukurannya.
- [x] Manifest aplikasi lain menampilkan komponen dan izin.
- [x] Ekspor menghasilkan file JSON/CSV valid di lokasi pilihan pengguna.
- [x] Tidak ada data yang dikirim ke jaringan.
- [x] Unit test memverifikasi format ekspor dan filter log.
