# 08: Sensors

**What to build:** Layar sensor menampilkan semua sensor yang dikelompokkan (motion/position/environment) dengan vendor dan tipe, serta nilai live 3-axis dan timestamp yang bisa di-pause/resume.

**Blocked by:** 01 (App shell Material You + Dashboard identity).

**Status:** ready-for-agent

- [ ] Daftar sensor dan metadata terbaca dari `SensorManager`.
- [ ] Nilai live tampil untuk sensor yang dipilih dan berhenti saat pause.
- [ ] Listener dilepas saat layar ditinggalkan.
- [ ] Sensor yang tidak ada menampilkan state kosong yang jelas.
- [ ] Unit test memetakan daftar sensor ke model domain.
