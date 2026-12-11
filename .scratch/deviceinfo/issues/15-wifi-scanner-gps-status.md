# 15: Wi-Fi Scanner + GPS Status

**What to build:** Wi-Fi Scanner menampilkan jaringan sekitar (SSID, channel, band, RSSI, security); GPS Status menampilkan satelit terlihat/dipakai, akurasi, dan time-to-first-fix.

**Blocked by:** 11 (Tools hub + Permissions Explorer), 10 (Connectivity & USB).

**Status:** ready-for-agent

- [ ] Scan Wi-Fi berjalan dengan izin lokasi dan menampilkan hasil yang diperbarui.
- [ ] Band dan channel dipetakan benar dari frekuensi.
- [ ] GNSS menampilkan satelit dan akurasi via callback.
- [ ] Penolakan izin ditangani dengan panduan.
- [ ] Unit test memetakan frekuensi ke band/channel dan status GNSS.
