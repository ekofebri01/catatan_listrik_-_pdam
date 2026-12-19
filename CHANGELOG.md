# Changelog — Listrik & PDAM

## v1.0.2 — 2026-12-19 (Build 3)

### What's New
Pembaruan ini memfokuskan pada keandalan proses rilis APK otomatis di GitHub Actions dan menghilangkan peringatan *deprecation* Node.js 20.

### Changelog
- Peningkatan workflow rilis otomatis GitHub Actions ke Node.js 24 (`actions/checkout@v5`, `actions/setup-java@v5`, `gradle/actions/setup-gradle@v5`, dan `softprops/action-gh-release@v3`).
- Penyelarasan otomatis alias keystore sementara dengan fallback `STORE_PASSWORD` dan log diagnostik aman (`[REDACTED]`).
- Penambahan fallback penandatanganan APK menggunakan `zipalign` dan `apksigner`.

---

## v1.0 — 2026-12-19 (Build 1)

### What's New
Rilis dasar aplikasi Listrik & PDAM dengan antarmuka gelap *glassmorphism* dan fitur cek pembaruan in-app manual.

### Changelog
- Rilis dasar Listrik & PDAM dengan database lokal Room v3.
- Tema gelap *glassmorphism* dengan font Outfit, Plus Jakarta Sans, dan JetBrains Mono.
- Dukungan pembaruan in-app manual melalui `raw` `version.json` GitHub.
