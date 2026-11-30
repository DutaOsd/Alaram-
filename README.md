# LoudAlarm ⏰🔊

Alarm Android yang **tetap berdering keras walaupun HP dalam mode Senyap atau Getar**.

Dibuat 1 Desember 2026 · Java · minSdk 26 (Android 8) · targetSdk 35 (Android 15)

---

## Batas jujur: apa yang bisa dan tidak bisa dilakukan

Ini bagian terpenting, supaya ekspektasinya pas sejak awal.

| Situasi HP | LoudAlarm bisa? | Keterangan |
|---|---|---|
| Mode **Senyap** (silent) | ✅ **Ya** | `STREAM_ALARM` tidak ikut dibisukan mode senyap |
| Mode **Getar** | ✅ **Ya** | sama, jalur audio berbeda |
| Volume alarm dikecilkan | ✅ **Ya** | dipaksa ke maksimum saat dering |
| Layar terkunci / HP tidur | ✅ **Ya** | full-screen intent + wake lock |
| HP baru di-restart | ✅ **Ya** | receiver `BOOT_COMPLETED` memasang ulang jadwal |
| **Jangan Ganggu (DND)** | ⚠️ **Sebagian** | butuh izin akses DND dari pengguna |
| **DND + "Alarm" dikecualikan dimatikan** | ❌ **Tidak** | setelan sistem, tidak bisa ditembus aplikasi mana pun |
| **HP benar-benar mati** | ❌ **Tidak** | perlu boot otomatis dari firmware (jarang ada) |
| **Fokus Audio dikuasai app lain** | ⚠️ | dipasang ulang tiap 3 detik sebagai kompensasi |

**Kesimpulan jujur:** mode senyap, getar, volume kecil, layar mati, dan HP terkunci — semuanya bisa ditembus. Yang tidak bisa ditembus hanya **DND yang secara eksplisit mematikan pengecualian alarm**, karena itu keputusan pengguna di level sistem (dan memang seharusnya begitu — kalau bisa ditembus, artinya aplikasi apa pun bisa membangunkan Anda).

---

## Cara kerja (kenapa bisa tembus)

Empat strategi berlapis, semuanya di kode:

1. **`AudioAttributes.USAGE_ALARM` + `STREAM_ALARM`**
   Android punya beberapa "jalur suara" terpisah. Mode senyap hanya membisukan jalur *ringtone* dan *notification*. Jalur *alarm* sengaja dibiarkan hidup — karena itu alarm jam 5 pagi Anda tetap bunyi. LoudAlarm memakai jalur ini secara eksplisit, bukan jalur notifikasi.

2. **`setAlarmClock()`**
   Dari tiga cara menjadwalkan alarm, ini yang paling diprioritaskan sistem: kebal Doze, kebal App Standby, dan jamnya tampil di status bar. Cadangannya `setExactAndAllowWhileIdle()`.

3. **Foreground service + WakeLock**
   Proses tidak dimatikan sistem saat dering, dan CPU tidak tidur di tengah jalan.

4. **Full-screen intent + `setShowWhenLocked`**
   Layar alarm muncul di atas lockscreen dan membangunkan layar.

---

## Cara membangun menjadi APK

### Opsi A — GitHub Actions (tanpa memasang apa pun, **disarankan**)

1. Buat repository baru di GitHub, unggah **seluruh isi folder ini**.
2. Buka tab **Actions** → workflow **Build APK** berjalan otomatis.
3. Setelah selesai (± 3–5 menit), unduh **Artifacts** → `LoudAlarm-debug-apk`.
4. Ekstrak, dapat `app-debug.apk`, pasang di HP.

Tidak perlu Android Studio, tidak perlu Java, tidak perlu SDK. GitHub yang menyiapkan semuanya.

### Opsi B — Android Studio (lokal)

1. **Android Studio** → *Open* → pilih folder `LoudAlarm`.
2. Tunggu Gradle sync (unduh dependensi otomatis).
3. **Build → Build Bundle(s)/APK(s) → Build APK(s)**.
4. APK ada di `app/build/outputs/apk/debug/app-debug.apk`.

### Opsi C — Termux (lombanya, tapi bisa)

Butuh `openjdk-17` + Android SDK cmdline-tools + Gradle. Bisa, tetapi berat (RAM ≥ 4 GB) dan makan waktu lama. Kalau tujuannya sekadar punya APK, **pakai Opsi A**.

### Catatan untuk semua opsi

- APK ini **debug/unsigned**, cukup untuk dipasang sendiri.
- Android akan menampilkan peringatan *"Aplikasi dari sumber tidak dikenal"* → izinkan.
- Untuk dipublikasikan di Play Store, perlu signing key dan kebijakan privasi.

---

## Setelah terpasang — 3 langkah wajib

Tanpa ini, alarm bisa terlambat atau tidak muncul:

1. **Izin "Alarm & pengingat"** → tombol *"Buka pengaturan izin penting"* di aplikasi.
2. **Baterai → Tanpa batas / Unrestricted** untuk LoudAlarm.
   Ini penting: sebagian HP (Xiaomi, Oppo, Vivo, Samsung) punya pembunuh latar belakang agresif.
3. **Jangan Ganggu → Pengecualian untuk alarm** → aktifkan **Alarm**.
   Di Android: *Setelan → Suara → Jangan Ganggu → Pengecualian/izinkan gangguan → Alarm*.

Penyesuaian per merek:

| Merek | Lokasi setelan tambahan |
|---|---|
| Xiaomi / Redmi | Setelan → Aplikasi → LoudAlarm → **Autostart** + **Hemat baterai: Tanpa batasan** |
| Oppo / Realme | *App Management* → **Izinkan aktivitas latar belakang** |
| Vivo | *Pengelola latar belakang* → **Izinkan** |
| Samsung | *Baterai → Batas penggunaan latar belakang* → **Jangan batasi** |

---

## Struktur kode

```
app/src/main/java/com/arena/loudalarm/
├── MainActivity.java     — layar utama: pilih jam, hari, saklar, tombol tes
├── AlarmScheduler.java   — hitung jadwal + setAlarmClock (kebal Doze)
├── AlarmReceiver.java    — dipanggil tepat waktu → nyalakan service
├── AlarmService.java     — INTI: paksa volume maksimum, putar nada, getar, wakelock
├── AlarmActivity.java    — layar dering di atas lockscreen
├── BootReceiver.java     — pasang ulang jadwal setelah HP restart
└── Prefs.java            — simpan jam / hari / status
app/src/main/res/raw/alarm_loud.wav   — nada 8 detik, dibuat dengan tools/make_alarm.py
```

### Nada deringnya

`alarm_loud.wav` dibuat lewat sintesis, bukan diunduh: pola 4×beep dual-tone 2000 Hz + 1230 Hz (frekuensi yang menusuk dan sulit diabaikan), dinormalisasi ke 97% skala penuh. Bisa dibuat ulang dengan:

```bash
python3 tools/make_alarm.py
```

Ingin nada lain? Ganti file `alarm_loud.wav` dengan WAV lain (mono/stereo, 44.1 kHz). Kalau ingin nada bawaan HP, hapus file itu — kode akan otomatis jatuh ke `RingtoneManager.TYPE_ALARM`.

---

## Ide pengembangan lanjutan

- [ ] **Tugas matematika untuk mematikan** — anti "snooze refleks"
- [ ] Beberapa alarm sekaligus, bukan hanya satu
- [ ] Nada naik bertahap (mulai pelan → menggelegar)
- [ ] Snooze (sekarang tombolnya hanya *matikan*)
- [ ] Deteksi kalau HP sedang di-charge / tidak bergerak
- [ ] Rekam suara sendiri untuk membangunkan
- [ ] Widget jam di layar utama

Bilang saja mana yang mau ditambahkan — kodenya sudah disiapkan supaya mudah dikembangkan.
