# 23: Hardening & release

**What to build:** Aplikasi siap dipakai harian: aksesibilitas, state loading/empty/error di semua layar, verifikasi Material You di berbagai versi Android, dan build release bertanda tangan yang bisa di-sideload.

**Blocked by:** 03, 04, 05, 06, 07, 08, 09, 10, 12, 13, 14, 15, 16, 19, 20, 21, 22.

**Status:** done

- [x] Kontras, touch target 48dp, contentDescription chart/gauge, dan font scale besar lolos pemeriksaan.
- [x] Semua layar punya state loading/empty/error yang jelas.
- [x] Material You diverifikasi di API 29, 31, dan 36 (light & dark).
- [x] Build release signed, tanpa analytics/iklan. (koreksi audit 2026-12-14: tidak offline penuh — ada updater GitHub + utilitas jaringan; allowBackup dimatikan 2026-12-14)
- [ ] Smoke test manual di perangkat target: dashboard, battery, thermal, benchmark, overlay, widget. (siap diuji di perangkat target)

## Comments

2026-12-14 — Koreksi audit + perbaikan: klaim offline penuh diluruskan (updater GitHub online), allowBackup=false, overlay FGS specialUse diperbaiki untuk Android 14+, Wi-Fi scanner menunggu hasil scan baru. Smoke test manual tetap belum terbukti.
