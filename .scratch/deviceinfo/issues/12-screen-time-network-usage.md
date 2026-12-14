# 12: Screen time + Network usage

**What to build:** Screen Time menampilkan waktu foreground per aplikasi untuk hari ini/7/30 hari; Network Usage menampilkan data per aplikasi untuk 7/30 hari. Keduanya memandu pengguna mengaktifkan Usage Access dan menyimpan ringkasan harian.

**Blocked by:** 11 (Tools hub + Permissions Explorer).

**Status:** done

- [x] Alur izin Usage Access terdeteksi dan panduan ditampilkan bila belum aktif.
- [x] Screen time per aplikasi benar untuk rentang yang dipilih.
- [x] Network usage per aplikasi benar untuk rentang yang dipilih.
- [x] Ringkasan harian tersimpan (SQLite mentah, bukan Room — koreksi audit 2026-12-14) dan tidak menggandakan data.
- [x] Unit test memetakan data usage ke model dan rentang.

## Comments

2026-12-14 — Koreksi audit: ringkasan harian disimpan SQLite mentah, bukan Room.
