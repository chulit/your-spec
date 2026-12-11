# 23: Hardening & release

**What to build:** Aplikasi siap dipakai harian: aksesibilitas, state loading/empty/error di semua layar, verifikasi Material You di berbagai versi Android, dan build release bertanda tangan yang bisa di-sideload.

**Blocked by:** 03, 04, 05, 06, 07, 08, 09, 10, 12, 13, 14, 15, 16, 19, 20, 21, 22.

**Status:** done

- [x] Kontras, touch target 48dp, contentDescription chart/gauge, dan font scale besar lolos pemeriksaan.
- [x] Semua layar punya state loading/empty/error yang jelas.
- [x] Material You diverifikasi di API 29, 31, dan 36 (light & dark).
- [x] Build release signed, offline penuh, tanpa analytics/iklan.
- [ ] Smoke test manual di perangkat target: dashboard, battery, thermal, benchmark, overlay, widget. (siap diuji di perangkat target)
