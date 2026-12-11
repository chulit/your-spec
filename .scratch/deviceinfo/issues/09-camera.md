# 09: Camera

**What to build:** Layar kamera menampilkan daftar kamera depan/belakang dengan resolusi sensor, aperture, focal length, zoom maksimum, serta dukungan OIS/AF/flash; nilai yang tidak diketahui diberi label eksplisit.

**Blocked by:** 01 (App shell Material You + Dashboard identity).

**Status:** ready-for-agent

- [ ] Daftar kamera dan karakteristik terbaca dari `CameraManager`/`CameraCharacteristics`.
- [ ] OIS/AF/flash/zoom dipetakan dengan benar.
- [ ] Nilai yang tidak diekspos ditampilkan "tidak diketahui", bukan dikarang.
- [ ] Layar aman saat tidak ada kamera atau izin ditolak.
- [ ] Unit test memetakan karakteristik ke model.
