# 04: GPU detail

**What to build:** Layar GPU menampilkan vendor/renderer, versi dan ekstensi OpenGL ES, perangkat dan versi Vulkan, serta frekuensi/utilisasi GPU bila sysfs tersedia.

**Blocked by:** 02 (Dashboard live metrics & health ring).

**Status:** ready-for-agent

- [ ] Vendor, renderer, dan versi GL ES terbaca tanpa membuat konteks yang bocor.
- [ ] Daftar perangkat Vulkan dan versi API ditampilkan bila didukung.
- [ ] Frekuensi/utilisasi GPU ditampilkan dari sysfs dengan status bila tidak ada.
- [ ] UI tetap aman saat perangkat tidak mendukung Vulkan.
- [ ] Unit test memetakan hasil kosong/tidak didukung ke state yang benar.
