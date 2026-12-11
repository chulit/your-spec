# 13: Task Manager + Wakelocks

**What to build:** Task Manager menampilkan proses berjalan (PID, nama, memori) dan service per aplikasi; Wakelocks menampilkan wakelock dan alarm aktif. Fitur memakai mode privilege NONE/SHIZUKU/ROOT dan menurunkan detail dengan jujur bila tidak ada privilege.

**Blocked by:** 11 (Tools hub + Permissions Explorer).

**Status:** ready-for-agent

- [ ] Daftar proses dan memori tampil tanpa privilege, dengan batasan Android 10+ ditandai.
- [ ] Detail service dan wakelock/alarm tampil saat Shizuku/root tersedia.
- [ ] Status `PRIVILEGE_REQUIRED` muncul dengan panduan saat tidak tersedia.
- [ ] Tidak ada eksekusi perintah arbitrer dari input pengguna.
- [ ] Unit test memverifikasi pemilihan mode privilege dan output parser dumpsys.
