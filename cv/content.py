# -*- coding: utf-8 -*-
"""
Satu sumber isi untuk CV (PDF & DOCX).
Ubah teks di sini, lalu jalankan:  python3 cv/build_cv.py

Semua teks di dalam [kurung siku] adalah PLACEHOLDER yang perlu diganti.
Daftar lengkapnya ada di cv/README.md.
"""

NAMA = "[Nama Lengkap]"
TAGLINE = "Web Developer  ·  IT Support  ·  Cyber Security Enthusiast"

KONTAK_1 = "Bandar Lampung, Indonesia  ·  [+62 8xx-xxxx-xxxx]  ·  [nama@email.com]"
KONTAK_2 = "[linkedin.com/in/username]  ·  [github.com/username]"

RINGKASAN = (
    "Lulusan S1 Teknik Informatika dari Institut Informatika dan Bisnis (IIB) Darmajaya "
    "dengan IPK 3,84/4,00. Berpengalaman magang sebagai IT Support di PT Acosys Global Data: "
    "mengembangkan antarmuka web jam digital UZMA pada perangkat IoT Raspberry Pi dan "
    "menganalisis bug aplikasi akuntansi Acosys V8. Memiliki dasar keamanan siber dari program "
    "Junior Cyber Security serta keterampilan pengembangan web (HTML, CSS, JavaScript, PHP, MySQL). "
    "Siap berkontribusi pada posisi web developer, IT support, atau pengembangan perangkat lunak."
)

PENDIDIKAN = [
    {
        "judul": "Institut Informatika dan Bisnis (IIB) Darmajaya",
        "sub": "S1 Teknik Informatika  ·  IPK 3,84 / 4,00",
        "waktu": "[Tahun Masuk] – [Tahun Lulus]",
        "poin": [
            "Mata kuliah relevan: Pemrograman Web, Basis Data, Jaringan Komputer, Rekayasa Perangkat Lunak.",
        ],
    },
    {
        "judul": "SMK Negeri Rawajitu Timur",
        "sub": "[Jurusan]",
        "waktu": "[Tahun Masuk] – [Tahun Lulus]",
        "poin": [],
    },
]

PENGALAMAN = [
    {
        "judul": "PT Acosys Global Data",
        "sub": "IT Support  ·  Magang",
        "waktu": "[Bulan Tahun] – [Bulan Tahun]",
        "poin": [
            "Mengembangkan tema visual jam digital UZMA berbasis web (HTML, CSS, JavaScript) yang "
            "berjalan pada perangkat IoT Raspberry Pi, dengan pengaturan jam melalui antarmuka web.",
            "Merancang dan mengimplementasikan tampilan tema secara menyeluruh, dari desain hingga "
            "siap dipasang pada perangkat jam digital.",
            "Membantu tim menemukan dan menganalisis bug pada aplikasi Acosys V8 (akuntansi berbasis "
            "mobile dan web), lalu melaporkan temuan untuk mendukung stabilitas sistem.",
        ],
    },
    {
        "judul": "Vocational School Graduate Academy (VSGA)",
        "sub": "Junior Cyber Security  ·  Peserta",
        "waktu": "[Tahun]",
        "poin": [
            "Menganalisis jaringan dan mengidentifikasi potensi kerentanan pada infrastruktur TI.",
            "Mengimplementasikan sistem keamanan serta menerapkan kontrol akses untuk melindungi "
            "infrastruktur TI dari serangan.",
            "Mengelola log aktivitas sistem dan melakukan analisis forensik untuk penelusuran insiden.",
        ],
    },
    {
        "judul": "DCFC Darmajaya",
        "sub": "Divisi Fotografi  ·  Anggota",
        "waktu": "[Tahun] – [Tahun]",
        "poin": [
            "Mendokumentasikan kegiatan dan acara kampus sebagai bagian dari tim fotografi.",
            "Bekerja sama dalam tim agar dokumentasi setiap acara lengkap dan selesai tepat waktu.",
        ],
    },
    {
        "judul": "SMK Negeri Rawajitu Timur",
        "sub": "Praktik Kerja Lapangan (PKL)",
        "waktu": "[Tahun]",
        "poin": [
            "Membuat desain produk menggunakan CorelDRAW sesuai kebutuhan sekolah.",
            "Melakukan pengambilan gambar untuk cetak foto kartu pelajar siswa.",
        ],
    },
]

# Bagian "Proyek" hanya muncul kalau list ini diisi. Contoh (hapus tanda #):
# PROYEK = [
#     {
#         "judul": "LoudAlarm — Aplikasi Alarm Android",
#         "sub": "Proyek pribadi  ·  Java, Android SDK",
#         "waktu": "2026",
#         "poin": [
#             "Membuat aplikasi alarm yang tetap berbunyi pada mode senyap/getar "
#             "menggunakan STREAM_ALARM, alarm clock API, dan foreground service.",
#             "Menyusun alur izin, penjadwalan ulang setelah restart, dan tampilan "
#             "layar penuh di atas lockscreen.",
#         ],
#     },
# ]
PROYEK = []

KETERAMPILAN = [
    ("Pengembangan Web", "HTML, CSS, JavaScript, PHP (dasar), MySQL (dasar)"),
    ("Keamanan Siber", "Analisis jaringan, kontrol akses, manajemen log, dasar analisis forensik"),
    ("Desain & Perkantoran", "CorelDRAW, Microsoft Word, Excel, PowerPoint"),
    ("Soft Skills", "Kerja sama tim, komunikasi, teliti, cepat mempelajari hal baru"),
]

SERTIFIKASI = [
    {
        "judul": "Junior Cyber Security",
        "sub": "Vocational School Graduate Academy (VSGA)",
        "waktu": "[Tahun]",
    },
]

# Kosongkan list ini (PENGHARGAAN = []) kalau tidak ada penghargaan/lomba
# yang perlu dicantumkan. Setiap item butuh "judul", "sub", dan "waktu".
PENGHARGAAN = [
    {
        "judul": "[Nama penghargaan / lomba]",
        "sub": "[Penyelenggara · tingkat]",
        "waktu": "[Tahun]",
    },
]
