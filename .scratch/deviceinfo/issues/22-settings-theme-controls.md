# 22: Settings & theme controls

**What to build:** Settings menyediakan kontrol Material You (warna dinamis on/off, aksen fallback, mode terang/gelap), satuan suhu °C/°F, interval sampling, serta status izin dan privilege. Semua pilihan persisten.

**Blocked by:** 01 (App shell Material You + Dashboard identity).

**Status:** done

- [x] Toggle warna dinamis berfungsi dan fallback aksen dipakai saat dimatikan.
- [x] Mode terang/gelap mengikuti sistem atau override pengguna.
- [x] Satuan suhu dan interval sampling tersimpan di DataStore.
- [x] Status izin/privilege ditampilkan dengan aksi menuju pengaturan.
- [x] Unit test round-trip DataStore dan perubahan state tema.
