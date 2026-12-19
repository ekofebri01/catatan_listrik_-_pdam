# Panduan Setup Auto-Release APK (GitHub Actions)

Workflow `.github/workflows/release-apk.yml` otomatis berjalan setiap kali ada *push* ke branch `main` (atau dijalankan manual di tab **Actions**). Workflow ini membangun **APK Release bertanda tangan** (bukan debug), menaikkan `versionCode` (+1) dan angka *patch* `versionName`, menyusun **What's New & Changelog** dari pesan *commit* sejak rilis terakhir, menerbitkan **GitHub Release**, lalu memperbarui `version.json` agar fitur **in-app update** langsung mendeteksinya.

---

## 1. Aktifkan Izin Bot GitHub
1. Buka repositori di GitHub → **Settings** → **Actions** → **General**.
2. Pada bagian **Workflow permissions**, pilih **Read and write permissions**.
3. Klik **Save**.

## 2. Tambahkan GitHub Secrets
Buka **Settings** → **Secrets and variables** → **Actions** → **New repository secret**, lalu tambahkan:

| Nama Secret | Wajib | Keterangan |
| :--- | :---: | :--- |
| `KEYSTORE_BASE64` | Ya | Isi file keystore `.jks` dalam format Base64 (satu baris). |
| `STORE_PASSWORD` | Ya | Password keystore `.jks`. |
| `KEY_PASSWORD` | Ya | Password key alias di dalam keystore. |
| `KEY_ALIAS` | Tidak | Nama alias kunci bila berbeda dari `upload` atau `listrikpdam` (workflow juga otomatis mendeteksi alias `PrivateKeyEntry` pertama dan menyelaraskannya hanya pada salinan sementara di CI). |
| `GOOGLE_SERVICES_JSON` | Tidak | Isi mentah file `google-services.json` jika file tersebut tidak di-commit ke GitHub tetapi sinkronisasi Firebase dibutuhkan di APK release. |

> **Peringatan Keamanan:** Jangan pernah meng-commit file `.jks`, `.keystore`, atau password asli ke repositori publik.

## 3. Cara Mengubah Keystore (`.jks`) ke Base64

### PowerShell (Windows)
```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Set-Clipboard
```

### Bash (Linux / macOS / Git Bash)
```bash
base64 -w 0 my-upload-key.jks
# (di macOS gunakan: base64 -i my-upload-key.jks | tr -d '\n')
```

Salin hasilnya lalu tempel ke secret `KEYSTORE_BASE64`.

## 4. Tips Pesan Commit & Override Versi
- Tulis pesan *commit* yang ringkas dan jelas karena akan langsung muncul di **GitHub Release** dan dialog **What's New** dalam aplikasi.
- Tambahkan `[skip ci]` pada pesan *commit* jika suatu saat tidak ingin memicu rilis APK baru.
- Untuk melompat ke versi tertentu (mis. `1.1.0` atau `2.0.0`), jalankan workflow secara manual lewat **Actions → Build & Release APK → Run workflow** lalu isi kolom `version_name`.

## 5. Catatan Penting
- Pastikan `my-upload-key.jks` yang dipakai di GitHub Secrets **identik** dengan APK yang sudah terpasang di HP pengguna agar pembaruan in-app dapat langsung menimpa versi lama.
- File keystore hasil decode di *runner* GitHub hanya berada sementara di `runner.temp` dan selalu dihapus otomatis di akhir proses (`if: always()`).
