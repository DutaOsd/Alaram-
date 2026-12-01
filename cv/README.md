# CV — [Nama Lengkap]

CV satu halaman (A4) dalam dua format:

| File | Untuk apa |
|---|---|
| `CV-ATS-Teknik-Informatika.pdf` | Dikirim ke HRD / portal lowongan (ATS-friendly: teks asli, bukan gambar) |
| `CV-ATS-Teknik-Informatika.docx` | Kalau perlu diubah manual di Microsoft Word / Google Docs |

Kalau isi berubah, edit satu file saja (`cv/content.py`), lalu build ulang keduanya.

---

## Cara mengisi (yang bertanda `[...]` wajib diganti)

Buka `cv/content.py` di editor teks apa pun, ganti semua teks dalam **kurung siku**:

- `NAMA`, `TAGLINE`, `KONTAK_1`, `KONTAK_2` — nama, headline, HP, email, LinkedIn, GitHub
- Semua `waktu` (`[Bulan Tahun]`, `[Tahun]`, `[Tahun Masuk]`) → misal `Feb 2025 – Agu 2025`, `2021 – 2025`
- `PENDIDIKAN[1]["sub"]` → jurusan SMK (mis. *Teknik Komputer dan Jaringan*)
- `PENGHARGAAN` → isi penghargaan/lomba, atau ubah jadi `PENGHARGAAN = []` kalau tidak ada
- `PROYEK` → opsional; sudah ada contoh (aplikasi LoudAlarm) yang bisa diaktifkan

Lalu jalankan:

```bash
python3 cv/build_cv.py     # → CV-ATS-Teknik-Informatika.pdf
python3 cv/build_docx.py   # → CV-ATS-Teknik-Informatika.docx
```

Butuh Python 3 + `reportlab` dan `python-docx`:

```bash
pip install reportlab python-docx
```

Font Plus Jakarta Sans ada di `cv/fonts/` (lisensi SIL OFL — bebas dipakai, lihat `cv/fonts/OFL.txt`).
Kalau lebih suka font yang pasti terpasang di semua komputer, ganti `FONT = "Calibri"` di
`cv/build_docx.py` menjadi `"Arial"` atau `"Times New Roman"`.

---

## Yang sudah disesuaikan dari CV lama

- Status berubah dari *mahasiswa aktif* → **lulusan** S1 Teknik Informatika IIB Darmajaya (angkatan tahun diisi sendiri).
- **IPK diperbarui menjadi 3,84 / 4,00** (dari 3,85).
- Tambahan **ringkasan profil** di atas, karena perekrut biasanya membaca 6–8 detik pertama di situ.
- Pengalaman ditulis ulang jadi kalimat aksi + hasil, bukan sekadar daftar tugas.
- Ditambah **keterampilan** yang tadinya hilang: JavaScript, jaringan, manajemen log, forensik dasar, CorelDRAW.
- Ditambah kolom **LinkedIn / GitHub** — penting untuk posisi teknologi; hapus kalau belum punya.
- Prestasi "Sertifikat Junior Cyber Security" digabung ke bagian **Sertifikasi**, tidak diulang di dua tempat.

## Catatan saat melamar

1. **Nama file** sebaiknya memakai namamu, mis. `CV-Nama-Lengkap.pdf` — bukan `CV-ATS-Teknik-Informatika.pdf`.
   Gampang: ubah variabel `out` di bagian bawah `build_cv.py`.
2. Kirim **PDF**, bukan DOCX, kecuali portal meminta Word.
3. Sesuaikan ringkasan profil dengan lowongan: menyebut *web developer* untuk lowongan web,
   *IT support* untuk lowongan support.
4. Setiap klaim di CV harus bisa kamu ceritakan saat interview — jangan menambah yang belum pernah dikerjakan.
