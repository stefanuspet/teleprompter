# 📽️ Teleprompter App

> Aplikasi teleprompter Android dengan overlay di atas kamera — baca script, tetap natural.

![Android](https://img.shields.io/badge/Android-26%2B-brightgreen?logo=android)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9-purple?logo=kotlin)
![Material3](https://img.shields.io/badge/Material-3-blue?logo=material-design)
![License](https://img.shields.io/badge/License-MIT-yellow)

---

## 📥 Download APK

> **[⬇️ Download Teleprompter v1.0 APK](https://drive.google.com/drive/folders/1bh6TQnbGwaw-SYu7ZaHzM5RBCRGGpgkh?usp=sharing)**

Atau scan QR Code di bawah:

<img src="screenshots/qr_code.png" width="150">

---

## 📸 Screenshot

| Script                                          | Tersimpan                                          | Pengaturan                                          | Overlay                                          |
| ----------------------------------------------- | -------------------------------------------------- | --------------------------------------------------- | ------------------------------------------------ |
| <img src="screenshots/script.jpeg" width="200"> | <img src="screenshots/tersimpan.jpeg" width="200"> | <img src="screenshots/pengaturan.jpeg" width="200"> | <img src="screenshots/overlay.jpeg" width="200"> |

---

## ✨ Fitur

### 🎬 Overlay

- Overlay transparan di atas kamera atau aplikasi apapun
- Auto-scroll teks yang bisa diatur kecepatannya
- Highlight baris aktif (bisa di-toggle)
- Countdown 3...2...1 sebelum scroll dimulai (durasi bisa diatur)
- Mirror mode untuk teleprompter fisik dengan kaca
- Drag handle untuk resize tinggi overlay

### 🎮 Kontrol di Overlay

- Play / Pause scroll
- Reset ke awal + countdown ulang
- Stop overlay
- Kecepatan scroll (+/-)
- Ukuran font (+/-)

### 📝 Manajemen Script

- Tulis script langsung di app
- Simpan & load multiple script
- Import dari file `.txt`
- Counter kata & karakter real-time
- Estimasi durasi video

### ⚙️ Pengaturan

- Kecepatan scroll default
- Ukuran font default
- Transparansi background overlay
- Durasi countdown (0-10 detik)
- Warna teks overlay (Putih, Cyan, Kuning, Hijau)
- Toggle highlight baris aktif

### 🔋 Lainnya

- Wake lock — layar tidak mati saat recording
- Persistent notification saat overlay aktif
- Auto-save script terakhir

---

## 🚀 Cara Pakai

1. **Install APK** — download dan install file APK
2. **Grant Permission** — izinkan _"Tampil di atas aplikasi lain"_ saat pertama kali
3. **Tulis Script** — ketik atau import file `.txt`
4. **Atur Pengaturan** — sesuaikan kecepatan, font, warna, dll
5. **Tap Mulai** — overlay akan muncul + app di-minimize otomatis
6. **Buka Kamera** — buka aplikasi kamera pilihanmu
7. **Record** — baca script dari overlay, selamat recording! 🎥

---

## 🛠️ Tech Stack

| Komponen    | Teknologi                                |
| ----------- | ---------------------------------------- |
| Language    | Kotlin                                   |
| Min SDK     | Android 8.0 (API 26)                     |
| Target SDK  | Android 14 (API 35)                      |
| UI          | Material Design 3                        |
| Overlay     | WindowManager + TYPE_APPLICATION_OVERLAY |
| Persistence | SharedPreferences                        |
| Background  | Foreground Service                       |
| Wake Lock   | PowerManager                             |

---

## 🏗️ Struktur Project

```
app/
├── java/com.example.teleprompter/
│   ├── MainActivity.kt          # Host activity + bottom navigation
│   ├── ScriptFragment.kt        # Halaman tulis script
│   ├── SavedFragment.kt         # Halaman script tersimpan
│   ├── SettingsFragment.kt      # Halaman pengaturan
│   └── TeleprompterService.kt   # Foreground service overlay
└── res/
    ├── layout/
    │   ├── activity_main.xml
    │   ├── fragment_script.xml
    │   ├── fragment_saved.xml
    │   ├── fragment_settings.xml
    │   ├── item_saved_script.xml
    │   └── overlay_teleprompter.xml
    ├── drawable/                # Icons & shapes
    ├── menu/                    # Bottom nav menu
    └── values/                  # Themes & strings
```

---

## 📦 Build dari Source

1. Clone repo ini

```bash
git clone https://github.com/stefanuspet/teleprompter.git
```

2. Buka di Android Studio

3. Build APK

```
Build → Build Bundle(s) / APK(s) → Build APK(s)
```

4. APK tersedia di:

```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 📋 Permission yang Diperlukan

| Permission              | Kegunaan                                     |
| ----------------------- | -------------------------------------------- |
| `SYSTEM_ALERT_WINDOW`   | Menampilkan overlay di atas aplikasi lain    |
| `FOREGROUND_SERVICE`    | Menjaga overlay tetap berjalan di background |
| `WAKE_LOCK`             | Mencegah layar mati saat recording           |
| `READ_EXTERNAL_STORAGE` | Import script dari file .txt                 |

---

## 🐛 Known Issues

- Pada beberapa ROM Android (MIUI/HyperOS), permission overlay perlu di-grant manual dari Settings → Aplikasi → Teleprompter → Izin Khusus
- Emulator tanpa kamera hanya bisa test overlay di atas aplikasi lain

---

## 👨‍💻 Developer

Dibuat oleh **Stefanuspet** — platform jasa coding profesional yang fokus membantu mahasiswa IT Indonesia menyelesaikan tugas dan project pemrograman dengan cepat, berkualitas, dan terjangkau.

- 🌐 Website: [stefanuspet.vercel.app](https://stefanuspet.vercel.app)
- 📧 Email: stefanuspetra.p@gmail.com

---

## 📄 License

```
MIT License — bebas digunakan dan dimodifikasi
```
