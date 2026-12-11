# 14: Network Mapper + Network Utilities

**What to build:** Network Mapper memindai perangkat di LAN (IP, MAC, hostname, vendor OUI); Network Utilities menjalankan ping, traceroute, DNS lookup, dan cek port TCP.

**Blocked by:** 11 (Tools hub + Permissions Explorer).

**Status:** ready-for-agent

- [ ] Scan LAN menampilkan hasil dari ARP/ping sweep dan reverse DNS.
- [ ] Vendor OUI dipetakan dari data publik yang dibundel sendiri.
- [ ] Ping/traceroute/DNS/port menampilkan output dan error yang bisa dibaca.
- [ ] Operasi bisa dibatalkan dan tidak memblokir UI.
- [ ] Unit test memverifikasi parser output dan timeout.
