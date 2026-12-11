# 15: Wi-Fi Scanner + GPS Status

**What to build:** Wi-Fi Scanner menampilkan jaringan sekitar (SSID, channel, band, RSSI, security); GPS Status menampilkan satelit terlihat/dipakai, akurasi, dan time-to-first-fix.

**Blocked by:** 11 (Tools hub + Permissions Explorer), 10 (Connectivity & USB).

**Status:** done

- [x] Scan Wi-Fi berjalan dengan izin lokasi dan menampilkan hasil yang diperbarui.
- [x] Band dan channel dipetakan benar dari frekuensi.
- [x] GNSS menampilkan satelit dan akurasi via callback.
- [x] Penolakan izin ditangani dengan panduan.
- [x] Unit test memetakan frekuensi ke band/channel dan status GNSS.
