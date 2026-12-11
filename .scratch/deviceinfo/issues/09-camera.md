# 09: Camera

**What to build:** Layar kamera menampilkan daftar kamera depan/belakang dengan resolusi sensor, aperture, focal length, zoom maksimum, serta dukungan OIS/AF/flash; nilai yang tidak diketahui diberi label eksplisit.

**Blocked by:** 01 (App shell Material You + Dashboard identity).

**Status:** done

- [x] Daftar kamera dan karakteristik terbaca dari `CameraManager`/`CameraCharacteristics`.
- [x] OIS/AF/flash/zoom dipetakan dengan benar.
- [x] Nilai yang tidak diekspos ditampilkan "tidak diketahui", bukan dikarang.
- [x] Layar aman saat tidak ada kamera atau izin ditolak.
- [x] Unit test memetakan karakteristik ke model.
